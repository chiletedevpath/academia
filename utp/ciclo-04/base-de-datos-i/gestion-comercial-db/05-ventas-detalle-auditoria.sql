/********************************************************************************************
    5. MÓDULO DE VENTAS, DETALLE Y AUDITORÍA
    OBJETIVO:
        - REGISTRAR VENTAS Y SUS RESPECTIVOS DETALLES.
        - CONTROLAR LAS SALIDAS DE INVENTARIO.
        - CALCULAR LOS COSTOS DE VENTA MEDIANTE PEPS.
        - AUDITAR LAS OPERACIONES SOBRE LAS VENTAS.
********************************************************************************************/
USE GestionComercialDB;
GO


/********************************************************************************************
    5.1 TABLA PRINCIPAL DE VENTAS
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'Ventas')
BEGIN
CREATE TABLE dbo.Ventas (
    ID INT IDENTITY(1,1) PRIMARY KEY,

    ClienteID INT NULL,

    -- DATOS DEL CLIENTE GRABADOS EN LA VENTA
    Nombres        NVARCHAR(200) NULL,
    Apellidos      NVARCHAR(200) NULL,
    DNI            NVARCHAR(20)  NULL,
    Direccion      NVARCHAR(300) NULL,
    RUC            NVARCHAR(20)  NULL,
    RazonSocial    NVARCHAR(200) NULL,

    TipoComprobante NVARCHAR(30) NOT NULL
        CONSTRAINT CK_Ventas_Comprobante CHECK
        (TipoComprobante IN ('Boleta', 'Factura', 'Nota de Venta')),

    SubTotal DECIMAL(10,2) NOT NULL,
    IGV      DECIMAL(10,2) NOT NULL,
    Total    DECIMAL(10,2) NOT NULL,

    MetodoPago NVARCHAR(30) NOT NULL DEFAULT 'Efectivo'
        CONSTRAINT CK_Ventas_MetodoPago CHECK
        (MetodoPago IN ('Efectivo', 'Tarjeta', 'Yape/Plin')),

    Estado NVARCHAR(20) NOT NULL DEFAULT 'Vendido'
        CONSTRAINT CK_Ventas_Estado CHECK (Estado IN ('Vendido', 'Cancelado')),

    FechaCreacion      DATETIMEOFFSET NOT NULL DEFAULT(SYSDATETIMEOFFSET()),
    FechaActualizacion DATETIMEOFFSET NULL,

    FOREIGN KEY (ClienteID) REFERENCES dbo.Clientes(ID)
);
END;
GO



/********************************************************************************************
    5.2 TABLA DE DETALLES DE VENTA
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'DetalleVentas')
BEGIN
CREATE TABLE dbo.DetalleVentas (
    ID INT IDENTITY(1,1) PRIMARY KEY,

    VentaID    INT NOT NULL,
    ProductoID INT NOT NULL,

    Cantidad INT NOT NULL
    CONSTRAINT CK_DetalleVentas_Cantidad
    CHECK (Cantidad > 0),

    PrecioUnitario DECIMAL(10,2) NOT NULL
    CONSTRAINT CK_DetalleVentas_Precio
    CHECK (PrecioUnitario >= 0),

    Importe AS (Cantidad * PrecioUnitario) PERSISTED,

    -- CAMPOS PEPS
    CostoUnitario DECIMAL(10,2) NULL,
    CostoTotal    DECIMAL(10,2) NULL,

    FOREIGN KEY (VentaID)    REFERENCES dbo.Ventas(ID),
    FOREIGN KEY (ProductoID) REFERENCES dbo.Productos(ID)
);
END;
GO



/********************************************************************************************
    5.3 TABLA DE AUDITORIA DE VENTAS
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'AuditoriaVentas')
BEGIN
CREATE TABLE dbo.AuditoriaVentas (
    ID INT IDENTITY(1,1) PRIMARY KEY,

    VentaID INT NOT NULL,
    Accion NVARCHAR(200) NOT NULL,
    Fecha DATETIMEOFFSET NOT NULL DEFAULT(SYSDATETIMEOFFSET()),
    IP NVARCHAR(50) NULL,
    UsuarioAdminID INT NULL,

    FOREIGN KEY (UsuarioAdminID) REFERENCES dbo.Usuarios(ID)
);
END;
GO


/********************************************************************************************
    5.4 TRIGGER DE AUDITORÍA DE VENTAS
********************************************************************************************/
CREATE OR ALTER TRIGGER dbo.TR_Ventas_Acciones
ON dbo.Ventas
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;

    IF TRIGGER_NESTLEVEL(
        OBJECT_ID(N'dbo.TR_Ventas_Acciones'),
        'AFTER',
        'DML'
    ) > 1
        RETURN;

    DECLARE @AdminID INT = TRY_CAST(SESSION_CONTEXT(N'AdminID') AS INT);
    DECLARE @IP NVARCHAR(50) = TRY_CAST(SESSION_CONTEXT(N'IP') AS NVARCHAR(50));

    -- VENTA CREADA
    IF EXISTS (SELECT 1 FROM inserted) AND NOT EXISTS (SELECT 1 FROM deleted)
    BEGIN
        INSERT INTO dbo.AuditoriaVentas (VentaID, Accion, IP, UsuarioAdminID)
        SELECT ID, 'VENTA CREADA', @IP, @AdminID
        FROM inserted;
    END

    -- VENTA ELIMINADA
    IF EXISTS (SELECT 1 FROM deleted) AND NOT EXISTS (SELECT 1 FROM inserted)
    BEGIN
        INSERT INTO dbo.AuditoriaVentas (VentaID, Accion, IP, UsuarioAdminID)
        SELECT ID, 'VENTA ELIMINADA', @IP, @AdminID
        FROM deleted;
    END

    -- VENTA MODIFICADA
    IF EXISTS (SELECT 1 FROM inserted) AND EXISTS (SELECT 1 FROM deleted)
    BEGIN
        INSERT INTO dbo.AuditoriaVentas (VentaID, Accion, IP, UsuarioAdminID)
        SELECT ID, 'VENTA MODIFICADA', @IP, @AdminID
        FROM inserted;

        UPDATE dbo.Ventas
        SET FechaActualizacion = SYSDATETIMEOFFSET()
        WHERE ID IN (SELECT ID FROM inserted);
    END
END;
GO


/********************************************************************************************
    5.5 VISTA DETALLADA DE VENTAS
    INTEGRA LA CABECERA, LOS DATOS DEL CLIENTE Y LOS PRODUCTOS VENDIDOS.
********************************************************************************************/
CREATE OR ALTER VIEW dbo.vwVentasDetalladas
AS
SELECT
    V.ID AS IDVenta,
    V.Nombres,
    V.Apellidos,
    V.DNI,
    V.TipoComprobante,
    V.SubTotal,
    V.IGV,
    V.Total,
    V.MetodoPago,
    V.Estado,
    V.FechaCreacion,

    P.Nombre AS Producto,
    DV.Cantidad,
    DV.PrecioUnitario,
    DV.Importe

FROM dbo.Ventas V
LEFT JOIN dbo.DetalleVentas DV ON DV.VentaID = V.ID
LEFT JOIN dbo.Productos P      ON P.ID       = DV.ProductoID;
GO

/********************************************************************************************
    5.6 TABLA DE SALIDAS DE INVENTARIO
    VINCULA CADA DETALLE DE VENTA CON UNO O VARIOS LOTES APLICANDO PEPS.
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'SalidasInventario' AND schema_id = SCHEMA_ID('dbo'))
BEGIN
    CREATE TABLE dbo.SalidasInventario (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        DetalleVentaID INT NOT NULL,
        LoteID INT NOT NULL,
        ProductoID INT NOT NULL,
        Cantidad INT NOT NULL,
        CostoUnitarioEnSoles DECIMAL(10,2) NOT NULL,
        CostoTotalEnSoles AS (Cantidad * CostoUnitarioEnSoles) PERSISTED,
        FechaSalida DATETIME NOT NULL DEFAULT(GETDATE()),
        CONSTRAINT FK_SalidasInventario_DetalleVenta
            FOREIGN KEY (DetalleVentaID) REFERENCES dbo.DetalleVentas(ID),
        CONSTRAINT FK_SalidasInventario_Lote
            FOREIGN KEY (LoteID) REFERENCES dbo.EntradasInventario(ID),
        CONSTRAINT FK_SalidasInventario_Producto
            FOREIGN KEY (ProductoID) REFERENCES dbo.Productos(ID)
    );
END;
GO


/********************************************************************************************
    5.7 PROCEDIMIENTO PARA APLICAR PEPS A UN DETALLE DE VENTA
********************************************************************************************/
CREATE OR ALTER PROCEDURE dbo.AplicarPEPS_DetalleVenta
(
    @DetalleVentaID INT
)
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE
        @ProductoID INT,
        @CantidadPendiente INT,
        @CantidadConsumir INT,
        @LoteID INT,
        @CostoUnitarioLote DECIMAL(10,2),
        @StockTotalDisponible BIGINT,
        @CostoTotal DECIMAL(18,2),
        @CantidadTotal INT,
        @TransaccionesIniciales INT = @@TRANCOUNT,
        @PuntoGuardado BIT = 0;

    BEGIN TRY

        IF @TransaccionesIniciales = 0
        BEGIN
            BEGIN TRANSACTION;
        END
        ELSE
        BEGIN
            SAVE TRANSACTION PEPSDetalle;
            SET @PuntoGuardado = 1;
        END;

        SELECT
            @ProductoID = ProductoID,
            @CantidadPendiente = Cantidad
        FROM dbo.DetalleVentas WITH (UPDLOCK, HOLDLOCK)
        WHERE ID = @DetalleVentaID;

        IF @ProductoID IS NULL
            THROW 51001,
                N'DETALLE DE VENTA NO ENCONTRADO', 1;

        IF @CantidadPendiente IS NULL
           OR @CantidadPendiente <= 0
            THROW 51002,
                N'CANTIDAD DE VENTA INVÁLIDA', 1;

        IF EXISTS (
            SELECT 1
            FROM dbo.SalidasInventario WITH (UPDLOCK, HOLDLOCK)
            WHERE DetalleVentaID = @DetalleVentaID
        )
            THROW 51003,
                N'EL DETALLE DE VENTA YA TIENE PEPS APLICADO', 1;

        SELECT
            @StockTotalDisponible =
                ISNULL(SUM(CONVERT(BIGINT, StockDisponible)), 0)
        FROM dbo.EntradasInventario WITH (UPDLOCK, HOLDLOCK)
        WHERE ProductoID = @ProductoID;

        IF @StockTotalDisponible < @CantidadPendiente
            THROW 51004,
                N'STOCK INSUFICIENTE PARA APLICAR PEPS', 1;

        -- CONSUMO DE LOTES SEGÚN EL ORDEN DE ENTRADA
        WHILE @CantidadPendiente > 0
        BEGIN
            SET @LoteID = NULL;
            SET @CostoUnitarioLote = NULL;
            SET @CantidadConsumir = NULL;

            SELECT TOP 1
                @LoteID = ID,
                @CostoUnitarioLote = CostoUnitarioEnSoles,
                @CantidadConsumir =
                    CASE
                        WHEN StockDisponible >= @CantidadPendiente
                            THEN @CantidadPendiente
                        ELSE StockDisponible
                    END
            FROM dbo.EntradasInventario WITH (UPDLOCK, HOLDLOCK)
            WHERE ProductoID = @ProductoID
              AND StockDisponible > 0
            ORDER BY FechaCompra ASC, ID ASC;

            IF @LoteID IS NULL
               OR @CantidadConsumir IS NULL
               OR @CantidadConsumir <= 0
                THROW 51005,
                    N'NO SE ENCONTRÓ UN LOTE DISPONIBLE', 1;

            INSERT INTO dbo.SalidasInventario (
                DetalleVentaID,
                LoteID,
                ProductoID,
                Cantidad,
                CostoUnitarioEnSoles
            )
            VALUES (
                @DetalleVentaID,
                @LoteID,
                @ProductoID,
                @CantidadConsumir,
                @CostoUnitarioLote
            );

            UPDATE dbo.EntradasInventario
            SET StockDisponible =
                StockDisponible - @CantidadConsumir
            WHERE ID = @LoteID
              AND StockDisponible >= @CantidadConsumir;

            IF @@ROWCOUNT <> 1
                THROW 51006,
                    N'NO SE PUDO ACTUALIZAR EL STOCK DEL LOTE', 1;

            SET @CantidadPendiente =
                @CantidadPendiente - @CantidadConsumir;
        END;

        -- CÁLCULO DEL COSTO DE VENTA
        SELECT
            @CantidadTotal = SUM(Cantidad),
            @CostoTotal = SUM(CostoTotalEnSoles)
        FROM dbo.SalidasInventario
        WHERE DetalleVentaID = @DetalleVentaID;

        UPDATE dbo.DetalleVentas
        SET
            CostoTotal = @CostoTotal,
            CostoUnitario =
                @CostoTotal / NULLIF(@CantidadTotal, 0)
        WHERE ID = @DetalleVentaID;

        IF @TransaccionesIniciales = 0
            COMMIT TRANSACTION;

    END TRY
    BEGIN CATCH

        IF @TransaccionesIniciales = 0
        BEGIN
            IF XACT_STATE() <> 0
                ROLLBACK TRANSACTION;
        END
        ELSE IF @PuntoGuardado = 1 AND XACT_STATE() = 1
        BEGIN
            ROLLBACK TRANSACTION PEPSDetalle;
        END;

        THROW;

    END CATCH;
END;
GO


/********************************************************************************************
    5.8 VISTA RESUMEN DE COSTOS DE VENTA
********************************************************************************************/
CREATE OR ALTER VIEW dbo.vwDetalleVentasCostoPEPS
AS
SELECT
    dv.ID AS DetalleVentaID,
    dv.VentaID,
    dv.ProductoID,
    p.Nombre AS Producto,
    dv.Cantidad,
    dv.PrecioUnitario,
    dv.Importe AS ImporteVenta,
    dv.CostoUnitario,
    dv.CostoTotal,
    CASE
        WHEN dv.CostoTotal IS NULL THEN NULL
        ELSE dv.Importe - dv.CostoTotal
    END AS Margen
FROM dbo.DetalleVentas dv
INNER JOIN dbo.Productos p ON p.ID = dv.ProductoID;
GO
