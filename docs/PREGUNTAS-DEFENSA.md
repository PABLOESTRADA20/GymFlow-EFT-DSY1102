# Banco de preguntas para la defensa — GymFlow

> 60 preguntas típicas de una defensa de DSY1102, con respuestas cortas.
> Practica en voz alta: 20 segundos por respuesta, 40 segundos si el docente pide profundizar.
> Guía principal: [GUIA-DEFENSA.md](GUIA-DEFENSA.md).

---

## A. Programación orientada a objetos

### 1. ¿Qué es la POO y cómo se aplica en GymFlow?

Es un paradigma que organiza el software en objetos con estado (atributos) y comportamiento (métodos). En GymFlow se aplica en el modelo del dominio (`Socio`, `Entrenador`, `Membresia`, `Pago`, `Asistencia`), en las interfaces DAO y en los controladores. Cada clase encapsula sus datos y expone solo lo necesario.

### 2. ¿Dónde hay herencia?

En dos jerarquías:

- `Persona` (abstracta) → `Socio` y `Entrenador`.
- `Membresia` (abstracta) → `MembresiaMensual` y `MembresiaAnual`.

Las subclases heredan atributos y métodos comunes y agregan o sobrescriben comportamiento.

### 3. ¿Por qué `Persona` es abstracta?

Porque en el dominio no existe una “persona” genérica: solo socios y entrenadores. La clase base concentra los datos comunes (RUT, nombres, email, teléfono) y obliga a definir `getRol()`. Así se evita crear objetos incompletos.

### 4. ¿Diferencia entre clase abstracta e interfaz?

Una clase abstracta puede tener estado, constructores y métodos con implementación; se hereda una sola vez. Una interfaz define un contrato y se puede implementar varias. En GymFlow uso abstractas para `Persona` y `Membresia` (tienen estado común) e interfaces para `GenericDAO`, `RepositoryAware` y `Cargable` (solo contrato).

### 5. ¿Dónde hay polimorfismo?

En `Membresia.calcularPrecioFinal()`, `getDuracionDias()`, `getPrecioMensualEquivalente()` y `getBeneficios()`: la referencia es `Membresia`, pero en ejecución el objeto es `MembresiaMensual` o `MembresiaAnual`. También en `Persona.getRol()` y en el mapeo del DAO, que usa `MembresiaFactory` para devolver la subclase correcta.

### 6. ¿Sobrescritura vs sobrecarga?

- **Sobrescritura (`@Override`):** misma firma en la subclase, comportamiento distinto. Ejemplo: `calcularPrecioFinal()` en `MembresiaAnual`.
- **Sobrecarga:** mismo nombre con parámetros distintos en la misma clase. Ejemplo funcional: `Validador.validarRango(int, int, int, String)` para la edad y `validarRango(double, double, double, String)` para el precio. Los constructores de `Socio` también están sobrecargados, pero el ejemplo que se ejecuta en la demo es `validarRango`.

### 7. ¿Dónde hay encapsulamiento?

En todas las entidades: atributos `private`, constructores y getters/setters. Los controladores no modifican campos directamente. También hay encapsulamiento de persistencia: el controlador no conoce la `Connection` ni el SQL.

### 8. ¿Qué es composición y dónde aparece?

Es una relación “tiene un”. `Socio` tiene una `Membresia` (`private Membresia membresia`), y `Pago` y `Asistencia` tienen un `Socio`. No es herencia: un socio no *es* una membresía; la contiene y delega en ella la duración y el precio.

### 9. ¿Por qué no guardas la duración ni el vencimiento en la base?

Porque son datos derivados del tipo de plan y de la fecha de inicio. Guardarlos duplicaría información y podría generar inconsistencias (violación de 3FN). Se calculan en Java: `fechaInicio.plusDays(membresia.getDuracionDias())`.

### 10. ¿Cómo agregarías un nuevo tipo de membresía?

1. Agregar el valor al enum `TipoMembresia`.
2. Crear la subclase de `Membresia`.
3. Agregar el caso en `MembresiaFactory`.
4. Actualizar el `CHECK` de la tabla `membresias`.
5. Agregar pruebas de duración y precio.

### 11. ¿Para qué sirve `MembresiaFactory`?

Centraliza la creación de la subclase correcta según el `tipo` que viene de la base o del formulario. El DAO y los controladores trabajan con `Membresia` sin acoplarse a `MembresiaMensual` o `MembresiaAnual`.

### 12. ¿Qué excepciones propias tienes y por qué?

- `ValidacionException extends Exception` (checked): error esperado de datos del usuario; obliga a manejarlo en el formulario.
- `PersistenciaException extends RuntimeException` (unchecked): falla técnica de la base; se envuelve la `SQLException` y se captura en el borde (controlador) para mostrar una alerta.

### 13. ¿Qué colecciones tipadas usas?

`List<Socio>`, `Map<Integer, List<Socio>>`, `Map<YearMonth, List<Pago>>`, `Optional<T>`, `ObservableList<Socio>`, `FilteredList<Socio>` y `SortedList<Socio>`. Todas declaran su tipo; no uso colecciones crudas.

### 14. ¿Dónde usas streams y para qué?

En `GimnasioRepository`: `filter` para socios activos y por vencer, `Collectors.groupingBy` para agrupar por membresía y por mes, `mapToDouble` + `sum` para totales, `sorted` + `Comparator` para ordenar y `toList` para materializar. También en el dashboard para calcular tarjetas.

### 15. ¿Cómo implementaste `equals` y `hashCode`?

En `Persona` y `Membresia` comparo por `id` cuando la entidad ya está persistida (`id != 0`). Si es transitoria, uso el RUT o el nombre. Así dos objetos con el mismo ID se consideran iguales y funcionan correctamente en colecciones.

---

## B. MVC, JavaFX y FXML

### 16. ¿Qué es MVC y cómo se refleja?

Modelo = entidades y reglas de dominio (`model`, `repository`, `dao`); Vista = FXML y CSS (`resources/fxml`, `css`); Controlador = clases que manejan eventos y actualizan la vista (`controller`). El flujo es vista → controlador → repositorio → DAO → base de datos.

### 17. ¿Cómo se cargan los FXML y qué pasa si falla uno?

Con `FXMLLoader(getClass().getResource("/fxml/..."))`. El `fx:controller` del FXML crea el controlador y `@FXML` inyecta los nodos. Si falla, se captura `IOException` y se muestra una alerta; la aplicación no se cierra.

### 18. ¿Cómo navega `MainController`?

`cargarVista()` recibe la ruta del FXML, el título y el botón activo. Carga la vista, inyecta el repositorio si el controlador implementa `RepositoryAware`, llama a `cargarDatos()` si implementa `Cargable`, reemplaza el contenido del `StackPane` y actualiza el estilo del botón.

### 19. ¿Cómo se comunican las vistas y cómo se refresca la tabla?

El controlador principal obtiene el controlador del formulario con `loader.getController()`, le pasa el repositorio y la entidad (`setSocio`, `setMembresia`, `setPago`, `setEntrenador`) y registra un callback `onSaved`. Al guardar, el formulario ejecuta el callback, el controlador padre vuelve a llamar a `cargarDatos()` y la tabla se actualiza.

### 20. ¿Cómo funciona el filtro dinámico?

Cada vista mantiene un `ObservableList` con todos los datos y un `FilteredList` con un predicado. Un listener en `txtBuscar.textProperty()` actualiza el predicado en cada tecla; el filtro compara RUT, nombre, email, teléfono, membresía y estado, sin volver a consultar la base.

### 21. ¿Diferencia entre `ObservableList`, `FilteredList` y `SortedList`?

- `ObservableList`: fuente de datos que notifica cambios a la UI.
- `FilteredList`: vista filtrada por un predicado; no copia los datos.
- `SortedList`: vista ordenada; se enlaza al comparador de la tabla.

La tabla usa la `SortedList`, que envuelve a la `FilteredList`, que envuelve a la `ObservableList`.

### 22. ¿Cómo validas los formularios y por qué el error es inline?

Con `Validador`: RUT con módulo 11, nombres, email, teléfono, fechas y montos. Los métodos lanzan `ValidacionException`; el formulario la captura y muestra el mensaje en `lblError`, visible dentro del formulario. Es mejor que un modal porque el usuario corrige sin perder lo escrito. La base también valida con `CHECK` y `UNIQUE`.

### 23. ¿Para qué sirve `module-info.java` y por qué los `opens`?

Declara el módulo `cl.gymflow.gimnasio`, requiere JavaFX, `java.sql`, `java.logging` y el driver de MariaDB, y exporta el paquete principal. Los `opens` permiten que JavaFX/FXML accedan por reflexión a controladores, modelo y DTO; sin ellos, la inyección de `@FXML` falla.

### 24. ¿Cómo manejas eventos y formularios modales?

En FXML con `onAction="#metodo"`; en código con listeners (`textProperty`, `valueProperty`) y `setOnMouseClicked` para doble clic. Los formularios se abren en un `Stage` nuevo con `initModality(APPLICATION_MODAL)`, `initOwner` y `showAndWait()`; se cierran con `((Stage) nodo.getScene().getWindow()).close()`.

### 25. ¿Cómo aplicas CSS y los badges de estado?

`styles.css` se aplica a la escena principal y a las escenas modales. Uso clases como `primary-button`, `data-table` y `badge-activo`. Los badges se crean en un `cellFactory` de la columna Estado: según el texto, agrego la clase CSS correspondiente.

---

## C. DAO, Repository y base de datos

### 26. ¿Diferencia entre DAO y Repository?

El DAO sabe *cómo* persistir una entidad: SQL, `PreparedStatement`, mapeo de `ResultSet`. El Repository ofrece operaciones de negocio y agrupa varios DAO; los controladores solo conocen el Repository. En GymFlow, `SocioDAOImpl` es DAO y `GimnasioRepository` es la fachada.

### 27. ¿Por qué los DAO son interfaces?

Para definir un contrato estable y desacoplar. `GimnasioRepository` depende de `SocioDAO`, no de `SocioDAOImpl`; eso permite inyectar mocks en pruebas o cambiar la implementación sin tocar el repositorio. Es el principio de inversión de dependencias.

### 28. ¿Cómo evitas la inyección SQL?

Todas las consultas usan `PreparedStatement` con parámetros `?`. Nunca concateno datos del usuario. Por ejemplo: `SELECT ... WHERE rut = ?` y luego `sentencia.setString(1, rut)`. El driver escapa el valor.

### 29. ¿Diferencia entre `Statement` y `PreparedStatement`?

`Statement` ejecuta SQL concatenado y es vulnerable a inyección. `PreparedStatement` se precompila, usa parámetros y evita inyección; además es más eficiente si se reutiliza. En el proyecto todos los DAO usan `PreparedStatement`.

### 30. ¿Cómo cierras los recursos?

Con `try-with-resources`: declaro `Connection`, `PreparedStatement` y `ResultSet` en el `try`, y Java los cierra automáticamente en orden inverso, incluso si hay excepción. `DatabaseConnection.close()` existe como alternativa, pero los DAO usan el `try-with-resources`.

### 31. ¿Cómo obtienes el ID generado al insertar?

Con `conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)`, luego `getGeneratedKeys()` y `setId(...)` en la entidad. Así el objeto queda sincronizado con la base y puede usarse de inmediato en la tabla.

### 32. ¿Cómo traduces los errores SQL?

Cada DAO captura `SQLException` y lanza `PersistenciaException` con un mensaje entendible. Si el `SQLState` empieza con `23` (violación de integridad), devuelvo un mensaje específico, por ejemplo que la membresía tiene socios asociados. La causa original se conserva para depuración.

### 33. Explica la tercera forma normal en este modelo.

- **1FN:** todos los atributos son atómicos; no hay listas ni campos multivaluados.
- **2FN:** cada tabla tiene PK simple y todos los atributos dependen de ella.
- **3FN:** no hay dependencias transitivas. Los datos del plan están solo en `membresias`; el socio guarda `id_membresia`, no el nombre ni el precio. La duración y el vencimiento se calculan, no se almacenan. Pagos y asistencias solo referencian al socio.

### 34. ¿Por qué no guardas la edad ni el vencimiento?

Porque se derivan de la fecha de nacimiento, la fecha de inicio y la duración del plan. Guardarlos obligaría a actualizarlos cada día y crearía riesgo de inconsistencia. Se calculan con `LocalDate` en el modelo.

### 35. ¿Por qué usas `ON DELETE CASCADE` y `ON DELETE RESTRICT`?

- `pagos` y `asistencias` son historia dependiente del socio: si se elimina el socio, se eliminan en cascada.
- `socios.id_membresia` usa `RESTRICT`: no se puede borrar un plan que tiene socios asociados; primero hay que reasignarlos.

Es una decisión de integridad. En producción evaluaría borrado lógico para no perder historia.

### 36. ¿Qué índices usas y por qué?

`idx_socios_apellidos` para ordenar y buscar por nombre; `idx_pagos_fecha` para reportes por mes; `idx_pagos_estado` para filtrar pagos; `idx_asistencias_fecha` para el historial. Las PK ya tienen índice automático. Los índices aceleran lectura a cambio de espacio y costo de escritura.

### 37. ¿Usas transacciones?

No para operaciones multi-paso: cada operación DAO trabaja en autocommit. Es una limitación consciente. Si tuviera que registrar un pago y actualizar la membresía en una sola unidad, usaría `setAutoCommit(false)`, `commit()` y `rollback()` en un bloque `try-catch`.

### 38. ¿Usas pool de conexiones?

No. `DriverManager` abre una conexión por operación y el `try-with-resources` la cierra. Para una aplicación de escritorio con un usuario es suficiente. En un sistema con concurrencia usaría HikariCP o un pool del servidor de aplicaciones.

### 39. ¿Por qué la base usa `DECIMAL` y Java usa `double`?

La base usa `DECIMAL(10,2)` porque es exacto para dinero. En Java usé `double` por simplicidad y porque los montos de la demo son enteros en CLP. En producción usaría `BigDecimal` para evitar errores de redondeo; es una mejora identificada.

### 40. ¿Qué pasa si la base de datos está caída?

El DAO lanza `PersistenciaException`; el controlador la captura y muestra una alerta. La aplicación no se cierra: el dashboard y las tablas quedan vacíos o con el último estado, y el usuario puede reintentar cuando el servicio vuelva.

### 41. ¿Dónde están las credenciales?

En `src/main/resources/db.properties`: URL, usuario y contraseña. No están codificadas en el código Java. Para XAMPP uso `root` sin contraseña; en producción usaría un usuario dedicado, variables de entorno y una contraseña segura.

### 42. ¿Por qué usas el conector de MariaDB y no el de MySQL?

XAMPP levanta MariaDB, y el driver `mariadb-java-client` es el recomendado para ese motor. La URL es `jdbc:mariadb://localhost:3306/gimnasio_db` y el driver `org.mariadb.jdbc.Driver`. El conector de MariaDB también puede conectarse a MySQL en la mayoría de los casos.

### 43. ¿Cómo pruebas la base de datos?

Con `RepositorySmokeTest`, habilitado con `-Ddb.test=true`. Lista socios, membresías, pagos y asistencias, y genera los reportes contra la base real. Verifica lectura y agregaciones; no inserta ni borra datos. Las pruebas unitarias no dependen de la base; el repositorio también se prueba con DAOs en memoria.

### 44. ¿Cuántos commits, ramas y tags tiene el repositorio?

**24 commits** en `main`, dos ramas (`feature/exportar-reportes` con tres commits y `feature/inyeccion-dao`) fusionadas con `merge --no-ff`, y los tags `v1.0.0`, `v1.1.0`, `v1.1.1` y `v1.2.0`. El historial muestra la evolución por capas: configuración, modelo, utilidades, persistencia, DAO, repositorio, controladores, UI, pruebas y documentación. El repositorio es público en GitHub.

### 45. ¿Qué contiene el ZIP de entrega?

La carpeta `GimnasioFT` con el proyecto Maven, el script SQL, la documentación, el Maven Wrapper y la carpeta `.git` completa (ramas, commits y tag). No incluye `target/` ni archivos temporales. Verifiqué que el ZIP se extrae y compila desde cero.

### 46. ¿Qué pruebas tienes y qué cubren?

- `ValidadorTest`: 20 casos de RUT, email, teléfono, nombres y montos.
- `MembresiaTest`: 4 casos de duración, precio final y equivalente mensual.
- `ReportesCsvTest`: 6 casos de escape de campos CSV.
- `GimnasioRepositoryInyeccionTest`: 3 casos del repositorio con DAOs en memoria, sin base de datos.
- `RepositorySmokeTest`: integración con la base real (lectura y reportes).
- `FxmlSmokeTest`: carga las 11 vistas y sus controladores.

Total: 37 pruebas (35 unitarias y 2 de integración opcionales). Las dos últimas están condicionadas por propiedades para no exigir base o entorno gráfico en cualquier máquina.

### 47. ¿Por qué Maven y el wrapper? ¿Cómo se ejecuta?

Maven gestiona dependencias (JavaFX, MariaDB, JUnit), compila y ejecuta con el plugin de JavaFX. El wrapper 3.9.9 permite compilar sin instalar Maven. Se ejecuta con `mvnw.cmd clean javafx:run`; las pruebas con `mvnw.cmd test`; la integración con `mvnw.cmd "-Ddb.test=true" test`.

### 48. ¿Qué mejorarías del proyecto?

Login y roles, pool de conexiones, transacciones para operaciones multi-paso, `BigDecimal` para dinero, paginación y filtros en SQL, borrado lógico, CRUD completo de asistencias en la UI, exportación a PDF y más pruebas de controladores.

### 49. ¿Qué fue lo más difícil?

Integrar JavaFX modular con el driver de MariaDB en `module-info.java` y hacer que FXML inyectara controladores y modelo sin errores de reflexión. También la lógica de fechas y la coordinación de formularios modales con callbacks. Lo resolví leyendo los errores, aislando módulos y probando con el smoke test de FXML.

### 50. ¿Por qué elegiste el caso de un gimnasio?

Porque tiene entidades con relaciones claras (socios, planes, pagos, asistencias), permite CRUD completo, reportes útiles y una jerarquía de membresías con precios distintos. Eso permite demostrar herencia, polimorfismo, composición y agregaciones sin inventar un dominio artificial.

### 51. ¿Qué no alcanzaste a implementar?

El CRUD completo de asistencias en la interfaz (el DAO lo tiene, pero la UI solo registra y lista), login de usuarios, transacciones multi-paso, pool de conexiones y `BigDecimal`. Son limitaciones conscientes, no fallas ocultas; las tengo identificadas y sé cómo abordarlas.

### 52. ¿Usaste inteligencia artificial?

Responde con la verdad. La pauta prohíbe su uso y las consecuencias pueden ser graves; no inventes una coartada. Lo que sí puedes hacer es demostrar dominio real del código: explica cada capa, reproduce un cambio en vivo y justifica las decisiones. Esta guía no enseña a ocultar nada.

---

## D. Preguntas “trampa” y de diseño

### 53. ¿Quién crea el repositorio y los DAO? ¿No viola MVC?

`MainController` no conoce las implementaciones: llama a `RepositoryFactory.crear()`. La factory es el punto de composición y la única clase que hace `new SocioDAOImpl()`. El controlador depende de `GimnasioRepository`, y el repositorio depende de las interfaces DAO. En pruebas se construye con DAOs en memoria. Eso reduce el acoplamiento y mantiene el patrón Repository.

### 54. ¿El Repository no se convierte en un “God object”?

Es una fachada deliberada para un dominio pequeño: agrupa operaciones de cinco entidades y reportes. No contiene SQL; delega en los DAO. Si el sistema creciera, lo dividiría por agregados (`SocioRepository`, `PagoRepository`, `ReporteRepository`) o introduciría una capa de servicios.

### 55. ¿Por qué la lógica de vencimiento está en el modelo y no en un servicio?

Porque es una regla del dominio: un socio conoce su membresía y su fecha de inicio, y el vencimiento se deriva de ambos. Ponerlo en el modelo evita duplicar la regla en cada controlador. Si hubiera reglas que coordinan varias entidades (pagar y renovar), ahí sí usaría un servicio.

### 56. ¿Por qué no hay login ni roles?

Porque el alcance de la EFT es la gestión del gimnasio, no la seguridad de usuarios. La base no tiene tabla de usuarios. Para agregarlo: tabla `usuarios` con hash de contraseña (BCrypt), roles (admin, recepcionista), sesión en memoria y validación en el arranque.

### 57. ¿Qué pasa si dos usuarios editan el mismo registro a la vez?

La aplicación es de escritorio y está pensada para un usuario. La base protege la integridad con claves y restricciones, pero no hay bloqueo optimista. En un escenario multiusuario agregaría una columna `version` y validaría `UPDATE ... WHERE id = ? AND version = ?`, o usaría `SELECT ... FOR UPDATE`.

### 58. ¿Por qué la UI de asistencias no tiene editar ni eliminar?

Porque la asistencia se registra como un evento histórico: se crea con fecha y hora del sistema y no debería editarse. El DAO sí implementa el CRUD completo. Si la pauta exigiera edición, agregaría un formulario y botones, pero perdería el sentido de “registro histórico”.

### 59. ¿Qué harías si la tabla tuviera millones de registros?

Hoy el repositorio carga todo en memoria y filtra con streams; eso no escala. Cambiaría a consultas paginadas (`LIMIT/OFFSET` o claves), filtros en SQL con índices, un pool de conexiones y reportes agregados en la base. La UI cargaría páginas, no la tabla completa.

### 60. Si el docente te pide agregar un campo en vivo, ¿cómo lo harías?

Seguiría el flujo de capas:

1. Agregar el atributo en el modelo y sus getters/setters.
2. Agregar la columna en el script SQL (o un `ALTER TABLE`).
3. Actualizar el `INSERT`, `UPDATE`, `SELECT` y el mapeo del DAO.
4. Agregar el campo en el FXML y en el controlador del formulario.
5. Mostrarlo en la tabla si corresponde.
6. Ejecutar las pruebas y probar el flujo completo.

Eso demuestra que entiendo la arquitectura y que puedo extenderla sin romper las capas.
