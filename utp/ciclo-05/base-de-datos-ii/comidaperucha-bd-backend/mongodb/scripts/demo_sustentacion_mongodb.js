// =====================================================
// DEMO DE SUSTENTACION MONGODB
// Proyecto: ComidaPerucha - Base de Datos II
// Motor: MongoDB instalado localmente
// Ejecutar desde la raiz del proyecto:
// mongosh "mongodb://localhost:27017" mongodb/scripts/demo_sustentacion_mongodb.js
// =====================================================

const dbx = db.getSiblingDB("comidaperucha_nosql_db");

function titulo(numero, texto) {
  print("");
  print("=====================================================");
  print(`${numero}. ${texto}`);
  print("=====================================================");
}

titulo(1, "BASE DOCUMENTAL NOSQL");
printjson({
  base_actual: dbx.getName(),
  colecciones: dbx.getCollectionNames().sort()
});

titulo(2, "CONTEO DE DOCUMENTOS POR COLECCION");
printjson({
  productos_catalogo: dbx.productos_catalogo.countDocuments(),
  inventario_distribuido: dbx.inventario_distribuido.countDocuments(),
  ventas_por_local: dbx.ventas_por_local.countDocuments(),
  productos_mas_vendidos: dbx.productos_mas_vendidos.countDocuments(),
  resumen_pagos: dbx.resumen_pagos.countDocuments(),
  resumen_ejecutivo_distribuido: dbx.resumen_ejecutivo_distribuido.countDocuments()
});

titulo(3, "PRODUCTO COMO DOCUMENTO JSON");
printjson(
  dbx.productos_catalogo.findOne(
    {},
    { _id: 0, producto_id: 1, nombre: 1, precio: 1, categoria: 1 }
  )
);

titulo(4, "CONSULTA POR CAMPO ANIDADO");
printjson(
  dbx.productos_catalogo.find(
    { "categoria.nombre": "SANGUCHES" },
    { _id: 0, producto_id: 1, nombre: 1, precio: 1, "categoria.nombre": 1 }
  ).limit(5).toArray()
);

titulo(5, "INVENTARIO DISTRIBUIDO COMO DOCUMENTO");
printjson(
  dbx.inventario_distribuido.findOne(
    {},
    { _id: 0, local: 1, producto: 1, stock: 1 }
  )
);

titulo(6, "CONSULTA DE INVENTARIO POR LOCAL");
printjson(
  dbx.inventario_distribuido.find(
    { "local.nombre": "Aula Demo Central" },
    {
      _id: 0,
      "local.nombre": 1,
      "producto.nombre": 1,
      "stock.stock_actual": 1,
      "stock.estado_stock": 1
    }
  ).limit(5).toArray()
);

titulo(7, "PRODUCTOS MAS VENDIDOS");
printjson(
  dbx.productos_mas_vendidos.find(
    {},
    { _id: 0, producto: 1, metricas_globales: 1 }
  ).sort({ "metricas_globales.cantidad_total_vendida": -1 }).limit(5).toArray()
);

titulo(8, "RESUMEN DE PAGOS");
printjson(
  dbx.resumen_pagos.find(
    {},
    { _id: 0, metodo_pago: 1, estado_pago: 1, cantidad_pagos: 1, total_pagado: 1 }
  ).sort({ total_pagado: -1 }).toArray()
);

titulo(9, "RESUMEN EJECUTIVO DISTRIBUIDO");
printjson(
  dbx.resumen_ejecutivo_distribuido.findOne({}, { _id: 0 })
);

titulo(10, "AGREGACION EN MONGODB");
printjson(
  dbx.inventario_distribuido.aggregate([
    {
      $group: {
        _id: "$local.nombre",
        productos: { $sum: 1 },
        stock_total: { $sum: "$stock.stock_actual" }
      }
    },
    { $sort: { _id: 1 } }
  ]).toArray()
);

titulo(11, "INDICES DE COLECCIONES PRINCIPALES");
printjson({
  productos_catalogo: dbx.productos_catalogo.getIndexes().map(index => index.name),
  inventario_distribuido: dbx.inventario_distribuido.getIndexes().map(index => index.name),
  ventas_por_local: dbx.ventas_por_local.getIndexes().map(index => index.name),
  productos_mas_vendidos: dbx.productos_mas_vendidos.getIndexes().map(index => index.name),
  resumen_pagos: dbx.resumen_pagos.getIndexes().map(index => index.name)
});
