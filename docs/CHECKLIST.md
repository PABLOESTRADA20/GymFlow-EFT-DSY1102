# Checklist de evaluación - GymFlow

Mapeo entre los requisitos de la pauta EFT DSY1102 y la implementación entregada.

## 1. Requisitos generales

| Requisito | Estado | Evidencia |
|---|---|---|
| Proyecto compila y ejecuta | ✅ | `mvnw.cmd clean javafx:run`; Run Project (F6) en NetBeans usa `javafx:run` gracias a `nbactions.xml`; pruebas unitarias y smoke test FXML exitosos. |
| Conexión a base de datos | ✅ | `DatabaseConnection`, `db.properties`, `database/gimnasio_db.sql`. |
| Caso de negocio coherente | ✅ | Gestión de gimnasio: socios, membresías, pagos, entrenadores, asistencias y reportes. |
| Interfaz en JavaFX + FXML | ✅ | 11 archivos FXML en `src/main/resources/fxml/`. |
| Idioma de la interfaz | ✅ | Todos los textos visibles en español. |

## 2. Arquitectura MVC

| Requisito | Estado | Evidencia |
|---|---|---|
| Separación Modelo / Vista / Controlador | ✅ | Paquetes `model`, `resources/fxml`, `controller`. |
| Controladores asociados a FXML | ✅ | `fx:controller` en cada vista y `@FXML` en atributos y métodos. |
| Navegación entre vistas | ✅ | `MainController.cargarVista()` y `FXMLLoader` para vistas secundarias. |
| Transferencia de datos a vistas secundarias | ✅ | `SocioFormController.setSocio()`, `MembresiaFormController.setMembresia()`, `PagoFormController.setPago()`, `EntrenadorFormController.setEntrenador()`. |
| Validación en formularios | ✅ | `Validador` + `ValidacionException`, mensajes en `lblError`. |

## 3. Programación orientada a objetos

| Requisito | Estado | Evidencia |
|---|---|---|
| Clases y objetos | ✅ | `Socio`, `Entrenador`, `MembresiaMensual`, `MembresiaAnual`, `Pago`, `Asistencia`, DTOs. |
| Herencia | ✅ | `Persona` → `Socio` / `Entrenador`; `Membresia` → `MembresiaMensual` / `MembresiaAnual`. |
| Clases abstractas | ✅ | `Persona`, `Membresia`. |
| Interfaces | ✅ | `GenericDAO<T>`, `SocioDAO`, `MembresiaDAO`, `PagoDAO`, `EntrenadorDAO`, `AsistenciaDAO`, `RepositoryAware`, `Cargable`. |
| Polimorfismo | ✅ | `Membresia.calcularPrecioFinal()`, `getDuracionDias()`, `getBeneficios()` sobrescritos; `Socio.getFechaVencimiento()`. |
| Sobrecarga de métodos | ✅ | `Validador.validarRango(int, int, int, String)` para la edad y `validarRango(double, double, double, String)` para el precio; usados en `SocioFormController` y `MembresiaFormController`. |
| Encapsulamiento | ✅ | Atributos privados y acceso por getters/setters. |
| Excepciones personalizadas | ✅ | `ValidacionException`, `PersistenciaException`. |
| Colecciones tipadas | ✅ | `List<Socio>`, `Map<Integer, List<Socio>>`, `ObservableList<Socio>`, `Optional<T>`. |
| Streams / lambdas | ✅ | `GimnasioRepository` (agrupación con `Collectors.groupingBy`, filtros, ordenamientos). |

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
| Conexión centralizada | ✅ | `DatabaseConnection` + `db.properties`. |
| Uso de `PreparedStatement` | ✅ | Todos los DAO (`SocioDAOImpl`, `MembresiaDAOImpl`, `PagoDAOImpl`, `EntrenadorDAOImpl`, `AsistenciaDAOImpl`). |
| Consultas parametrizadas | ✅ | `?` en `SELECT`, `INSERT`, `UPDATE`, `DELETE`. |
| `try-with-resources` | ✅ | Conexiones, sentencias y `ResultSet` en todos los DAO. |
| Patrón DAO | ✅ | Interfaces + implementaciones JDBC. |
| Patrón Repository | ✅ | `GimnasioRepository` encapsula los DAO; los controladores solo usan el repositorio. |
| Inyección de dependencias | ✅ | `GimnasioRepository` recibe las interfaces DAO; `RepositoryFactory` es el único punto que instancia las implementaciones JDBC. |
| Segunda implementación DAO | ✅ | `src/test/java/cl/gymflow/gimnasio/dao/memoria/` implementa los cinco DAO sin base de datos. |
| CRUD completo | ✅ | Socios, membresías, pagos y entrenadores; asistencias con listado/registro y DAO completo. |

## 6. Interfaz y funcionalidades

| Requisito | Estado | Evidencia |
|---|---|---|
| `ObservableList` | ✅ | `SociosController`, `MembresiasController`, `PagosController`, `EntrenadoresController`. |
| Filtro dinámico | ✅ | `FilteredList` + listener de `TextField` en las cuatro vistas de listado. |
| Tablas con columnas | ✅ | `TableView` + `TableColumn` en todas las vistas de datos. |
| Formularios secundarios | ✅ | `socio-form.fxml`, `membresia-form.fxml`, `pago-form.fxml`, `entrenador-form.fxml`. |
| Validación de RUT | ✅ | `Validador.validarRut()` con módulo 11. |
| Validación de email/teléfono/fechas/montos | ✅ | `Validador`. |
| Mensajes de confirmación y error | ✅ | `Alertas` (`info`, `advertencia`, `error`, `confirmar`). |
| Reportes | ✅ | `ReportesController` + métodos de agregación del repositorio. |
| Dashboard | ✅ | `DashboardController` con tarjetas y tablas de resumen. |

## 7. Pruebas y calidad

| Requisito | Estado | Evidencia |
|---|---|---|
| Pruebas unitarias | ✅ | `ValidadorTest` (22), `MembresiaTest` (4), `ReportesCsvTest` (6) y `GimnasioRepositoryInyeccionTest` (3, con DAOs en memoria). |
| Prueba de integración | ✅ | `RepositorySmokeTest` con `-Ddb.test=true`. |
| Smoke test de vistas FXML | ✅ | `FxmlSmokeTest` con `-Djavafx.test=true`. |
| Suite completa | ✅ | 37 pruebas: 35 unitarias + 1 integración BD + 1 smoke FXML. |
| Código comentado | ✅ | Javadoc en clases y métodos relevantes. |
| Nombres significativos | ✅ | Paquetes, clases, métodos y variables en español/inglés consistente. |

## 8. Entrega

| Requisito | Estado | Evidencia |
|---|---|---|
| Repositorio Git | ✅ | Historial con commits descriptivos y dos ramas de funcionalidad fusionadas con `--no-ff`. |
| Repositorio público | ✅ | <https://github.com/PABLOESTRADA20/GymFlow-EFT-DSY1102>. |
| Tag de versión | ✅ | `v1.2.0` sobre el commit final; `v1.1.1`, `v1.1.0` y `v1.0.0` en entregas anteriores. |
| ZIP con historial `.git` | ✅ | Archivo `GymFlow-EFT-DSY1102.zip` generado al finalizar. |
| README | ✅ | `README.md` con instalación, configuración y ejecución. |
| Guía de defensa | ✅ | `docs/GUIA-DEFENSA.md`, `docs/PREGUNTAS-DEFENSA.md` y `docs/CHEATSHEET-DEFENSA.md`. |

## 9. Comandos de verificación rápida

```bash
# 1. Compilar y ejecutar pruebas unitarias
mvnw.cmd clean test

# 2. Verificar conexión y reportes contra la BD
mvnw.cmd "-Ddb.test=true" test

# 3. Verificar carga de todos los FXML
mvnw.cmd "-Djavafx.test=true" test

# 4. Ejecutar la aplicación
mvnw.cmd javafx:run
```

## 10. Puntos a demostrar en la defensa

1. Importar `database/gimnasio_db.sql` en phpMyAdmin.
2. Abrir la aplicación y mostrar el dashboard con datos.
3. Crear un socio, validar un RUT incorrecto y luego corregirlo.
4. Buscar socios con el filtro dinámico.
5. Editar una membresía y mostrar el cálculo automático del precio.
6. Registrar un pago y verlo reflejado en la tabla y en reportes.
7. Abrir reportes y cambiar los días de vencimiento.
8. Exportar un reporte a CSV y abrir el archivo en Excel.
9. Mostrar en el código: `Persona`/`Membresia`, un DAO con `PreparedStatement`, `GimnasioRepository`, `RepositoryFactory` y `module-info.java`.
10. Explicar cómo los DAOs en memoria prueban el repositorio sin base de datos y cómo la factory permite cambiar la persistencia.
