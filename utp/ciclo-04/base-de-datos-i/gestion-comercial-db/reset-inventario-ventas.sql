/********************************************************************************************
    REINICIO DE INVENTARIO Y VENTAS
    OBJETIVO:
        - ELIMINAR LOS DATOS OPERATIVOS DE PRUEBA.
        - CONSERVAR USUARIOS, CLIENTES, CATÁLOGOS Y POLÍTICAS DE PRECIOS.

    USO EXCLUSIVO EN UNA BASE DE DATOS DE PRUEBA.

    AUTORIZACIÓN REQUERIDA EN LA MISMA CONEXIÓN:
    EXEC sys.sp_set_session_context N'AcademiaReset', 1;
********************************************************************************************/

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'GestionComercialDB'
   OR ISNULL(TRY_CONVERT(int, SESSION_CONTEXT(N'AcademiaReset')), 0) <> 1
    THROW 51000, N'Reinicio no autorizado en esta conexión o base incorrecta.', 1;

EXEC sys.sp_set_session_context N'AcademiaReset', NULL;

BEGIN TRY
    BEGIN TRANSACTION;

    DELETE FROM dbo.SalidasInventario;
    DELETE FROM dbo.DetalleVentas;
    DELETE FROM dbo.Ventas;
    -- El trigger registra las bajas de ventas; la limpieza incluye esos registros.
    DELETE FROM dbo.AuditoriaVentas;
    DELETE FROM dbo.EntradasInventario;
    DELETE FROM dbo.Productos;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;

PRINT N'Inventario, ventas y auditoría de ventas eliminados. Usuarios, clientes y catálogos se conservaron.';
