/********************************************************************************************
    0. CREACIÓN DE LA BASE DE DATOS
    PROYECTO: GESTIÓN COMERCIAL DB
    AUTOR: ADRIÁN PISCO SOTO
********************************************************************************************/

IF DB_ID(N'GestionComercialDB') IS NULL
BEGIN
    CREATE DATABASE GestionComercialDB;
END;
GO

USE GestionComercialDB;
GO

/********************************************************************************************
    1. MÓDULO DE USUARIOS Y AUDITORÍA
    OBJETIVO:
        - ADMINISTRAR USUARIOS, ROLES Y ESTADOS.
        - VALIDAR LOS DATOS DE REGISTRO.
        - REGISTRAR OPERACIONES DE AUDITORÍA.
        - CARGAR LAS CUENTAS INICIALES DE DEMOSTRACIÓN.
********************************************************************************************/


/********************************************************************************************
    1.1 TABLAS DE CATÁLOGO DE ROLES Y ESTADOS
********************************************************************************************/

USE GestionComercialDB;
GO

IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='Roles')
BEGIN
    CREATE TABLE dbo.Roles (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        Nombre NVARCHAR(50) NOT NULL CONSTRAINT UQ_Roles_Nombre UNIQUE
    );

    INSERT INTO dbo.Roles (Nombre)
    VALUES ('Administrador'), ('Usuario');
END
GO


IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='EstadosUsuario')
BEGIN
    CREATE TABLE dbo.EstadosUsuario (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        Nombre NVARCHAR(20) NOT NULL CONSTRAINT UQ_EstadosUsuario_Nombre UNIQUE
    );

    INSERT INTO dbo.EstadosUsuario (Nombre)
    VALUES ('Activo'), ('Inactivo');
END
GO



/********************************************************************************************
    1.2 TABLA PRINCIPAL DE USUARIOS
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='Usuarios')
BEGIN
    CREATE TABLE dbo.Usuarios (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        Usuario NVARCHAR(50) NOT NULL CONSTRAINT UQ_Usuarios_Usuario UNIQUE,
        ContrasenaHash BINARY(32) NOT NULL,
        RolID INT NOT NULL CONSTRAINT FK_Usuarios_RolID REFERENCES dbo.Roles(ID),
        Correo NVARCHAR(150) NOT NULL CONSTRAINT UQ_Usuarios_Correo UNIQUE,
        NombreReal NVARCHAR(150) NOT NULL DEFAULT 'SIN NOMBRE',
        EstadoID INT NOT NULL CONSTRAINT FK_Usuarios_EstadoID REFERENCES dbo.EstadosUsuario(ID),
        FechaCreacion DATETIMEOFFSET NOT NULL DEFAULT(SYSDATETIMEOFFSET()),
        FechaActualizacion DATETIMEOFFSET NULL
    );
END
GO



/********************************************************************************************
    1.3 VALIDACIÓN DE CORREOS
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_Usuarios_Correo_Valido')
BEGIN
    ALTER TABLE dbo.Usuarios
    ADD CONSTRAINT CK_Usuarios_Correo_Valido
    CHECK (Correo LIKE '%_@_%._%');
END
GO



/********************************************************************************************
    1.4 ÍNDICES DE USUARIOS
********************************************************************************************/

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name='IX_Usuarios_EstadoID')
    CREATE INDEX IX_Usuarios_EstadoID ON dbo.Usuarios(EstadoID);
GO



/********************************************************************************************
    1.5 TABLA DE AUDITORÍA DE USUARIOS
********************************************************************************************/

IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='AuditoriaUsuarios')
BEGIN
    CREATE TABLE dbo.AuditoriaUsuarios (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        UsuarioID INT NOT NULL,
        UsuarioAdminID INT NULL,
        Accion NVARCHAR(200) NOT NULL,
        Fecha DATETIMEOFFSET NOT NULL DEFAULT(SYSDATETIMEOFFSET()),
        IP NVARCHAR(50) NULL,
        FOREIGN KEY (UsuarioID) REFERENCES dbo.Usuarios(ID),
        FOREIGN KEY (UsuarioAdminID) REFERENCES dbo.Usuarios(ID)
    );
END
GO


/********************************************************************************************
    1.6 TRIGGER DE AUDITORÍA DE USUARIOS
********************************************************************************************/
CREATE OR ALTER TRIGGER dbo.TR_Usuarios_Acciones
ON dbo.Usuarios
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    IF TRIGGER_NESTLEVEL(
        OBJECT_ID(N'dbo.TR_Usuarios_Acciones'),
        'AFTER',
        'DML'
    ) > 1
        RETURN;

    DECLARE @AdminID INT =
        TRY_CAST(SESSION_CONTEXT(N'AdminID') AS INT);

    DECLARE @IP NVARCHAR(50) =
        CONVERT(NVARCHAR(50), SESSION_CONTEXT(N'IP'));

    -- CREACIÓN DE USUARIOS
    IF EXISTS (SELECT 1 FROM inserted)
       AND NOT EXISTS (SELECT 1 FROM deleted)
    BEGIN
        INSERT INTO dbo.AuditoriaUsuarios
            (UsuarioID, UsuarioAdminID, Accion, IP)
        SELECT ID, @AdminID, 'USUARIO CREADO', @IP
        FROM inserted;
    END;

    -- MODIFICACIÓN DE USUARIOS
    IF EXISTS (SELECT 1 FROM inserted)
       AND EXISTS (SELECT 1 FROM deleted)
    BEGIN
        INSERT INTO dbo.AuditoriaUsuarios
            (UsuarioID, UsuarioAdminID, Accion, IP)
        SELECT ID, @AdminID, 'USUARIO MODIFICADO', @IP
        FROM inserted;

        UPDATE dbo.Usuarios
        SET FechaActualizacion = SYSDATETIMEOFFSET()
        WHERE ID IN (SELECT ID FROM inserted);
    END;
END;
GO


/********************************************************************************************
    1.7 PROCEDIMIENTO ALMACENADO PARA CREAR USUARIOS
********************************************************************************************/
CREATE OR ALTER PROCEDURE dbo.CrearUsuario
(
    @Usuario NVARCHAR(50),
    @Contrasena NVARCHAR(200),
    @Rol NVARCHAR(50),
    @Correo NVARCHAR(150),
    @NombreReal NVARCHAR(150)
)
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @RolID INT = (SELECT ID FROM dbo.Roles WHERE Nombre = @Rol);
    DECLARE @EstadoID INT = (SELECT ID FROM dbo.EstadosUsuario WHERE Nombre='Activo');

    IF @RolID IS NULL
    BEGIN
        RAISERROR('ROL INVALIDO', 16, 1);
        RETURN;
    END

    INSERT INTO dbo.Usuarios (Usuario, ContrasenaHash, RolID, Correo, NombreReal, EstadoID)
    VALUES (
        @Usuario,
        HASHBYTES('SHA2_256', @Contrasena),
        @RolID,
        @Correo,
        @NombreReal,
        @EstadoID
    );
END
GO


/********************************************************************************************
    1.8 USUARIOS INICIALES DE DEMOSTRACIÓN
********************************************************************************************/

-- CREDENCIALES EXCLUSIVAS DEL ENTORNO ACADÉMICO.

IF NOT EXISTS (
    SELECT 1 FROM dbo.Usuarios
    WHERE Usuario = 'usuario_demo'
)
BEGIN
    EXEC dbo.CrearUsuario
        @Usuario = 'usuario_demo',
        @Contrasena = 'ClaveDemoUsuario2026!',
        @Rol = 'Usuario',
        @Correo = 'usuario.demo@gestioncomercial.test',
        @NombreReal = N'Mariana Torres';
END;

IF NOT EXISTS (
    SELECT 1 FROM dbo.Usuarios
    WHERE Usuario = 'Admin'
)
BEGIN
    EXEC dbo.CrearUsuario
        @Usuario = 'Admin',
        @Contrasena = 'ClaveDemoAdmin2026!',
        @Rol = 'Administrador',
        @Correo = 'admin.demo@gestioncomercial.test',
        @NombreReal = N'Lucía Salazar';
END;

IF NOT EXISTS (
    SELECT 1 FROM dbo.Usuarios
    WHERE Usuario = 'OperadorDemo'
)
BEGIN
    EXEC dbo.CrearUsuario
        @Usuario = 'OperadorDemo',
        @Contrasena = 'ClaveDemoOperador2026!',
        @Rol = 'Usuario',
        @Correo = 'operador.demo@gestioncomercial.test',
        @NombreReal = N'Diego Soto';
END;
GO


/********************************************************************************************
    2. MÓDULO DE CLIENTES
    OBJETIVO:
        - ADMINISTRAR CLIENTES Y SUS DATOS DE IDENTIFICACIÓN.
        - VALIDAR EL FORMATO Y LA UNICIDAD DEL DNI Y RUC.
        - CONTROLAR EL REGISTRO MEDIANTE PROCEDIMIENTOS ALMACENADOS.
********************************************************************************************/

USE GestionComercialDB;
GO

SET ANSI_NULLS ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET QUOTED_IDENTIFIER ON;
SET NUMERIC_ROUNDABORT OFF;
GO

/********************************************************************************************
    2.1 TABLA PRINCIPAL DE CLIENTES
********************************************************************************************/
IF OBJECT_ID(N'dbo.Clientes', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Clientes (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        Nombres NVARCHAR(150) NOT NULL,
        Apellidos NVARCHAR(150) NOT NULL,
        DNI NVARCHAR(15) NOT NULL,
        Direccion NVARCHAR(300) NULL,
        RUC NVARCHAR(20) NULL,
        RazonSocial NVARCHAR(200) NULL,
        FechaCreacion DATETIMEOFFSET NOT NULL
            DEFAULT(SYSDATETIMEOFFSET())
    );
END;
GO

/********************************************************************************************
    2.2 RESTRICCIONES DE UNICIDAD
********************************************************************************************/
IF OBJECT_ID(N'dbo.UQ_Clientes_DNI', N'UQ') IS NULL
BEGIN
    ALTER TABLE dbo.Clientes
    ADD CONSTRAINT UQ_Clientes_DNI UNIQUE (DNI);
END;
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = 'IX_Clientes_RUC_NoNull'
      AND object_id = OBJECT_ID(N'dbo.Clientes')
)
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX IX_Clientes_RUC_NoNull
    ON dbo.Clientes(RUC)
    WHERE RUC IS NOT NULL;
END;
GO

/********************************************************************************************
    2.3 VALIDACIONES DE FORMATO DEL DNI Y RUC
********************************************************************************************/
IF OBJECT_ID(N'dbo.CK_Clientes_DNI_8Digitos', N'C') IS NULL
BEGIN
    ALTER TABLE dbo.Clientes
    ADD CONSTRAINT CK_Clientes_DNI_8Digitos
    CHECK (
        LEN(DNI) = 8
        AND DNI NOT LIKE '%[^0-9]%'
    );
END;
GO

IF OBJECT_ID(N'dbo.CK_Clientes_RUC_11Digitos', N'C') IS NULL
BEGIN
    ALTER TABLE dbo.Clientes
    ADD CONSTRAINT CK_Clientes_RUC_11Digitos
    CHECK (
        RUC IS NULL
        OR (
            LEN(RUC) = 11
            AND RUC NOT LIKE '%[^0-9]%'
        )
    );
END;
GO

IF OBJECT_ID(N'dbo.CK_Clientes_RUC_Prefijo', N'C') IS NULL
BEGIN
    ALTER TABLE dbo.Clientes
    ADD CONSTRAINT CK_Clientes_RUC_Prefijo
    CHECK (
        RUC IS NULL
        OR LEFT(RUC, 2) IN (
            '10', '20', '15', '17',
            '16', '21', '22', '23'
        )
    );
END;
GO


/********************************************************************************************
    2.4 PROCEDIMIENTO PARA REGISTRAR CLIENTES
********************************************************************************************/
CREATE OR ALTER PROCEDURE dbo.CargarCliente
(
    @Nombres      NVARCHAR(150),
    @Apellidos    NVARCHAR(150),
    @DNI          NVARCHAR(15),
    @Direccion    NVARCHAR(300)=NULL,
    @RUC          NVARCHAR(20)=NULL,
    @RazonSocial  NVARCHAR(200)=NULL
)
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (SELECT 1 FROM dbo.Clientes WHERE DNI = @DNI)
    BEGIN
        RAISERROR(N'DNI YA EXISTE', 16, 1);
        RETURN;
    END;

    IF @RUC IS NOT NULL AND EXISTS(SELECT 1 FROM dbo.Clientes WHERE RUC = @RUC)
    BEGIN
        RAISERROR('RUC YA EXISTE', 16, 1);
        RETURN;
    END

    IF @RUC IS NOT NULL AND (@RazonSocial IS NULL OR @Direccion IS NULL)
    BEGIN
        RAISERROR('CLIENTE CON RUC DEBE TENER RAZON SOCIAL Y DIRECCION', 16, 1);
        RETURN;
    END

    INSERT INTO dbo.Clientes (Nombres,Apellidos,DNI,Direccion,RUC,RazonSocial)
    VALUES (@Nombres,@Apellidos,@DNI,@Direccion,@RUC,@RazonSocial);
END;
GO

/********************************************************************************************
    3. MÓDULO DE CLASIFICACIÓN DE PRODUCTOS
    OBJETIVO:
        - ADMINISTRAR FAMILIAS, GRUPOS, MARCAS, UNIDADES Y LÍNEAS.
        - EVITAR DUPLICIDADES EN LOS CATÁLOGOS.
        - MANTENER LA INTEGRIDAD DE LAS RELACIONES.
********************************************************************************************/

USE GestionComercialDB;
GO

/********************************************************************************************
    3.1 TABLAS DE CLASIFICACIÓN
********************************************************************************************/

-- TABLA FAMILIAS
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'Familias')
BEGIN
    CREATE TABLE dbo.Familias (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        Nombre NVARCHAR(120) NOT NULL
            CONSTRAINT UQ_Familias_Nombre UNIQUE,
        Estado NVARCHAR(20) NOT NULL DEFAULT 'Activo'
            CONSTRAINT CK_Familias_Estado CHECK (Estado IN ('Activo','Inactivo'))
    );
END;
GO

-- TABLA GRUPOS
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'Grupos')
BEGIN
    CREATE TABLE dbo.Grupos (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        FamiliaID INT NOT NULL,
        Nombre NVARCHAR(120) NOT NULL,
        Estado NVARCHAR(20) NOT NULL DEFAULT 'Activo'
            CONSTRAINT CK_Grupos_Estado CHECK (Estado IN ('Activo','Inactivo')),
        FOREIGN KEY (FamiliaID) REFERENCES dbo.Familias(ID)
    );
END;
GO

-- TABLA MARCAS
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'Marcas')
BEGIN
    CREATE TABLE dbo.Marcas (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        Nombre NVARCHAR(120) NOT NULL
            CONSTRAINT UQ_Marcas_Nombre UNIQUE,
        Estado NVARCHAR(20) NOT NULL DEFAULT 'Activo'
            CONSTRAINT CK_Marcas_Estado CHECK (Estado IN ('Activo','Inactivo'))
    );
END;
GO

-- TABLA UNIDADES DE MEDIDA
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'UnidadesMedida')
BEGIN
    CREATE TABLE dbo.UnidadesMedida (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        Nombre NVARCHAR(80) NOT NULL,
        Abreviatura NVARCHAR(10) NOT NULL,
        Estado NVARCHAR(20) NOT NULL DEFAULT 'Activo'
            CONSTRAINT CK_UnidadesMedida_Estado CHECK (Estado IN ('Activo','Inactivo'))
    );
END;
GO

-- TABLA LINEAS
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'Lineas')
BEGIN
    CREATE TABLE dbo.Lineas (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        FamiliaID INT NOT NULL,
        Nombre NVARCHAR(150) NOT NULL,
        Estado NVARCHAR(20) NOT NULL DEFAULT 'Activo'
            CONSTRAINT CK_Lineas_Estado CHECK (Estado IN ('Activo','Inactivo')),
        CONSTRAINT FK_Lineas_Familia FOREIGN KEY (FamiliaID) REFERENCES dbo.Familias(ID)
    );
END;
GO



/********************************************************************************************
    3.2 RESTRICCIONES DE UNICIDAD
********************************************************************************************/

-- UNICIDAD EN UNIDADES DE MEDIDA (NOMBRE)
IF NOT EXISTS (
    SELECT 1 FROM sys.objects 
    WHERE name = 'UQ_UnidadesMedida_Nombre' AND type = 'UQ'
)
BEGIN
    ALTER TABLE dbo.UnidadesMedida
    ADD CONSTRAINT UQ_UnidadesMedida_Nombre UNIQUE (Nombre);
END;
GO

-- UNICIDAD EN UNIDADES DE MEDIDA (ABREVIATURA)
IF NOT EXISTS (
    SELECT 1 FROM sys.objects 
    WHERE name = 'UQ_UnidadesMedida_Abreviatura' AND type = 'UQ'
)
BEGIN
    ALTER TABLE dbo.UnidadesMedida
    ADD CONSTRAINT UQ_UnidadesMedida_Abreviatura UNIQUE (Abreviatura);
END;
GO

-- GRUPOS ÚNICOS POR FAMILIA
IF NOT EXISTS (
    SELECT 1 FROM sys.objects 
    WHERE name = 'UQ_Grupos_Familia_Nombre' AND type = 'UQ'
)
BEGIN
    ALTER TABLE dbo.Grupos
    ADD CONSTRAINT UQ_Grupos_Familia_Nombre UNIQUE (FamiliaID, Nombre);
END;
GO

-- LINEAS ÚNICAS POR FAMILIA
IF NOT EXISTS (
    SELECT 1 FROM sys.objects 
    WHERE name = 'UQ_Lineas_Familia_Nombre' AND type = 'UQ'
)
BEGIN
    ALTER TABLE dbo.Lineas
    ADD CONSTRAINT UQ_Lineas_Familia_Nombre UNIQUE (FamiliaID, Nombre);
END;
GO



/********************************************************************************************
    3.3 ÍNDICES DE CLASIFICACIÓN
********************************************************************************************/

-- INDICE EN GRUPOS POR FAMILIA
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes 
    WHERE name = 'IX_Grupos_FamiliaID'
)
BEGIN
    CREATE INDEX IX_Grupos_FamiliaID ON dbo.Grupos(FamiliaID);
END;
GO

-- INDICE EN LINEAS POR FAMILIA
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes 
    WHERE name = 'IX_Lineas_FamiliaID'
)
BEGIN
    CREATE INDEX IX_Lineas_FamiliaID ON dbo.Lineas(FamiliaID);
END;
GO

/********************************************************************************************
    3.4 CARGA INICIAL DE UNIDADES DE MEDIDA
********************************************************************************************/
INSERT INTO dbo.UnidadesMedida (
    Nombre,
    Abreviatura,
    Estado
)
SELECT
    datos.Nombre,
    datos.Abreviatura,
    N'Activo'
FROM (
    VALUES
        (N'Unidad', N'UND'),
        (N'Galón', N'GLN'),
        (N'Juego', N'JGO'),
        (N'Kilogramo', N'KG'),
        (N'Par', N'PAR')
) AS datos (Nombre, Abreviatura)
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.UnidadesMedida um
    WHERE um.Nombre = datos.Nombre
);
GO

/********************************************************************************************
    4. MÓDULO DE PRODUCTOS E INVENTARIO
    OBJETIVO:
        - ADMINISTRAR EL CATÁLOGO DE PRODUCTOS.
        - RELACIONAR PRODUCTOS CON LOS CATÁLOGOS DE CLASIFICACIÓN.
        - REGISTRAR ENTRADAS DE INVENTARIO POR LOTES.
        - CONTROLAR LAS EXISTENCIAS DISPONIBLES.
********************************************************************************************/
USE GestionComercialDB;
GO

/********************************************************************************************
    4.1 TABLA PRINCIPAL DE PRODUCTOS
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'Productos' AND schema_id = SCHEMA_ID('dbo'))
BEGIN
    CREATE TABLE dbo.Productos (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        Codigo NVARCHAR(30) NOT NULL CONSTRAINT UQ_Productos_Codigo UNIQUE,
        Nombre NVARCHAR(150) NOT NULL,
        FamiliaID INT NULL,
        GrupoID INT NULL,
        MarcaID INT NULL,
        UnidadMedidaID INT NULL,
        LineaID INT NULL,
        PrecioCompra DECIMAL(10,2) NULL,
        PrecioVenta DECIMAL(10,2) NULL,
        StockMinimo INT NOT NULL DEFAULT 0
            CONSTRAINT CK_Productos_StockMinimo
            CHECK (StockMinimo >= 0),
        Estado NVARCHAR(20) NOT NULL DEFAULT 'Activo'
            CONSTRAINT CK_Productos_Estado CHECK (Estado IN ('Activo','Inactivo')),
        FechaCreacion DATETIMEOFFSET NOT NULL DEFAULT(SYSDATETIMEOFFSET()),
        FechaActualizacion DATETIMEOFFSET NULL,
        CONSTRAINT FK_Productos_Familia FOREIGN KEY (FamiliaID) REFERENCES dbo.Familias(ID),
        CONSTRAINT FK_Productos_Grupo FOREIGN KEY (GrupoID) REFERENCES dbo.Grupos(ID),
        CONSTRAINT FK_Productos_Marca FOREIGN KEY (MarcaID) REFERENCES dbo.Marcas(ID),
        CONSTRAINT FK_Productos_UnidadMedida FOREIGN KEY (UnidadMedidaID) REFERENCES dbo.UnidadesMedida(ID),
        CONSTRAINT FK_Productos_Linea FOREIGN KEY (LineaID) REFERENCES dbo.Lineas(ID)
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Productos_Nombre')
BEGIN
    CREATE INDEX IX_Productos_Nombre ON dbo.Productos(Nombre);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Productos_Estado')
BEGIN
    CREATE INDEX IX_Productos_Estado ON dbo.Productos(Estado);
END;
GO

/********************************************************************************************
    4.2 TABLA DE ENTRADAS DE INVENTARIO
    CADA REGISTRO REPRESENTA UNA COMPRA O INGRESO DE STOCK.
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'EntradasInventario' AND schema_id = SCHEMA_ID('dbo'))
BEGIN
    CREATE TABLE dbo.EntradasInventario (
        ID INT IDENTITY(1,1) PRIMARY KEY,
        ProductoID INT NOT NULL,
        Cantidad INT NOT NULL,
        StockDisponible INT NOT NULL,
        PrecioCompra DECIMAL(10,2) NOT NULL,
        Moneda NVARCHAR(10) NOT NULL
            CONSTRAINT CK_EntradasInventario_Moneda CHECK (Moneda IN ('PEN','USD')),
        TipoCambio DECIMAL(10,4) NOT NULL,
        CostoUnitarioEnSoles AS (
            CASE
                WHEN Moneda = 'USD' THEN PrecioCompra * TipoCambio
                ELSE PrecioCompra
            END
        ),
        FechaCompra DATETIME NOT NULL DEFAULT(GETDATE()),

        CONSTRAINT CK_EntradasInventario_Cantidad
            CHECK (Cantidad > 0),

        CONSTRAINT CK_EntradasInventario_Stock
            CHECK (
                StockDisponible >= 0
                AND StockDisponible <= Cantidad
            ),

        CONSTRAINT CK_EntradasInventario_Precio
            CHECK (PrecioCompra >= 0),

        CONSTRAINT CK_EntradasInventario_TipoCambio
            CHECK (TipoCambio > 0),

        CONSTRAINT FK_EntradasInventario_Producto
            FOREIGN KEY (ProductoID) REFERENCES dbo.Productos(ID)
    );
END;
GO

/********************************************************************************************
    4.3 PROCEDIMIENTO PARA REGISTRAR ENTRADAS DE INVENTARIO
********************************************************************************************/
CREATE OR ALTER PROCEDURE dbo.RegistrarEntradaInventario
(
    @ProductoID INT,
    @Cantidad INT,
    @PrecioCompra DECIMAL(10,2),
    @Moneda NVARCHAR(10),
    @TipoCambio DECIMAL(10,4)
)
AS
BEGIN
    SET NOCOUNT ON;

    IF NOT EXISTS (
        SELECT 1
        FROM dbo.Productos
        WHERE ID = @ProductoID
    )
    BEGIN
        RAISERROR(N'PRODUCTO NO ENCONTRADO', 16, 1);
        RETURN;
    END;

    IF @Cantidad IS NULL OR @Cantidad <= 0
    BEGIN
        RAISERROR(
            N'LA CANTIDAD DEBE SER MAYOR A CERO', 16, 1
        );
        RETURN;
    END;

    IF @PrecioCompra IS NULL OR @PrecioCompra < 0
    BEGIN
        RAISERROR(
            N'EL PRECIO DE COMPRA NO PUEDE SER NEGATIVO', 16, 1
        );
        RETURN;
    END;

    IF @Moneda IS NULL OR @Moneda NOT IN ('PEN', 'USD')
    BEGIN
        RAISERROR(
            N'MONEDA INVÁLIDA. USE PEN O USD', 16, 1
        );
        RETURN;
    END;

    IF @TipoCambio IS NULL OR @TipoCambio <= 0
    BEGIN
        RAISERROR(N'TIPO DE CAMBIO INVÁLIDO', 16, 1);
        RETURN;
    END;

    INSERT INTO dbo.EntradasInventario (
        ProductoID,
        Cantidad,
        StockDisponible,
        PrecioCompra,
        Moneda,
        TipoCambio
    )
    VALUES (
        @ProductoID,
        @Cantidad,
        @Cantidad,
        @PrecioCompra,
        @Moneda,
        @TipoCambio
    );
END;
GO

/********************************************************************************************
    4.4 CONSULTA DE STOCK DISPONIBLE POR PRODUCTO
********************************************************************************************/
CREATE OR ALTER VIEW dbo.vwStockDisponibleProductos
AS
SELECT
    p.ID AS ProductoID,
    p.Codigo,
    p.Nombre AS Producto,
    ISNULL(SUM(ei.StockDisponible), 0) AS StockDisponible
FROM dbo.Productos p
LEFT JOIN dbo.EntradasInventario ei ON ei.ProductoID = p.ID
GROUP BY p.ID, p.Codigo, p.Nombre;
GO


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


/********************************************************************************************
    6. MÓDULO DE POLÍTICAS DE PRECIOS
    OBJETIVO:
        - DEFINIR POLÍTICAS SEGÚN RANGOS DE COSTO.
        - ADMINISTRAR RECARGOS PORCENTUALES.
        - ACTUALIZAR PRECIOS DE VENTA.
        - CONTROLAR LA VIGENCIA DE LAS POLÍTICAS.
********************************************************************************************/

USE GestionComercialDB;
GO


/********************************************************************************************
    6.1 TABLA DE POLÍTICAS DE PRECIOS
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'PoliticaPrecios')
BEGIN
    CREATE TABLE dbo.PoliticaPrecios (
        ID INT IDENTITY(1,1) PRIMARY KEY,

        RangoMin DECIMAL(10,2) NOT NULL,
        RangoMax DECIMAL(10,2) NULL,              -- NULL = SIN LIMITE SUPERIOR

        MargenPorcentaje DECIMAL(5,2) NOT NULL, -- RECARGO PORCENTUAL SOBRE EL COSTO

        Estado NVARCHAR(20) NOT NULL DEFAULT 'Activo'
            CONSTRAINT CK_PoliticaPrecios_Estado CHECK (Estado IN ('Activo','Inactivo')),

        FechaCreacion DATETIMEOFFSET NOT NULL DEFAULT SYSDATETIMEOFFSET(),
        FechaActualizacion DATETIMEOFFSET NULL,

        CONSTRAINT CK_PoliticaPrecios_RangoMin
            CHECK (RangoMin >= 0),

        CONSTRAINT CK_PoliticaPrecios_Rango
            CHECK (
                RangoMax IS NULL
                OR RangoMax > RangoMin
            ),

        CONSTRAINT CK_PoliticaPrecios_Margen
            CHECK (MargenPorcentaje >= 0)
    );
END;
GO


/********************************************************************************************
    6.2 CARGA INICIAL DE POLÍTICAS
********************************************************************************************/
IF NOT EXISTS (SELECT 1 FROM dbo.PoliticaPrecios)
BEGIN
    INSERT INTO dbo.PoliticaPrecios (RangoMin, RangoMax, MargenPorcentaje)
    VALUES
    (0.00, 10.00, 60.00),
    (10.00, 50.00, 40.00),
    (50.00, NULL, 25.00);
END;
GO


/********************************************************************************************
    6.3 VISTA DE POLÍTICAS DE PRECIOS
********************************************************************************************/
CREATE OR ALTER VIEW dbo.vwPoliticaPrecios
AS
SELECT
    ID,
    RangoMin,
    RangoMax,
    MargenPorcentaje,
    Estado,
    FechaCreacion,
    FechaActualizacion
FROM dbo.PoliticaPrecios;
GO


/********************************************************************************************
    6.4 PROCEDIMIENTO PARA APLICAR POLÍTICAS DE PRECIOS
********************************************************************************************/
CREATE OR ALTER PROCEDURE dbo.AplicarPoliticasDePrecio
AS
BEGIN
    SET NOCOUNT ON;

    -- VALIDACIÓN DE RANGOS ACTIVOS
    IF EXISTS (
        SELECT 1
        FROM dbo.PoliticaPrecios p1
        INNER JOIN dbo.PoliticaPrecios p2
            ON p1.ID < p2.ID
        WHERE p1.Estado = 'Activo'
        AND p2.Estado = 'Activo'
        AND (
            p1.RangoMax IS NULL
            OR p2.RangoMin < p1.RangoMax
        )
        AND (
            p2.RangoMax IS NULL
            OR p1.RangoMin < p2.RangoMax
        )
    )
    BEGIN
        THROW 51007,
            N'EXISTEN POLÍTICAS ACTIVAS CON RANGOS SUPERPUESTOS', 1;
    END;

    DECLARE @RangoMin DECIMAL(10,2),
            @RangoMax DECIMAL(10,2),
            @Margen DECIMAL(5,2);

    DECLARE Politicas CURSOR LOCAL FAST_FORWARD FOR
        SELECT RangoMin, RangoMax, MargenPorcentaje
        FROM dbo.PoliticaPrecios
        WHERE Estado = 'Activo'
        ORDER BY RangoMin ASC;

    OPEN Politicas;
    FETCH NEXT FROM Politicas INTO @RangoMin, @RangoMax, @Margen;

    WHILE @@FETCH_STATUS = 0
    BEGIN
        UPDATE dbo.Productos
        SET PrecioVenta = ROUND(PrecioCompra * (1 + @Margen / 100), 2),
            FechaActualizacion = SYSDATETIMEOFFSET()
        WHERE PrecioCompra IS NOT NULL
          AND (
                (@RangoMax IS NULL AND PrecioCompra >= @RangoMin)
                OR
                (PrecioCompra >= @RangoMin AND PrecioCompra < @RangoMax)
              );

        FETCH NEXT FROM Politicas INTO @RangoMin, @RangoMax, @Margen;
    END;

    CLOSE Politicas;
    DEALLOCATE Politicas;
END;
GO


/********************************************************************************************
    6.5 PROCEDIMIENTO PARA ACTUALIZAR POLÍTICAS DE PRECIOS
********************************************************************************************/
CREATE OR ALTER PROCEDURE dbo.ActualizarPoliticaPrecio
(
    @ID INT,
    @RangoMin DECIMAL(10,2),
    @RangoMax DECIMAL(10,2),
    @MargenPorcentaje DECIMAL(5,2),
    @Estado NVARCHAR(20)
)
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE dbo.PoliticaPrecios
    SET 
        RangoMin = @RangoMin,
        RangoMax = @RangoMax,
        MargenPorcentaje = @MargenPorcentaje,
        Estado = @Estado,
        FechaActualizacion = SYSDATETIMEOFFSET()
    WHERE ID = @ID;
END;
GO


/********************************************************************************************
    6.6 PROCEDIMIENTO PARA REGISTRAR POLÍTICAS DE PRECIOS
********************************************************************************************/
CREATE OR ALTER PROCEDURE dbo.CrearPoliticaPrecio
(
    @RangoMin DECIMAL(10,2),
    @RangoMax DECIMAL(10,2),
    @MargenPorcentaje DECIMAL(5,2)
)
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO dbo.PoliticaPrecios (RangoMin, RangoMax, MargenPorcentaje)
    VALUES (@RangoMin, @RangoMax, @MargenPorcentaje);
END;
GO


/********************************************************************************************
    6.7 PROCEDIMIENTO PARA DESACTIVAR POLÍTICAS DE PRECIOS
********************************************************************************************/
CREATE OR ALTER PROCEDURE dbo.DesactivarPoliticaPrecio
(
    @ID INT
)
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE dbo.PoliticaPrecios
    SET Estado = 'Inactivo',
        FechaActualizacion = SYSDATETIMEOFFSET()
    WHERE ID = @ID;
END;
GO

/********************************************************************************************
    7. CONSULTAS DE VALIDACIÓN
    OBJETIVO:
        - COMPROBAR LOS REGISTROS DE LOS MÓDULOS.
        - CONSULTAR LAS RELACIONES ENTRE ENTIDADES.
        - VERIFICAR INVENTARIO, VENTAS, AUDITORÍA Y POLÍTICAS DE PRECIOS.
********************************************************************************************/

USE GestionComercialDB;
GO

/********************************************************************************************
    7.1 RESUMEN DE REGISTROS POR TABLA
********************************************************************************************/
SELECT 'Roles' AS Tabla, COUNT(*) AS Registros FROM dbo.Roles
UNION ALL SELECT 'EstadosUsuario', COUNT(*) FROM dbo.EstadosUsuario
UNION ALL SELECT 'Usuarios', COUNT(*) FROM dbo.Usuarios
UNION ALL SELECT 'AuditoriaUsuarios', COUNT(*) FROM dbo.AuditoriaUsuarios
UNION ALL SELECT 'Clientes', COUNT(*) FROM dbo.Clientes
UNION ALL SELECT 'Familias', COUNT(*) FROM dbo.Familias
UNION ALL SELECT 'Grupos', COUNT(*) FROM dbo.Grupos
UNION ALL SELECT 'Marcas', COUNT(*) FROM dbo.Marcas
UNION ALL SELECT 'UnidadesMedida', COUNT(*) FROM dbo.UnidadesMedida
UNION ALL SELECT 'Lineas', COUNT(*) FROM dbo.Lineas
UNION ALL SELECT 'Productos', COUNT(*) FROM dbo.Productos
UNION ALL SELECT 'EntradasInventario', COUNT(*) FROM dbo.EntradasInventario
UNION ALL SELECT 'SalidasInventario', COUNT(*) FROM dbo.SalidasInventario
UNION ALL SELECT 'Ventas', COUNT(*) FROM dbo.Ventas
UNION ALL SELECT 'DetalleVentas', COUNT(*) FROM dbo.DetalleVentas
UNION ALL SELECT 'AuditoriaVentas', COUNT(*) FROM dbo.AuditoriaVentas
UNION ALL SELECT 'PoliticaPrecios', COUNT(*) FROM dbo.PoliticaPrecios;
GO

/********************************************************************************************
    7.2 USUARIOS Y AUDITORÍA
********************************************************************************************/
SELECT
    u.ID,
    u.Usuario,
    u.Correo,
    r.Nombre AS Rol,
    eu.Nombre AS Estado,
    u.FechaCreacion
FROM dbo.Usuarios u
INNER JOIN dbo.Roles r ON r.ID = u.RolID
INNER JOIN dbo.EstadosUsuario eu ON eu.ID = u.EstadoID
ORDER BY u.ID;
GO

SELECT TOP 20
    au.ID,
    u.Usuario AS UsuarioAfectado,
    au.Accion,
    au.Fecha
FROM dbo.AuditoriaUsuarios au
LEFT JOIN dbo.Usuarios u ON u.ID = au.UsuarioID
ORDER BY au.Fecha DESC;
GO

/********************************************************************************************
    7.3 CLIENTES
********************************************************************************************/
SELECT TOP 20
    ID,
    Nombres,
    Apellidos,
    DNI,
    RUC,
    RazonSocial,
    FechaCreacion
FROM dbo.Clientes
ORDER BY ID;
GO

/********************************************************************************************
    7.4 PRODUCTOS, CATÁLOGOS E INVENTARIO
********************************************************************************************/
SELECT TOP 20
    p.ID,
    p.Codigo,
    p.Nombre,
    f.Nombre AS Familia,
    g.Nombre AS Grupo,
    m.Nombre AS Marca,
    um.Abreviatura AS Unidad,
    l.Nombre AS Linea,
    p.PrecioCompra,
    p.PrecioVenta,
    p.StockMinimo,
    p.Estado
FROM dbo.Productos p
LEFT JOIN dbo.Familias f ON f.ID = p.FamiliaID
LEFT JOIN dbo.Grupos g ON g.ID = p.GrupoID
LEFT JOIN dbo.Marcas m ON m.ID = p.MarcaID
LEFT JOIN dbo.UnidadesMedida um ON um.ID = p.UnidadMedidaID
LEFT JOIN dbo.Lineas l ON l.ID = p.LineaID
ORDER BY p.ID;
GO

SELECT
    ProductoID,
    Codigo,
    Producto,
    StockDisponible
FROM dbo.vwStockDisponibleProductos
ORDER BY ProductoID;
GO

/********************************************************************************************
    7.5 VENTAS Y COSTOS PEPS
********************************************************************************************/
SELECT TOP 30 *
FROM dbo.vwVentasDetalladas
ORDER BY IDVenta DESC;
GO

SELECT TOP 30 *
FROM dbo.vwDetalleVentasCostoPEPS
ORDER BY DetalleVentaID DESC;
GO

SELECT TOP 20
    av.ID,
    av.VentaID,
    av.Accion,
    av.Fecha
FROM dbo.AuditoriaVentas av
ORDER BY av.Fecha DESC;
GO

/********************************************************************************************
    7.6 POLÍTICAS DE PRECIOS
********************************************************************************************/
SELECT *
FROM dbo.vwPoliticaPrecios
ORDER BY RangoMin;
GO