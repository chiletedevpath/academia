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