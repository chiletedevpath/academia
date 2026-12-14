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