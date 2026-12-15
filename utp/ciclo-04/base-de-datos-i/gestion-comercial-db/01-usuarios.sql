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
