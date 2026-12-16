# Banco de preguntas para la defensa — GymFlow

> 60 preguntas típicas de una defensa de DSY1102, con respuestas cortas para la versión **consola + MySQL**.
> Practica en voz alta: 20 segundos por respuesta, 40 segundos si el docente pide profundizar.
> Guía principal: [GUIA-DEFENSA.md](GUIA-DEFENSA.md).

---

## A. Programación orientada a objetos

### 1. ¿Qué es la POO y cómo se aplica en GymFlow?

Es un paradigma que organiza el software en objetos con estado (atributos) y comportamiento (métodos). En GymFlow se aplica en el modelo del dominio (`Socio`, `Entrenador`, `Membresia`, `Pago`, `Asistencia`), en las interfaces DAO y en la capa de consola. Cada clase encapsula sus datos y expone solo lo necesario.

### 2. ¿Dónde hay herencia?

En dos jerarquías:

- `Persona` (abstracta) → `Socio` y `Entrenador`.
- `Membresia` (abstracta) → `MembresiaMensual` y `MembresiaAnual`.

Las subclases heredan atributos y métodos comunes y agregan o sobrescriben comportamiento.

### 3. ¿Por qué `Persona` es abstracta?

Porque en el dominio no existe una “persona” genérica: solo socios y entrenadores. La clase base concentra los datos comunes (RUT, nombres, email, teléfono) y obliga a definir `getRol()`. Así se evita crear objetos incompletos.

### 4. ¿Diferencia entre clase abstracta e interfaz?

Una clase abstracta puede tener estado, constructores y métodos con implementación; se hereda una sola vez. Una interfaz define un contrato y se puede implementar varias. En GymFlow uso abstractas para `Persona` y `Membresia` (tienen estado común) e interfaces para `GenericDAO<T>` y los cinco DAO específicos (`SocioDAO`, `MembresiaDAO`, `PagoDAO`, `EntrenadorDAO`, `AsistenciaDAO`).

### 5. ¿Dónde hay polimorfismo?

En `Membresia.calcularPrecioFinal()`, `getDuracionDias()`, `getPrecioMensualEquivalente()` y `getBeneficios()`: la referencia es `Membresia`, pero en ejecución el objeto es `MembresiaMensual` o `MembresiaAnual`. También en `Persona.getRol()` y en el mapeo del DAO, que usa `MembresiaFactory` para devolver la subclase correcta.

### 6. ¿Sobrescritura vs sobrecarga?

- **Sobrescritura (`@Override`):** misma firma en la subclase, comportamiento distinto. Ejemplo: `calcularPrecioFinal()` en `MembresiaAnual`.
- **Sobrecarga:** mismo nombre con parámetros distintos en la misma clase. Ejemplo funcional: `Validador.validarRango(int, int, int, String)` para la edad y `validarRango(double, double, double, String)` para el precio. Los constructores de `Socio` también están sobrecargados, pero el ejemplo que se ejecuta en la demo es `validarRango`.

### 7. ¿Dónde hay encapsulamiento?

En todas las entidades: atributos `private`, constructores y getters/setters. La consola no modifica campos directamente. También hay encapsulamiento de persistencia: la consola no conoce la `Connection` ni el SQL.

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

Centraliza la creación de la subclase correcta según el `tipo` que viene de la base o del formulario de consola. El DAO y la consola trabajan con `Membresia` sin acoplarse a `MembresiaMensual` o `MembresiaAnual`.

### 12. ¿Qué excepciones propias tienes y por qué?

- `ValidacionException extends Exception` (checked): error esperado de datos del usuario; obliga a manejarlo en la capa de consola.
- `PersistenciaException extends RuntimeException` (unchecked): falla técnica de la base; se envuelve la `SQLException` y se captura en el borde (`ConsolaGymFlow`) para mostrar un mensaje `[Base de datos]`.

### 13. ¿Qué colecciones tipadas usas?

`List<Socio>`, `List<Pago>`, `List<Asistencia>`, `List<Membresia>`, `List<Entrenador>`, `Map<Integer, List<Socio>>`, `Map<YearMonth, List<Pago>>`, `List<List<String>>` para filas de tablas/CSV y `Optional<T>`. Todas declaran su tipo; no uso colecciones crudas.

### 14. ¿Dónde usas streams y para qué?

En `GimnasioRepository`: `filter` para socios activos y por vencer, `Collectors.groupingBy` para agrupar por membresía y por mes, `mapToDouble` + `sum` para totales, `sorted` + `Comparator` para ordenar y `toList` para materializar. También en `ConsolaGymFlow` para el filtro de pagos y para transformar reportes a filas de tabla.

### 15. ¿Cómo implementaste `equals` y `hashCode`?

En `Persona` y `Membresia` comparo por `id` cuando la entidad ya está persistida (`id != 0`). Si es transitoria, uso el RUT o el nombre. Así dos objetos con el mismo ID se consideran iguales y funcionan correctamente en colecciones.

---

## B. Aplicación de consola

### 16. ¿Qué arquitectura tiene GymFlow si no hay MVC?

Usa una arquitectura por capas: **consola → repositorio → DAO → JDBC → MySQL**. La consola (`ConsolaGymFlow` y `LectorConsola`) es la presentación; `GimnasioRepository` concentra las operaciones de negocio; los DAO definen los contratos de persistencia y sus implementaciones JDBC contienen el SQL; `DatabaseConnection` centraliza la conexión.

### 17. ¿Por qué la aplicación es de consola y no JavaFX?

Porque el equipo decidió reemplazar la interfaz JavaFX/FXML/MVC y el driver MariaDB por una aplicación de consola con MySQL Connector/J. Se conservaron el modelo de dominio, la herencia, el polimorfismo, DAO/Repository, las validaciones, los reportes y la persistencia real. Es una decisión consciente: los indicadores de JavaFX/FXML/MVC no se cumplen en esta versión y lo reconozco con transparencia.

### 18. ¿Cómo se inicia la aplicación?

`App.main()` llama a `DatabaseConnection.probarConexion()` para verificar MySQL; si falla, muestra un mensaje con instrucciones y termina. Si conecta, crea el repositorio con `RepositoryFactory.crear()` y ejecuta `new ConsolaGymFlow(repository, new Scanner(System.in), System.out).iniciar()`.

### 19. ¿Cómo se navega por la aplicación?

`ConsolaGymFlow` tiene un ciclo `do-while` con el menú principal (`switch` sobre la opción). Las opciones 1 a 6 abren submenús de socios, membresías, pagos, asistencias, entrenadores y reportes; cada submenú tiene su propio ciclo y la opción `0` vuelve al menú principal. La opción `0` del menú principal sale del programa.

### 20. ¿Cómo se leen y validan los datos por consola?

`LectorConsola` encapsula un `Scanner` y ofrece `leerLinea`, `leerEntero`, `leerMonto`, `leerFecha` y `confirmar`. Los datos de negocio se validan con `Validador` (RUT, nombres, email, teléfono, fechas, montos) y lanzan `ValidacionException`. `ConsolaGymFlow` captura esa excepción, imprime `[Validación] mensaje` y vuelve al menú sin cerrar la aplicación. Para valores numéricos inválidos, `LectorConsola` reintenta la lectura.

### 21. ¿Cómo se imprimen las tablas en consola?

`ConsolaGymFlow.imprimirTabla()` recibe encabezados y filas; calcula el ancho máximo de cada columna, arma un separador con guiones y `println` cada fila con espacios de relleno. Si no hay registros, imprime `(sin registros)`. Así las tablas quedan alineadas sin usar librerías externas.

### 22. ¿Cómo funciona el filtro de pagos?

En `menuPagos()`, la opción “Filtrar pagos” pide un texto, lo pasa a minúsculas y recorre `repository.listarPagos()` con un stream, comparando socio, RUT, método y estado con `contains`. El resultado se muestra con la misma tabla de pagos. No se modifica la base.

### 23. ¿Qué pasa si el usuario escribe una opción inválida o se termina la entrada?

`leerEntero()` repite la pregunta hasta recibir un entero. Si el número no corresponde a una opción del `switch`, se imprime “Opción no válida” y se vuelve al menú. Si la entrada estándar se cierra, `LectorConsola` lanza `FinEntrada`, que `ConsolaGymFlow.iniciar()` captura para despedirse y salir limpiamente.

### 24. ¿Cómo se exportan los reportes a CSV?

`CsvUtil.escribir(destino, encabezados, filas)` crea las carpetas necesarias, escribe un BOM UTF-8, usa `;` como separador y entrecomilla los valores que contienen `;`, comillas o saltos de línea, duplicando las comillas internas. `menuReportes()` opción 5 permite exportar socios por membresía, ingresos por mes, socios por vencer o asistencias.

### 25. ¿Cómo manejas las fechas por consola?

`LectorConsola.leerFecha()` delega en `FechaUtil.parseFecha()`, que intenta los formatos `dd-MM-yyyy`, `dd/MM/yyyy` y `yyyy-MM-dd`; si ninguno sirve, lanza `ValidacionException`. `ConsolaGymFlow` valida además que la fecha de inicio y la fecha de pago no sean futuras, y que la edad del socio esté entre 14 y 120 años usando `Validador.validarRango`.

---

## C. DAO, Repository y base de datos

### 26. ¿Diferencia entre DAO y Repository?

El DAO sabe *cómo* persistir una entidad: SQL, `PreparedStatement`, mapeo de `ResultSet`. El Repository ofrece operaciones de negocio y agrupa varios DAO; la consola solo conoce el Repository. En GymFlow, `SocioDAOImpl` es DAO y `GimnasioRepository` es la fachada.

### 27. ¿Por qué los DAO son interfaces?

Para definir un contrato estable y desacoplar. `GimnasioRepository` depende de `SocioDAO`, no de `SocioDAOImpl`; eso permite inyectar implementaciones en memoria en las pruebas o cambiar la implementación sin tocar el repositorio. Es el principio de inversión de dependencias.

### 28. ¿Cómo evitas la inyección SQL?

Todas las consultas usan `PreparedStatement` con parámetros `?`. Nunca concateno datos del usuario. Por ejemplo: `SELECT ... WHERE rut = ?` y luego `sentencia.setString(1, rut)`. El driver escapa el valor.

### 29. ¿Diferencia entre `Statement` y `PreparedStatement`?

`Statement` ejecuta SQL concatenado y es vulnerable a inyección. `PreparedStatement` se precompila, usa parámetros y evita inyección; además es más eficiente si se reutiliza. En el proyecto todos los DAO usan `PreparedStatement`.

### 30. ¿Cómo cierras los recursos?

Con `try-with-resources`: declaro `Connection`, `PreparedStatement` y `ResultSet` en el `try`, y Java los cierra automáticamente en orden inverso, incluso si hay excepción. `DatabaseConnection.close()` existe como alternativa, pero los DAO usan el `try-with-resources`.

### 31. ¿Cómo obtienes el ID generado al insertar?

Con `conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)`, luego `getGeneratedKeys()` y `setId(...)` en la entidad. Así el objeto queda sincronizado con la base y puede usarse de inmediato en la consola y en los reportes.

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

No. `DriverManager` abre una conexión por operación y el `try-with-resources` la cierra. Para una aplicación de consola con un usuario es suficiente. En un sistema con concurrencia usaría HikariCP o un pool del servidor de aplicaciones.

### 39. ¿Por qué la base usa `DECIMAL` y Java usa `double`?

La base usa `DECIMAL(10,2)` porque es exacto para dinero. En Java usé `double` por simplicidad y porque los montos de la demo son enteros en CLP. En producción usaría `BigDecimal` para evitar errores de redondeo; es una mejora identificada.

### 40. ¿Qué pasa si la base de datos está caída?

Al iniciar, `DatabaseConnection.probarConexion()` lanza `SQLException`, `App` la captura y muestra un mensaje claro con las verificaciones recomendadas. Si la base se cae durante la ejecución, el DAO lanza `PersistenciaException`; `ConsolaGymFlow` la captura e imprime `[Base de datos] ...` sin cerrar la aplicación, y el usuario puede volver a intentar.

### 41. ¿Dónde están las credenciales?

En `src/main/resources/db.properties`: URL, usuario y contraseña. No están codificadas en el código Java. Para XAMPP uso `root` sin contraseña; en producción usaría un usuario dedicado, variables de entorno y una contraseña segura.

### 42. ¿Por qué usas MySQL Connector/J?

Porque la aplicación se conecta a MySQL de XAMPP usando el conector oficial de MySQL. El proyecto declara `com.mysql:mysql-connector-j:8.4.0`, el driver es `com.mysql.cj.jdbc.Driver` y la URL es `jdbc:mysql://localhost:3306/gimnasio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`. Los parámetros evitan advertencias de SSL/zona horaria en un entorno local.

### 43. ¿Cómo pruebas la base de datos?

Con dos pruebas habilitadas por `-Ddb.test=true`:

- `RepositorySmokeTest`: lista socios, membresías, pagos y asistencias, y genera reportes contra MySQL real; no modifica datos.
- `PersistenciaDatosIntegracionTest`: inserta un socio de prueba (RUT `11111111-1`), le agrega un pago y una asistencia, crea un repositorio nuevo para simular un reinicio y verifica que los tres siguen en MySQL; al final elimina el socio y la cascada limpia pago y asistencia.

Las pruebas unitarias no dependen de la base; el repositorio también se prueba con DAOs en memoria.

### 44. ¿Cuántas ramas y tags tiene el repositorio?

El historial tiene commits descriptivos y tres ramas de funcionalidad fusionadas con `merge --no-ff`: `feature/exportar-reportes`, `feature/inyeccion-dao` y `feature/consola-mysql`. Los tags son `v1.0.0`, `v1.1.0`, `v1.1.1`, `v1.2.0` y `v2.0.0`. El repositorio es público en GitHub.

### 45. ¿Qué contiene el ZIP de entrega?

La carpeta `GimnasioFT` con el proyecto Maven, el script SQL, la documentación, las evidencias, el Maven Wrapper y la carpeta `.git` completa (ramas, commits y tags). No incluye `target/` ni archivos temporales.

### 46. ¿Qué pruebas tienes y qué cubren?

- `ValidadorTest`: 22 casos de RUT, email, teléfono, nombres, fechas y montos.
- `MembresiaTest`: 4 casos de duración, precio final y equivalente mensual.
- `CsvUtilTest`: 7 casos de escape y escritura de CSV.
- `GimnasioRepositoryInyeccionTest`: 3 casos del repositorio con DAOs en memoria, sin base de datos.
- `RepositorySmokeTest`: integración con MySQL real (lectura y reportes).
- `PersistenciaDatosIntegracionTest`: integración con MySQL real (alta de socio, pago y asistencia, recarga y limpieza).

Total: **38 pruebas** (36 unitarias y 2 de integración opcionales). Las dos de integración están condicionadas por la propiedad `db.test` para no exigir MySQL en cualquier máquina.

### 47. ¿Por qué Maven y el wrapper? ¿Cómo se ejecuta?

Maven gestiona dependencias (MySQL Connector/J y JUnit 5), compila con Java 21 y empaqueta el JAR con `maven-shade-plugin`. El wrapper incluido permite compilar sin instalar Maven. Se ejecuta con `mvnw.cmd clean compile exec:java` (o `java -jar target\gimnasio-ft-2.0.0.jar`); las pruebas con `mvnw.cmd test` y la integración con `mvnw.cmd "-Ddb.test=true" test`.

### 48. ¿Qué mejorarías del proyecto?

Login y roles, pool de conexiones, transacciones para operaciones multi-paso, `BigDecimal` para dinero, paginación y filtros en SQL, borrado lógico, CRUD completo de asistencias desde la consola (el DAO ya lo implementa), exportación a PDF y, si se requiriera, una interfaz gráfica.

### 49. ¿Qué fue lo más difícil?

Integrar MySQL Connector/J con la configuración externa y verificar la persistencia real: que un socio con su pago y asistencia siguiera en la base al crear un repositorio nuevo. También la lectura robusta por consola, los reintentos ante datos inválidos y el formateo de tablas. Lo resolví probando con la base real, con la prueba de integración y con las evidencias de ejecución.

### 50. ¿Por qué elegiste el caso de un gimnasio?

Porque tiene entidades con relaciones claras (socios, planes, pagos, asistencias), permite CRUD completo, reportes útiles y una jerarquía de membresías con precios distintos. Eso permite demostrar herencia, polimorfismo, composición y agregaciones sin inventar un dominio artificial.

### 51. ¿Qué no alcanzaste a implementar?

El CRUD completo de asistencias desde la consola (el DAO lo tiene, la consola solo registra y lista), login de usuarios, transacciones multi-paso, pool de conexiones y `BigDecimal`. Además, esta versión no incluye JavaFX/FXML/MVC porque fueron reemplazados por la consola. Son limitaciones conscientes, no fallas ocultas.

### 52. ¿Usaste inteligencia artificial?

Responde con la verdad. La pauta prohíbe su uso y las consecuencias pueden ser graves; no inventes una coartada. Lo que sí puedes hacer es demostrar dominio real del código: explica cada capa, reproduce un cambio en vivo y justifica las decisiones. Esta guía no enseña a ocultar nada.

---

## D. Preguntas “trampa” y de diseño

### 53. ¿Quién crea el repositorio y los DAO?

`App` no conoce las implementaciones: llama a `RepositoryFactory.crear()`. La factory es el punto de composición y la única clase que hace `new SocioDAOImpl()`. `ConsolaGymFlow` depende de `GimnasioRepository`, y el repositorio depende de las interfaces DAO. En pruebas se construye con DAOs en memoria. Eso reduce el acoplamiento y mantiene el patrón Repository.

### 54. ¿El Repository no se convierte en un “God object”?

Es una fachada deliberada para un dominio pequeño: agrupa operaciones de cinco entidades y reportes. No contiene SQL; delega en los DAO. Si el sistema creciera, lo dividiría por agregados (`SocioRepository`, `PagoRepository`, `ReporteRepository`) o introduciría una capa de servicios.

### 55. ¿Por qué la lógica de vencimiento está en el modelo y no en un servicio?

Porque es una regla del dominio: un socio conoce su membresía y su fecha de inicio, y el vencimiento se deriva de ambos. Ponerlo en el modelo evita duplicar la regla en la consola. Si hubiera reglas que coordinan varias entidades (pagar y renovar), ahí sí usaría un servicio.

### 56. ¿Por qué no hay login ni roles?

Porque el alcance de la EFT es la gestión del gimnasio, no la seguridad de usuarios. La base no tiene tabla de usuarios. Para agregarlo: tabla `usuarios` con hash de contraseña (BCrypt), roles (admin, recepcionista), sesión en memoria y validación en el arranque.

### 57. ¿Qué pasa si dos usuarios editan el mismo registro a la vez?

La aplicación está pensada para un usuario en consola. La base protege la integridad con claves y restricciones, pero no hay bloqueo optimista. En un escenario multiusuario agregaría una columna `version` y validaría `UPDATE ... WHERE id = ? AND version = ?`, o usaría `SELECT ... FOR UPDATE`.

### 58. ¿Por qué la consola de asistencias no permite editar ni eliminar?

Porque la asistencia se registra como un evento histórico: se crea con fecha y hora del sistema y no debería editarse. El DAO sí implementa el CRUD completo. Si la pauta exigiera edición, agregaría opciones al submenú de asistencias, pero perdería el sentido de “registro histórico”.

### 59. ¿Qué harías si la tabla tuviera millones de registros?

Hoy el repositorio carga todo en memoria y filtra con streams; eso no escala. Cambiaría a consultas paginadas (`LIMIT/OFFSET` o claves), filtros en SQL con índices, un pool de conexiones y reportes agregados en la base. La consola mostraría páginas, no la tabla completa.

### 60. Si el docente te pide agregar un campo en vivo, ¿cómo lo harías?

Seguiría el flujo de capas:

1. Agregar el atributo en el modelo y sus getters/setters.
2. Agregar la columna en el script SQL (o un `ALTER TABLE`).
3. Actualizar el `INSERT`, `UPDATE`, `SELECT` y el mapeo del DAO.
4. Agregar la lectura del campo en `ConsolaGymFlow` con su validación en `Validador` o `FechaUtil`.
5. Mostrarlo en las tablas y reportes si corresponde.
6. Ejecutar las pruebas y probar el flujo completo en MySQL.

Eso demuestra que entiendo la arquitectura y que puedo extenderla sin romper las capas.
