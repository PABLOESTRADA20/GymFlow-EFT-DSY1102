# Checklist de evaluación - GymFlow

Mapeo entre los requisitos de la pauta EFT DSY1102 y la implementación entregada.

> **Nota de alcance (v2.0.0):** a solicitud del equipo, la interfaz JavaFX/FXML/MVC, el CSS y el driver MariaDB fueron reemplazados por una **aplicación de consola** con **MySQL Connector/J**. Los requisitos de la pauta asociados a interfaz gráfica JavaFX/FXML/MVC **no se cumplen en esta versión**; se documentan como reemplazados para ser transparentes.

## 1. Requisitos generales

| Requisito | Estado | Evidencia |
|---|---|---|
| Proyecto compila y ejecuta | ✅ | `mvnw.cmd clean compile exec:java`; Run Project (F6) en NetBeans ejecuta `process-classes` + `exec:exec` con `nbactions.xml` (probado en NetBeans 32); también `java -jar target/gimnasio-ft-2.0.0.jar`. |
| Conexión a base de datos | ✅ | `DatabaseConnection`, `db.properties`, `database/gimnasio_db.sql`. |
| Caso de negocio coherente | ✅ | Gestión de gimnasio: socios, membresías, pagos, entrenadores, asistencias y reportes. |
| Interfaz en JavaFX + FXML | ⚠️ Reemplazado | Se eliminaron JavaFX, FXML, CSS y controladores; la interfaz es de consola (`consola/ConsolaGymFlow.java`). |
| Idioma de la interfaz | ✅ | Todos los textos visibles de la consola en español. |

## 2. Arquitectura

| Requisito | Estado | Evidencia |
|---|---|---|
| Separación de capas | ✅ | `consola` (presentación) → `repository` (fachada de negocio) → `dao` (contratos) → `dao/impl` (JDBC) → MySQL. |
| Arquitectura MVC | ⚠️ Reemplazado | No hay controladores MVC ni vistas FXML; la interacción está en `ConsolaGymFlow` y `LectorConsola`. |
| Navegación entre menús | ✅ | `ConsolaGymFlow` implementa menú principal y submenús de socios, membresías, pagos, asistencias, entrenadores y reportes. |
| Transferencia de datos entre capas | ✅ | La consola construye entidades del modelo y las envía al repositorio; recibe entidades/DTO y las muestra en tablas de texto. |
| Validación de entrada | ✅ | `Validador` + `ValidacionException`; `LectorConsola` reintenta la lectura ante errores. |

## 3. Programación orientada a objetos

| Requisito | Estado | Evidencia |
|---|---|---|
| Clases y objetos | ✅ | `Socio`, `Entrenador`, `MembresiaMensual`, `MembresiaAnual`, `Pago`, `Asistencia`, DTOs. |
| Herencia | ✅ | `Persona` → `Socio` / `Entrenador`; `Membresia` → `MembresiaMensual` / `MembresiaAnual`. |
| Clases abstractas | ✅ | `Persona`, `Membresia`. |
| Interfaces | ✅ | `GenericDAO<T>`, `SocioDAO`, `MembresiaDAO`, `PagoDAO`, `EntrenadorDAO`, `AsistenciaDAO`. |
| Polimorfismo | ✅ | `Membresia.calcularPrecioFinal()`, `getDuracionDias()`, `getBeneficios()`, `getPrecioMensualEquivalente()` sobrescritos; `Persona.getRol()`. |
| Sobrecarga de métodos | ✅ | `Validador.validarRango(int, int, int, String)` para la edad y `validarRango(double, double, double, String)` para el precio; usados en `ConsolaGymFlow`. |
| Encapsulamiento | ✅ | Atributos privados y acceso por getters/setters. |
| Excepciones personalizadas | ✅ | `ValidacionException`, `PersistenciaException`. |
| Colecciones tipadas | ✅ | `List<Socio>`, `Map<Integer, List<Socio>>`, `Map<YearMonth, List<Pago>>`, `List<List<String>>`, `Optional<T>`. |
| Streams / lambdas | ✅ | `GimnasioRepository` (agrupación con `Collectors.groupingBy`, filtros, ordenamientos) y filtros de la consola. |

## 4. Base de datos

| Requisito | Estado | Evidencia |
|---|---|---|
| Modelo relacional normalizado | ✅ | `docs/MER.md`, 3FN explicada. |
| Script SQL de creación | ✅ | `database/gimnasio_db.sql`. |
| Claves primarias | ✅ | Todas las tablas. |
| Claves foráneas | ✅ | `socios.id_membresia`, `pagos.id_socio`, `asistencias.id_socio`. |
| Restricciones de integridad | ✅ | `UNIQUE` en RUT, `CHECK` en enums y montos, `NOT NULL`. |
| MER | ✅ | `docs/MER.md` con diagrama Mermaid y diccionario de datos. |
| Datos de prueba | ✅ | 10 socios, 5 membresías, 4 entrenadores, 15 pagos, 12 asistencias. |
| Migración archivo → base de datos | ✅ | `docs/MIGRACION-ARCHIVO-BD.md`: comparación, riesgos, mapeo y plan de migración; la sustitución se demuestra con DAOs en memoria. |

## 5. Acceso a datos

| Requisito | Estado | Evidencia |
|---|---|---|
| Conexión centralizada | ✅ | `DatabaseConnection` + `db.properties`; `App` verifica la conexión al iniciar. |
| Driver MySQL | ✅ | `com.mysql:mysql-connector-j:8.4.0`, driver `com.mysql.cj.jdbc.Driver`, URL `jdbc:mysql://localhost:3306/gimnasio_db`. |
| Uso de `PreparedStatement` | ✅ | Todos los DAO (`SocioDAOImpl`, `MembresiaDAOImpl`, `PagoDAOImpl`, `EntrenadorDAOImpl`, `AsistenciaDAOImpl`). |
| Consultas parametrizadas | ✅ | `?` en `SELECT`, `INSERT`, `UPDATE`, `DELETE`. |
| `try-with-resources` | ✅ | Conexiones, sentencias y `ResultSet` en todos los DAO. |
| Patrón DAO | ✅ | Interfaces + implementaciones JDBC. |
| Patrón Repository | ✅ | `GimnasioRepository` encapsula los DAO; la consola solo usa el repositorio. |
| Inyección de dependencias | ✅ | `GimnasioRepository` recibe las interfaces DAO; `RepositoryFactory` es el único punto que instancia las implementaciones JDBC. |
| Segunda implementación DAO | ✅ | `src/test/java/cl/gymflow/gimnasio/dao/memoria/` implementa los cinco DAO sin base de datos. |
| CRUD completo | ✅ | Socios, membresías, pagos y entrenadores; asistencias con listado, registro y DAO completo. |
| Persistencia real verificada | ✅ | `PersistenciaDatosIntegracionTest` y `evidencias/consola/`: socio, pago y asistencia siguen en MySQL tras recargar con un repositorio/proceso nuevo. |

## 6. Interfaz de consola y funcionalidades

| Requisito | Estado | Evidencia |
|---|---|---|
| Menús y navegación | ✅ | Menú principal y seis submenús con opción `0` para volver/salir. |
| Tablas formateadas en consola | ✅ | `ConsolaGymFlow.imprimirTabla()` con anchos calculados según el contenido. |
| Filtro de pagos | ✅ | Opción “Filtrar pagos” en `menuPagos()` sobre socio, RUT, método y estado. |
| Ficha del socio | ✅ | Opción “Ver ficha del socio”: datos, pagos y asistencias del socio. |
| Registro de pago/asistencia desde socios | ✅ | Opciones 7 y 8 del menú de socios; también en los menús de asistencias y pagos. |
| Validación de RUT | ✅ | `Validador.validarRut()` con módulo 11. |
| Validación de email/teléfono/fechas/montos | ✅ | `Validador` y `FechaUtil.parseFecha` (acepta `dd-MM-yyyy`, `dd/MM/yyyy`, `yyyy-MM-dd`). |
| Mensajes de confirmación y error | ✅ | `LectorConsola.confirmar()`, mensajes `[Validación]` y `[Base de datos]`. |
| Reportes | ✅ | `GimnasioRepository` + `ConsolaGymFlow.menuReportes()`: membresía, ingresos por mes, vencimientos y asistencias. |
| Exportación CSV | ✅ | `CsvUtil.escribir()` con `;`, escape de comillas/separadores/saltos de línea y BOM UTF-8. |
| Resumen inicial | ✅ | `ConsolaGymFlow.mostrarResumen()`: socios, activos, pagos, asistencias e ingresos del mes. |

## 7. Pruebas y calidad

| Requisito | Estado | Evidencia |
|---|---|---|
| Pruebas unitarias | ✅ | `ValidadorTest` (22), `MembresiaTest` (4), `CsvUtilTest` (7) y `GimnasioRepositoryInyeccionTest` (3, con DAOs en memoria). Total 36. |
| Prueba de integración (lectura) | ✅ | `RepositorySmokeTest` con `-Ddb.test=true`. |
| Prueba de integración (persistencia) | ✅ | `PersistenciaDatosIntegracionTest` con `-Ddb.test=true`: inserta socio, pago y asistencia, recarga desde un repositorio nuevo y limpia al finalizar. |
| Suite completa | ✅ | 38 pruebas: 36 unitarias + 2 de integración opcionales. |
| Código comentado | ✅ | Javadoc en clases y métodos relevantes. |
| Nombres significativos | ✅ | Paquetes, clases, métodos y variables en español/inglés consistente. |

## 8. Entrega

| Requisito | Estado | Evidencia |
|---|---|---|
| Repositorio Git | ✅ | Historial con commits descriptivos y tres ramas de funcionalidad fusionadas con `--no-ff`. |
| Repositorio público | ✅ | <https://github.com/PABLOESTRADA20/GymFlow-EFT-DSY1102>. |
| Tags de versión | ✅ | `v1.0.0`, `v1.1.0`, `v1.1.1`, `v1.2.0` y `v2.0.0` (consola + MySQL). |
| ZIP con historial `.git` | ✅ | Archivo `GymFlow-EFT-DSY1102.zip` generado al finalizar. |
| README | ✅ | `README.md` con instalación, configuración, ejecución y verificación de persistencia. |
| Guía de defensa | ✅ | `docs/GUIA-DEFENSA.md`, `docs/PREGUNTAS-DEFENSA.md` y `docs/CHEATSHEET-DEFENSA.md`. |
| Evidencias | ✅ | `evidencias/consola/` con salidas reales de alta, reinicio, consulta SQL y limpieza. |

## 9. Comandos de verificación rápida

```powershell
# 1. Compilar y ejecutar pruebas unitarias
.\mvnw.cmd clean test

# 2. Verificar conexión, reportes y persistencia contra MySQL
.\mvnw.cmd "-Ddb.test=true" test

# 3. Ejecutar la aplicación (Maven)
.\mvnw.cmd clean compile exec:java

# 4. Generar y ejecutar el JAR
.\mvnw.cmd clean package
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -jar target\gimnasio-ft-2.0.0.jar
```

## 10. Puntos a demostrar en la defensa

1. Importar `database/gimnasio_db.sql` en phpMyAdmin.
2. Ejecutar la aplicación y mostrar el resumen inicial calculado desde MySQL.
3. Crear un socio, mostrar un RUT inválido y luego corregirlo.
4. Ver la ficha del socio, registrar una asistencia y agregar un pago.
5. Salir (`0`), volver a ejecutar la aplicación y mostrar que el socio, el pago y la asistencia siguen ahí; opcionalmente consultar las tablas en phpMyAdmin.
6. Listar membresías y mostrar el cálculo polimórfico del precio anual; agregar una membresía de prueba y eliminarla.
7. Listar/filtrar pagos y registrar uno nuevo.
8. Generar los reportes y exportar uno a CSV; abrir el archivo en Excel.
9. Mostrar en el código: `Persona`/`Membresia`, un DAO con `PreparedStatement`, `GimnasioRepository`, `RepositoryFactory` y `DatabaseConnection`.
10. Ejecutar `mvnw.cmd "-Ddb.test=true" test` y explicar los DAOs en memoria y la prueba de persistencia real.
