# Query 20 - Implementacion de capa documental NoSQL con MongoDB

## Proyecto

Sistema de Gestion de Pedidos, Ventas e Inventario para ComidaPerucha.

## Curso

Base de Datos II.

## Motor principal

PostgreSQL.

## Motor NoSQL

MongoDB.

## Objetivo

Documentar el procedimiento usado para transformar datos consolidados de PostgreSQL en documentos JSON, exportarlos como archivos JSONL e importarlos en MongoDB como colecciones documentales.

Esta etapa no reemplaza PostgreSQL. PostgreSQL se mantiene como motor transaccional y distribuido principal. MongoDB se implementa como una capa documental de consulta, tipo read model, orientada a reportes y analisis.

---

## 1. Alcance real de la capa NoSQL

La capa NoSQL implementada en este proyecto cumple el siguiente flujo:

```txt
PostgreSQL distribuido
        |
Vistas globales consolidadas
        |
Vistas JSON vw_mongo_*
        |
Archivos JSONL en exports/
        |
MongoDB local o MongoDB en Docker
        |
Colecciones documentales consultables
```

No se integra MongoDB al backend Spring Boot en esta etapa. La demostracion se centra en probar que los datos relacionales y distribuidos pueden convertirse en documentos NoSQL y consultarse en MongoDB.

---

## 2. Requisitos previos

- PostgreSQL en ejecucion.
- Base central `comidaperucha_central_db` creada.
- Scripts previos ejecutados hasta crear las vistas `vw_mongo_*`.
- MongoDB instalado localmente o Docker Desktop iniciado.
- MongoDB Shell (`mongosh`) disponible para ejecutar consultas desde consola.
- MongoDB Database Tools disponible para usar `mongoimport` desde consola.
- MongoDB Compass disponible si se prefieren Playgrounds para consultas.
- Si se usa Docker: imagen oficial `mongo:7` descargada.
- Carpeta local `exports/` creada en la raiz del proyecto.

La carpeta `exports/` esta ignorada por Git porque contiene archivos generados localmente.

---

## 3. Vistas PostgreSQL y colecciones MongoDB

| Vista PostgreSQL | Coleccion MongoDB |
|---|---|
| `vw_mongo_productos_catalogo` | `productos_catalogo` |
| `vw_mongo_inventario_distribuido` | `inventario_distribuido` |
| `vw_mongo_ventas_por_local` | `ventas_por_local` |
| `vw_mongo_productos_mas_vendidos` | `productos_mas_vendidos` |
| `vw_mongo_resumen_pagos` | `resumen_pagos` |
| `vw_mongo_resumen_ejecutivo_distribuido` | `resumen_ejecutivo_distribuido` |

Cada vista devuelve una columna llamada `documento`, que contiene un objeto JSON compatible con MongoDB.

---

## 4. Preparar MongoDB

El proyecto puede trabajar con dos formas de ejecucion:

| Modo | Uso recomendado |
|---|---|
| MongoDB local | Sustentacion en maquina propia |
| MongoDB en Docker | Entorno reproducible sin instalar el motor en Windows |

### 4.1 Verificar MongoDB local

```powershell
# Verifica conexion al MongoDB instalado localmente.
mongosh "mongodb://localhost:27017" --eval "db.adminCommand({ ping: 1 })"
```

Si PowerShell no reconoce `mongosh`, instalar MongoDB Shell o usar MongoDB Compass con un Playground conectado a:

```txt
mongodb://localhost:27017
```

Verificar `mongoimport` para cargas locales:

```powershell
# Verifica que MongoDB Database Tools este disponible en PATH.
mongoimport --version
```

Si PowerShell no reconoce `mongoimport`, instalar MongoDB Database Tools o agregar su carpeta `bin` al PATH.

### 4.2 Verificar Docker

Este bloque solo aplica si se usa MongoDB con Docker.

```powershell
# Verifica que Docker Desktop este activo y que la terminal pueda conectarse al motor Docker.
docker ps
```

### 4.3 Verificar o descargar imagen MongoDB

```powershell
# Lista si la imagen oficial de MongoDB ya esta descargada localmente.
docker images mongo
```

```powershell
# Descarga la imagen oficial de MongoDB version 7.
docker pull mongo:7
```

### 4.4 Crear contenedor MongoDB

```powershell
# Crea y levanta un contenedor MongoDB para el proyecto.
# Cambiar --name si se desea otro nombre de contenedor.
# Cambiar -p HOST:CONTENEDOR si el puerto local 27017 esta ocupado.
docker run -d --name comidaperucha_mongo -p 27017:27017 mongo:7
```

### 4.5 Probar consola MongoDB en Docker

```powershell
# Abre mongosh dentro del contenedor, sin instalar mongosh en Windows.
docker exec -it comidaperucha_mongo mongosh
```

Dentro de `mongosh`:

```javascript
show dbs
exit
```

---

## 5. Verificar vistas JSON en PostgreSQL

```powershell
# Verifica que existan las vistas JSON preparadas para MongoDB.
# Cambiar -U si el usuario PostgreSQL no es postgres.
# Cambiar -h si PostgreSQL no esta en localhost.
# Cambiar -p si PostgreSQL usa otro puerto.
# Cambiar -d si la base central tiene otro nombre.
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "SELECT table_name FROM information_schema.views WHERE table_schema = 'public' AND table_name LIKE 'vw_mongo_%' ORDER BY table_name;"
```

Resultado esperado:

```txt
vw_mongo_inventario_distribuido
vw_mongo_productos_catalogo
vw_mongo_productos_mas_vendidos
vw_mongo_resumen_ejecutivo_distribuido
vw_mongo_resumen_pagos
vw_mongo_ventas_por_local
```

---

## 6. Crear carpeta local de exportacion

Ejecutar desde la raiz del proyecto:

```powershell
# Crea la carpeta local para archivos JSONL generados.
mkdir exports
```

La carpeta correcta debe quedar en:

```txt
utp-comidaperucha-bd-backend/exports/
```

No usar accidentalmente:

```txt
C:\Users\Adria\exports
```

---

## 7. Exportar JSONL desde PostgreSQL

Se recomienda usar `\copy` de `psql`, no una tuberia PowerShell, para evitar problemas de codificacion con tildes y caracteres especiales.

Los comandos no incluyen password en linea. Si PostgreSQL solicita contrasena, ingresarla de forma interactiva.

```powershell
# Exporta catalogo de productos.
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "\copy (SELECT documento::TEXT FROM vw_mongo_productos_catalogo) TO 'exports/productos_catalogo.jsonl' WITH (FORMAT text, ENCODING 'UTF8')"
```

```powershell
# Exporta inventario distribuido.
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "\copy (SELECT documento::TEXT FROM vw_mongo_inventario_distribuido) TO 'exports/inventario_distribuido.jsonl' WITH (FORMAT text, ENCODING 'UTF8')"
```

```powershell
# Exporta ventas por local.
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "\copy (SELECT documento::TEXT FROM vw_mongo_ventas_por_local) TO 'exports/ventas_por_local.jsonl' WITH (FORMAT text, ENCODING 'UTF8')"
```

```powershell
# Exporta productos mas vendidos.
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "\copy (SELECT documento::TEXT FROM vw_mongo_productos_mas_vendidos) TO 'exports/productos_mas_vendidos.jsonl' WITH (FORMAT text, ENCODING 'UTF8')"
```

```powershell
# Exporta resumen de pagos.
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "\copy (SELECT documento::TEXT FROM vw_mongo_resumen_pagos) TO 'exports/resumen_pagos.jsonl' WITH (FORMAT text, ENCODING 'UTF8')"
```

```powershell
# Exporta resumen ejecutivo distribuido.
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "\copy (SELECT documento::TEXT FROM vw_mongo_resumen_ejecutivo_distribuido) TO 'exports/resumen_ejecutivo_distribuido.jsonl' WITH (FORMAT text, ENCODING 'UTF8')"
```

Validar archivos generados:

```powershell
# Lista los archivos JSONL generados.
Get-ChildItem exports
```

Resultado esperado:

```txt
inventario_distribuido.jsonl
productos_catalogo.jsonl
productos_mas_vendidos.jsonl
resumen_ejecutivo_distribuido.jsonl
resumen_pagos.jsonl
ventas_por_local.jsonl
```

---

## 8. Validar codificacion UTF-8

Validar un archivo por contenido real:

```powershell
# Cambiar la ruta si el proyecto esta en otra carpeta.
$ruta = "C:\Users\Adria\Repositorio Local ChileteDevPath\utp-comidaperucha-bd-backend\exports\productos_catalogo.jsonl"
$bytes = [System.IO.File]::ReadAllBytes($ruta)
$textoUtf8 = [System.Text.Encoding]::UTF8.GetString($bytes)
$textoUtf8.Contains("producto_id")
```

Para validar una palabra con tilde, usar el texto exacto esperado del entorno local.

Nota tecnica: si PowerShell muestra caracteres raros en consola, no concluir de inmediato que el archivo esta corrupto. Validar por bytes o por comparacion directa antes de corregir datos.

---

## 9. Importar colecciones en MongoDB local

Nombre de la base NoSQL:

```txt
comidaperucha_nosql_db
```

Ejecutar desde la raiz del proyecto:

```powershell
mongoimport --uri "mongodb://localhost:27017/comidaperucha_nosql_db" --collection productos_catalogo --file exports/productos_catalogo.jsonl --drop
mongoimport --uri "mongodb://localhost:27017/comidaperucha_nosql_db" --collection inventario_distribuido --file exports/inventario_distribuido.jsonl --drop
mongoimport --uri "mongodb://localhost:27017/comidaperucha_nosql_db" --collection ventas_por_local --file exports/ventas_por_local.jsonl --drop
mongoimport --uri "mongodb://localhost:27017/comidaperucha_nosql_db" --collection productos_mas_vendidos --file exports/productos_mas_vendidos.jsonl --drop
mongoimport --uri "mongodb://localhost:27017/comidaperucha_nosql_db" --collection resumen_pagos --file exports/resumen_pagos.jsonl --drop
mongoimport --uri "mongodb://localhost:27017/comidaperucha_nosql_db" --collection resumen_ejecutivo_distribuido --file exports/resumen_ejecutivo_distribuido.jsonl --drop
```

Resultado esperado:

```txt
X document(s) imported successfully. 0 document(s) failed to import.
```

El parametro `--drop` elimina la coleccion antes de importarla. Esto evita duplicar documentos si se repite la carga.

---

## 10. Copiar JSONL al contenedor MongoDB

Este bloque solo aplica si se usa MongoDB con Docker.

`mongoimport` se ejecuta dentro del contenedor, por eso los archivos deben copiarse primero a `/tmp`.

```powershell
docker cp exports/productos_catalogo.jsonl comidaperucha_mongo:/tmp/productos_catalogo.jsonl
docker cp exports/inventario_distribuido.jsonl comidaperucha_mongo:/tmp/inventario_distribuido.jsonl
docker cp exports/ventas_por_local.jsonl comidaperucha_mongo:/tmp/ventas_por_local.jsonl
docker cp exports/productos_mas_vendidos.jsonl comidaperucha_mongo:/tmp/productos_mas_vendidos.jsonl
docker cp exports/resumen_pagos.jsonl comidaperucha_mongo:/tmp/resumen_pagos.jsonl
docker cp exports/resumen_ejecutivo_distribuido.jsonl comidaperucha_mongo:/tmp/resumen_ejecutivo_distribuido.jsonl
```

Resultado esperado por archivo:

```txt
Successfully copied ...
```

---

## 11. Importar colecciones en MongoDB Docker

Nombre de la base NoSQL:

```txt
comidaperucha_nosql_db
```

```powershell
docker exec comidaperucha_mongo mongoimport --db comidaperucha_nosql_db --collection productos_catalogo --file /tmp/productos_catalogo.jsonl --drop
docker exec comidaperucha_mongo mongoimport --db comidaperucha_nosql_db --collection inventario_distribuido --file /tmp/inventario_distribuido.jsonl --drop
docker exec comidaperucha_mongo mongoimport --db comidaperucha_nosql_db --collection ventas_por_local --file /tmp/ventas_por_local.jsonl --drop
docker exec comidaperucha_mongo mongoimport --db comidaperucha_nosql_db --collection productos_mas_vendidos --file /tmp/productos_mas_vendidos.jsonl --drop
docker exec comidaperucha_mongo mongoimport --db comidaperucha_nosql_db --collection resumen_pagos --file /tmp/resumen_pagos.jsonl --drop
docker exec comidaperucha_mongo mongoimport --db comidaperucha_nosql_db --collection resumen_ejecutivo_distribuido --file /tmp/resumen_ejecutivo_distribuido.jsonl --drop
```

Resultado esperado:

```txt
X document(s) imported successfully. 0 document(s) failed to import.
```

En la ejecucion validada del proyecto se obtuvieron estos conteos de importacion:

| Coleccion | Documentos |
|---|---:|
| `productos_catalogo` | 120 |
| `inventario_distribuido` | 480 |
| `ventas_por_local` | 4 |
| `productos_mas_vendidos` | 8 |
| `resumen_pagos` | 4 |
| `resumen_ejecutivo_distribuido` | 1 |

---

## 12. Limpiar e importar de nuevo una coleccion

Si se necesita repetir una importacion sin duplicar datos:

En MongoDB local:

```powershell
mongoimport --uri "mongodb://localhost:27017/comidaperucha_nosql_db" --collection productos_catalogo --file exports/productos_catalogo.jsonl --drop
```

En MongoDB Docker:

```powershell
docker exec comidaperucha_mongo mongoimport --db comidaperucha_nosql_db --collection productos_catalogo --file /tmp/productos_catalogo.jsonl --drop
```

Usar `--drop` evita duplicados cuando se repite una carga de evidencia.

---

## 13. Validar colecciones y conteos

### 13.1 Validacion en MongoDB local

```powershell
mongosh "mongodb://localhost:27017/comidaperucha_nosql_db" --eval "db.getCollectionNames()"
```

```powershell
mongosh "mongodb://localhost:27017/comidaperucha_nosql_db" --eval "printjson({ productos_catalogo: db.productos_catalogo.countDocuments(), inventario_distribuido: db.inventario_distribuido.countDocuments(), ventas_por_local: db.ventas_por_local.countDocuments(), productos_mas_vendidos: db.productos_mas_vendidos.countDocuments(), resumen_pagos: db.resumen_pagos.countDocuments(), resumen_ejecutivo_distribuido: db.resumen_ejecutivo_distribuido.countDocuments() });"
```

### 13.2 Validacion en MongoDB Docker

```powershell
# Lista colecciones creadas.
docker exec comidaperucha_mongo mongosh --eval "db.getSiblingDB('comidaperucha_nosql_db').getCollectionNames()"
```

```powershell
# Muestra conteos con etiquetas.
docker exec comidaperucha_mongo mongosh --eval "const dbx = db.getSiblingDB('comidaperucha_nosql_db'); printjson({ productos_catalogo: dbx.productos_catalogo.countDocuments(), inventario_distribuido: dbx.inventario_distribuido.countDocuments(), ventas_por_local: dbx.ventas_por_local.countDocuments(), productos_mas_vendidos: dbx.productos_mas_vendidos.countDocuments(), resumen_pagos: dbx.resumen_pagos.countDocuments(), resumen_ejecutivo_distribuido: dbx.resumen_ejecutivo_distribuido.countDocuments() });"
```

Resultado validado:

```txt
{
  productos_catalogo: 120,
  inventario_distribuido: 480,
  ventas_por_local: 4,
  productos_mas_vendidos: 8,
  resumen_pagos: 4,
  resumen_ejecutivo_distribuido: 1
}
```

---

## 14. Consultas de validacion

### 14.1 Producto de catalogo en MongoDB local

```powershell
mongosh "mongodb://localhost:27017/comidaperucha_nosql_db" --eval "db.productos_catalogo.findOne({ producto_id: 1 }, { nombre: 1, descripcion: 1, _id: 0 })"
```

### 14.2 Producto de catalogo en MongoDB Docker

```powershell
docker exec comidaperucha_mongo mongosh --eval "db.getSiblingDB('comidaperucha_nosql_db').productos_catalogo.findOne({ producto_id: 1 }, { nombre: 1, descripcion: 1, _id: 0 })"
```

Resultado validado:

```txt
{
  nombre: 'Sanguche de Chicharron',
  descripcion: 'Pan artesanal con chicharron crocante, camote frito y salsa criolla.'
}
```

### 14.3 Inventario documental en MongoDB local

```powershell
mongosh "mongodb://localhost:27017/comidaperucha_nosql_db" --eval "db.inventario_distribuido.findOne({}, { producto: 1, local: 1, stock: 1, _id: 0 })"
```

### 14.4 Inventario documental en MongoDB Docker

```powershell
docker exec comidaperucha_mongo mongosh --eval "db.getSiblingDB('comidaperucha_nosql_db').inventario_distribuido.findOne({}, { producto: 1, local: 1, stock: 1, _id: 0 })"
```

Resultado validado:

```txt
{
  local: { nombre: 'Nodo Cocina Este', local_id: 4 },
  stock: {
    estado_stock: 'STOCK DISPONIBLE',
    stock_actual: 25,
    stock_minimo: 5,
    fecha_actualizacion: '2026-06-02T14:25:14.869786'
  },
  producto: {
    nombre: 'Alfajor Artesanal',
    categoria: 'POSTRES',
    producto_id: 19
  }
}
```

---

## 15. Crear indices en MongoDB

### 15.1 Crear indices en MongoDB local

```powershell
mongosh "mongodb://localhost:27017/comidaperucha_nosql_db" --eval "db.inventario_distribuido.createIndex({ 'local.local_id': 1 }); db.inventario_distribuido.createIndex({ 'producto.producto_id': 1 }); db.inventario_distribuido.createIndex({ 'stock.estado_stock': 1 }); db.productos_catalogo.createIndex({ 'categoria.nombre': 1 }); db.productos_catalogo.createIndex({ nombre: 1 }); db.ventas_por_local.createIndex({ 'local.local_id': 1 }); db.productos_mas_vendidos.createIndex({ 'metricas_globales.cantidad_total_vendida': -1 }); db.resumen_pagos.createIndex({ metodo_pago: 1, estado_pago: 1 });"
```

Validar indices en MongoDB local:

```powershell
mongosh "mongodb://localhost:27017/comidaperucha_nosql_db" --eval "printjson({ inventario_distribuido: db.inventario_distribuido.getIndexes().map(i => i.name), productos_catalogo: db.productos_catalogo.getIndexes().map(i => i.name), ventas_por_local: db.ventas_por_local.getIndexes().map(i => i.name), productos_mas_vendidos: db.productos_mas_vendidos.getIndexes().map(i => i.name), resumen_pagos: db.resumen_pagos.getIndexes().map(i => i.name) });"
```

### 15.2 Crear indices en MongoDB Docker

```powershell
docker exec comidaperucha_mongo mongosh --eval "const dbx = db.getSiblingDB('comidaperucha_nosql_db'); dbx.inventario_distribuido.createIndex({ 'local.local_id': 1 }); dbx.inventario_distribuido.createIndex({ 'producto.producto_id': 1 }); dbx.inventario_distribuido.createIndex({ 'stock.estado_stock': 1 }); dbx.productos_catalogo.createIndex({ 'categoria.nombre': 1 }); dbx.productos_catalogo.createIndex({ nombre: 1 }); dbx.ventas_por_local.createIndex({ 'local.local_id': 1 }); dbx.productos_mas_vendidos.createIndex({ 'metricas_globales.cantidad_total_vendida': -1 }); dbx.resumen_pagos.createIndex({ metodo_pago: 1, estado_pago: 1 });"
```

Validar indices:

```powershell
docker exec comidaperucha_mongo mongosh --eval "const dbx = db.getSiblingDB('comidaperucha_nosql_db'); printjson({ inventario_distribuido: dbx.inventario_distribuido.getIndexes().map(i => i.name), productos_catalogo: dbx.productos_catalogo.getIndexes().map(i => i.name), ventas_por_local: dbx.ventas_por_local.getIndexes().map(i => i.name), productos_mas_vendidos: dbx.productos_mas_vendidos.getIndexes().map(i => i.name), resumen_pagos: dbx.resumen_pagos.getIndexes().map(i => i.name) });"
```

Resultado validado:

```txt
{
  inventario_distribuido: [
    '_id_',
    'local.local_id_1',
    'producto.producto_id_1',
    'stock.estado_stock_1'
  ],
  productos_catalogo: [
    '_id_',
    'categoria.nombre_1',
    'nombre_1'
  ],
  ventas_por_local: [
    '_id_',
    'local.local_id_1'
  ],
  productos_mas_vendidos: [
    '_id_',
    'metricas_globales.cantidad_total_vendida_-1'
  ],
  resumen_pagos: [
    '_id_',
    'metodo_pago_1_estado_pago_1'
  ]
}
```

---

## 16. Evidencias recomendadas para el informe

Guardar capturas o salidas de:

1. MongoDB local conectado desde `mongosh` o MongoDB Compass.
2. Opcional: Docker con contenedor `comidaperucha_mongo` activo.
3. Vistas `vw_mongo_%` existentes en PostgreSQL.
4. Archivos `.jsonl` generados en `exports/`.
5. Importaciones `mongoimport` con `0 document(s) failed to import`.
6. Lista de colecciones en MongoDB.
7. Conteos de documentos por coleccion.
8. Consulta `findOne` sobre `productos_catalogo`.
9. Consulta `findOne` sobre `inventario_distribuido`.
10. Indices creados por coleccion.

Texto sugerido para Word:

```txt
Figura X. Implementacion de capa documental NoSQL en MongoDB mediante documentos JSONL generados desde PostgreSQL.
Fuente: Elaboracion propia.
```

---

## 17. Conclusion

La capa NoSQL del proyecto fue implementada como un read model documental en MongoDB. Los documentos se generan desde vistas JSON de PostgreSQL, se exportan en formato JSONL y se importan en MongoDB como colecciones consultables.

La solucion conserva PostgreSQL como motor principal para integridad, transacciones, funciones, vistas KPI y consolidacion distribuida mediante `postgres_fdw`. MongoDB complementa el modelo como una capa documental orientada a consultas y reportes, alineada con el requerimiento del curso de trabajar bases de datos estructuradas y no estructuradas.
