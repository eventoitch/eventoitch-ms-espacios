# Validación realizada

- Compilación y empaquetado con Java 21 y Spring Boot 4.1.1: correctos.
- 13 pruebas automatizadas de integración y HTTP: 0 errores, 0 fallos.
- Verificados catálogos con nombres nuevos, consultas por nombre/tipo/combinación, estatus 0/1, filtros vacíos, duplicados, baja lógica y reactivación.
- Verificados reemplazo de fotografía y eliminación de la anterior, archivo ausente, formato no permitido y tamaño excedido con respuesta HTTP 413.
- Migración probada en MySQL 8.0.46 sobre registros de ejemplo con los IDs 7 y 19, fotografías y estatus activo/inactivo.
- El script se ejecutó dos veces, conservó esos datos y convirtió todas las columnas enum de esa tabla a relaciones con catálogos.
- La aplicación inició sobre la base migrada y se probaron por HTTP las consultas de datos existentes y la creación de tipos, estados y espacios nuevos.

Las comprobaciones de migración se hicieron sobre una base de prueba, no sobre la base de datos de tu computadora. Para tus datos sigue README_PRIMERO.md.
