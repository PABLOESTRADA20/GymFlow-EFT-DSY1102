# Migración de persistencia: archivo → base de datos

## 1. Propósito

La pauta EFT (IE 3.4) pide comparar la persistencia en archivos con la base de datos relacional y explicar cómo se migra de una a otra. Este documento describe ese paso para GymFlow: qué problemas resuelve la base de datos, cómo se mapean los datos y qué cambiaría en el código.

> **Alcance honesto:** GymFlow fue diseñado directamente sobre MySQL (XAMPP); no existe una versión anterior basada en archivos en el historial Git. Lo que sigue es el análisis técnico y el plan de migración, no la afirmación de una migración ya ejecutada. La sustituibilidad se demuestra con los DAO en memoria de las pruebas.

## 2. Punto de partida: prototipo en archivos

Un primer prototipo podría guardar cada entidad en un CSV y cargar todo en memoria al iniciar:

```text
datos/
├── membresias.csv   id;nombre;precio_base;tipo;descripcion
├── socios.csv       id;rut;nombres;apellidos;email;telefono;id_membresia;fecha_inicio;estado
├── entrenadores.csv id;rut;nombres;apellidos;email;telefono;especialidad
├── pagos.csv        id;rut_socio;monto;fecha;metodo;estado
└── asistencias.csv  id;rut_socio;fecha;hora_entrada
```

En ese escenario, la aplicación mantendría `ArrayList<Socio>`, `ArrayList<Pago>`, etc., y al guardar reescribiría el archivo completo. Los identificadores se calcularían con `max(id) + 1` y las relaciones se resolverían por RUT o por nombre del plan.

## 3. Comparación: archivos vs. base de datos

| Criterio | Archivos CSV / serialización | Base de datos relacional |
|---|---|---|
| Integridad | Depende de validaciones manuales; un CSV editado puede dejar datos inválidos. | `NOT NULL`, `UNIQUE`, `CHECK`, `FOREIGN KEY` y transacciones. |
| Relaciones | Se duplican nombres o RUT; no hay integridad referencial. | Claves foráneas con `ON DELETE CASCADE` / `RESTRICT`. |
| Redundancia | El nombre del plan se repite en cada socio. | El plan vive una vez en `membresias`; el socio guarda `id_membresia`. |
| Búsquedas | Recorrido lineal en memoria o filtros manuales sobre listas. | Índices, `WHERE`, `JOIN`, `GROUP BY` y agregaciones. |
| Concurrencia | Dos procesos pueden sobrescribir el mismo archivo. | Bloqueos, aislamiento y control de concurrencia del motor. |
| Transacciones | No existen: si falla el guardado, el archivo queda a medias. | `COMMIT` / `ROLLBACK` agrupan operaciones. |
| Respaldo | Copiar archivos; fácil de perder o desincronizar. | Herramientas del motor (`mysqldump`, phpMyAdmin). |
| Crecimiento | Cargar todo en memoria deja de ser viable con muchos registros. | Consultas paginadas y almacenamiento en disco. |
| Seguridad | Permisos del sistema de archivos. | Usuarios, privilegios y credenciales separadas del código. |

## 4. Modelo destino

El esquema actual está en `database/gimnasio_db.sql` y se documenta en `docs/MER.md`. Tiene cinco tablas en tercera forma normal:

- `membresias`: catálogo de planes; `tipo` distingue mensual/anual.
- `socios`: datos personales y `id_membresia` como clave foránea.
- `entrenadores`: datos personales y especialidad.
- `pagos`: monto, fecha, método y estado; referencia a `socios`.
- `asistencias`: fecha y hora de entrada; referencia a `socios`.

Las claves primarias son `AUTO_INCREMENT`; los RUT son `UNIQUE`; los enums se validan con `CHECK`; las búsquedas y reportes usan índices.

## 5. Mapeo archivo → tabla

| Archivo / concepto | Tabla / columna | Relación | Observación |
|---|---|---|---|
| `membresias.csv` | `membresias` | PK `id_membresia` | El precio final y la duración se calculan en Java según `tipo`. |
| `socios.csv` | `socios` | FK `id_membresia` → `membresias` | `rut` pasa a `UNIQUE`; la fecha se guarda como `DATE`. |
| `entrenadores.csv` | `entrenadores` | PK `id_entrenador` | `rut` único; especialidad como texto. |
| `pagos.csv` | `pagos` | FK `id_socio` → `socios` | `monto` como `DECIMAL`; método y estado como enums. |
| `asistencias.csv` | `asistencias` | FK `id_socio` → `socios` | Fecha y hora separadas; registro histórico. |
| `id = max + 1` | `AUTO_INCREMENT` | — | El motor asigna el ID y el DAO lo recupera con `getGeneratedKeys()`. |
| Nombre del plan repetido | `id_membresia` | FK | Elimina redundancia y permite renombrar el plan una sola vez. |
| RUT como texto libre | `rut` | `UNIQUE` | Evita duplicados y acelera búsquedas. |

## 6. Plan de migración

1. **Congelar escrituras y respaldar.** Copiar los CSV originales a una carpeta de solo lectura y registrar conteos y montos totales.
2. **Crear el esquema.** Importar `database/gimnasio_db.sql` en phpMyAdmin o por consola.
3. **Limpiar y normalizar.** Validar RUT con módulo 11, correos y fechas ISO; eliminar espacios y detectar duplicados.
4. **Cargar en orden.** Primero `membresias`, luego `socios` y `entrenadores`, finalmente `pagos` y `asistencias` para respetar las claves foráneas.
5. **Validar.** Comparar cantidad de filas y sumas de dinero contra los archivos originales; revisar que no queden FK huérfanas.
6. **Cambiar la composición.** Sustituir los DAO de archivo por los JDBC en `RepositoryFactory`. La capa de consola y las reglas de negocio no cambian porque dependen de las interfaces.
7. **Probar y aceptar.** Ejecutar pruebas unitarias, la suite con DAOs en memoria, la integración con `-Ddb.test=true` y la app de consola contra la base real. Mantener los CSV como respaldo hasta la aceptación.

## 7. Consultas de validación

```sql
-- Cantidad de registros por tabla
SELECT 'socios' AS tabla, COUNT(*) AS total FROM socios
UNION ALL SELECT 'membresias', COUNT(*) FROM membresias
UNION ALL SELECT 'pagos', COUNT(*) FROM pagos
UNION ALL SELECT 'asistencias', COUNT(*) FROM asistencias;

-- Total de pagos válidos: debe coincidir con la suma del CSV
SELECT SUM(monto) AS total_pagado
FROM pagos
WHERE estado = 'PAGADO';

-- Socios sin pagos (posible dato faltante en la carga)
SELECT s.rut, s.nombres, s.apellidos
FROM socios s
LEFT JOIN pagos p ON p.id_socio = s.id_socio
WHERE p.id_pago IS NULL;
```

## 8. Rollback

- No borrar los CSV hasta que la validación y la demo estén aprobadas.
- Mantener la migración en una rama (`feature/...`) y etiquetar la versión estable.
- Si algo falla, volver a la implementación anterior cambiando solo `RepositoryFactory`; el resto del sistema sigue igual.
- Para una carga masiva real, envolver la inserción en una transacción y hacer `ROLLBACK` ante cualquier error.

## 9. Evidencia en el proyecto

- `dao/GenericDAO.java` y las cinco interfaces DAO definen el contrato de persistencia.
- `repository/GimnasioRepository.java` recibe las interfaces por constructor y no conoce JDBC.
- `repository/RepositoryFactory.java` es el único punto que instancia las implementaciones concretas.
- `src/test/java/cl/gymflow/gimnasio/dao/memoria/` contiene los cinco DAO en memoria.
- `GimnasioRepositoryInyeccionTest` ejecuta las reglas del repositorio sin base de datos.
- `database/gimnasio_db.sql` y `docs/MER.md` documentan el modelo destino y su normalización.

## 10. Conclusión

La base de datos relacional aporta integridad, consultas eficientes, transacciones y respaldo centralizado. El costo es mayor configuración inicial (driver, credenciales, esquema), pero el diseño DAO/Repository hace que el cambio de persistencia sea una decisión de composición, no una reescritura de la capa de consola ni de las reglas de negocio.
