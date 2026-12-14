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