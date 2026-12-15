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