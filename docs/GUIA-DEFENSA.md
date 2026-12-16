# Guía de defensa oral — GymFlow (EFT DSY1102)

> Documento maestro para preparar y ejecutar la defensa de 15 minutos de la versión **consola + MySQL**.
> Complementos:
> - [PREGUNTAS-DEFENSA.md](PREGUNTAS-DEFENSA.md): banco de 60 preguntas con respuestas.
> - [CHEATSHEET-DEFENSA.md](CHEATSHEET-DEFENSA.md): resumen de una página para imprimir.

---

## 0. Cómo usar esta guía

1. Léela completa una vez, sin memorizar.
2. Ejecuta la demo dos veces siguiendo el guion.
3. Grábate con cronómetro y corrige solo tres cosas.
4. El día de la defensa usa únicamente el cheatsheet.

No memorices palabra por palabra: memoriza la **estructura**, los **números** y las **frases de transición**. Si el docente interrumpe, responde y retoma con “Como decía…”.

> **Transparencia sobre el alcance:** la pauta EFT pedía una interfaz JavaFX con FXML y MVC. A solicitud del equipo, esta versión **v2.0.0** reemplazó JavaFX/FXML/CSS/MVC y el driver MariaDB por una **aplicación de consola con MySQL Connector/J**. Si el docente pregunta, dilo con honestidad: se mantienen el modelo, la herencia, el polimorfismo, DAO/Repository, las validaciones, los reportes y la persistencia real en MySQL; lo que cambió fue la capa de presentación y el driver.

---

## 1. Antes de la defensa: checklist de 10 minutos

### 1.1 Entorno

- [ ] XAMPP abierto y **MySQL en verde**.
- [ ] phpMyAdmin abierto en `http://localhost/phpmyadmin` con `gimnasio_db` visible.
- [ ] Terminal o NetBeans abierto en la carpeta `GimnasioFT`.
- [ ] Aplicación ejecutándose con `.\mvnw.cmd clean compile exec:java` (o con el JAR `java -jar target\gimnasio-ft-2.0.0.jar`).
- [ ] Notificaciones de Windows y del celular silenciadas.
- [ ] Fuente de la consola/IDE grande (14–16 px) y terminal con ancho suficiente para las tablas.
- [ ] Navegador sin pestañas ajenas; escritorio limpio.

### 1.2 Archivos abiertos en el IDE (en este orden)

1. `pom.xml` y `src/main/resources/db.properties`
2. `model/Persona.java` y `model/Socio.java`
3. `model/Membresia.java` y `model/MembresiaAnual.java`
4. `dao/GenericDAO.java` y `dao/impl/SocioDAOImpl.java`
5. `repository/GimnasioRepository.java` y `repository/RepositoryFactory.java`
6. `consola/ConsolaGymFlow.java` y `database/DatabaseConnection.java`
7. `database/gimnasio_db.sql`
8. `docs/MER.md`

### 1.3 Datos preparados para la demo

| Dato | Valor |
|---|---|
| RUT inválido para mostrar el error | `12.345.678-9` |
| RUT válido para crear el socio | `11.111.111-1` (o `22.222.222-2` si ya existe) |
| Nombre / apellidos | `Alumno Defensa` / `Prueba Final` |
| Email / teléfono | `defensa@gymflow.cl` / `+56 9 1111 1111` |
| Fecha de nacimiento | `01-01-2000` |
| Membresía | `Plan Full` (ID 1 en los datos de prueba) |
| Fecha de inicio | Enter para usar hoy |
| Pago | `$34.990` (Enter para aceptar el sugerido), método `Tarjeta` (opción 2), estado `Pagado` (opción 1) |

> Si el RUT `11.111.111-1` ya existe porque ensayaste antes, bórralo con la opción 5 del menú de socios o usa `22.222.222-2`.

### 1.4 Regla de oro

Si algo falla, **no te disculpes tres veces ni reinicies todo**. Di: “Voy a mostrar el mismo flujo con el respaldo que tengo preparado”, y usa phpMyAdmin, las evidencias de `evidencias/consola/` o el código. La calma vale más que la demo perfecta.

---

## 2. Estructura de la defensa (15 minutos)

| Tiempo | Bloque | Objetivo | Qué mostrar |
|---|---|---|---|
| 0:00–1:00 | Apertura | Contexto y alcance | App de consola con resumen inicial |
| 1:00–3:00 | Arquitectura y POO | Capas, herencia, polimorfismo | Paquetes y diagrama de clases |
| 3:00–4:30 | Base de datos | Modelo, 3FN, integridad | `gimnasio_db.sql` y `MER.md` |
| 4:30–10:30 | Demo funcional | CRUD, validaciones, pagos, asistencias, reportes, CSV | Menús de la consola y phpMyAdmin |
| 10:30–13:30 | Código clave | Consola, DAO, Repository, `PreparedStatement` | 4 archivos del IDE |
| 13:30–15:00 | Pruebas, Git y cierre | Calidad, persistencia y entrega | Terminal y `.git` |

> El docente puede interrumpir. Este orden es una ruta, no una camisa de fuerza. Si te apura, salta a la versión de 8 minutos del punto 4.8.

---

## 3. Guion palabra por palabra

### 3.1 Apertura (0:00–1:00)

> “Buenos días. Soy **[tu nombre]** y voy a presentar **GymFlow**, un sistema para administrar un gimnasio. Resuelve el problema de llevar socios, membresías, pagos, entrenadores y asistencias en planillas separadas: aquí todo queda centralizado en una base de datos relacional MySQL.
>
> Está desarrollado en **Java 21 como aplicación de consola**, aplica los patrones **DAO y Repository**, y se conecta a **MySQL de XAMPP** mediante **MySQL Connector/J** con consultas parametrizadas.
>
> La aplicación permite crear, editar, eliminar y buscar registros, validar datos como el RUT chileno, registrar pagos y asistencias, y generar reportes de ingresos y vencimientos. Esta versión de consola reemplaza la interfaz JavaFX/FXML que tenía la entrega anterior.”

**No empieces mostrando código.** Empieza mostrando la consola con el resumen y el problema que resuelve.

### 3.2 Arquitectura y POO (1:00–3:00)

> “La arquitectura sigue el flujo **consola → repositorio → DAO → JDBC → base de datos**.
>
> La **consola** (`ConsolaGymFlow`) muestra los menús, lee las opciones con `Scanner`, valida los datos con `Validador` y delega todas las operaciones en el repositorio. El **repositorio** (`GimnasioRepository`) es la única puerta de la consola hacia los datos y recibe los DAO por constructor; una **factory** (`RepositoryFactory`) los compone al arrancar. Los **DAO** contienen el SQL y el mapeo del `ResultSet`. Ninguna clase de consola escribe SQL ni abre conexiones.”

Señala en el IDE:

- `model/`: `Persona` y `Membresia` son **abstractas**; `Socio` y `Entrenador` heredan de `Persona`; `MembresiaMensual` y `MembresiaAnual` heredan de `Membresia`.
- `dao/`: `GenericDAO<T>` define el contrato CRUD; `SocioDAOImpl` lo implementa con JDBC.
- `repository/`: `GimnasioRepository` recibe los cinco DAO por constructor; `RepositoryFactory` es el único punto que crea las implementaciones.
- `consola/`: `ConsolaGymFlow` contiene los menús y `LectorConsola` gestiona la lectura con reintentos.
- `database/`: `DatabaseConnection` lee `db.properties` y entrega conexiones nuevas.

> “El polimorfismo se ve cuando el repositorio y la consola trabajan con una referencia `Membresia` sin saber si es mensual o anual. Al llamar `calcularPrecioFinal()`, Java ejecuta la versión de la subclase. Lo mismo pasa con `Persona.getRol()` en `Socio` y `Entrenador`.”

### 3.3 Base de datos y MER (3:00–4:30)

> “El modelo tiene **cinco tablas**: `membresias`, `socios`, `entrenadores`, `pagos` y `asistencias`. Está en **tercera forma normal**.
>
> Los datos del plan viven solo en `membresias`; el socio referencia el plan con `id_membresia`. La duración, el vencimiento y la edad se calculan en Java porque son datos derivados: guardarlos duplicaría información y podría generar inconsistencias.
>
> Los pagos y asistencias referencian al socio con clave foránea. Si se elimina un socio, sus pagos y asistencias se eliminan en cascada; si se intenta eliminar una membresía con socios asociados, la base lo impide con `ON DELETE RESTRICT`. Además hay `UNIQUE` en RUT, `CHECK` en estados, tipos y montos, e índices para las búsquedas y reportes.”

Muestra `docs/MER.md` y, si está abierto, phpMyAdmin con las tablas.

### 3.4 Demo funcional (4:30–10:30)

> “Ahora voy a recorrer el flujo completo: primero el resumen inicial, luego el CRUD de socios con validación, el registro de un pago y una asistencia, después membresías y reportes, y al final cierro y vuelvo a abrir la aplicación para mostrar que los datos siguen en MySQL.”

Sigue el detalle del punto 4. Mientras escribes en la consola, narra lo que estás demostrando; no dejes silencios largos.

### 3.5 Código clave (10:30–13:30)

> “Voy a mostrar cinco puntos concretos: polimorfismo, sobrecarga, acceso a datos, repositorio y la capa de consola.”

1. **`Membresia` + `MembresiaAnual`** (30 s): métodos abstractos y sobrescritura.
2. **`Validador.validarRango`** (30 s): dos firmas con el mismo nombre, `int` para la edad y `double` para el precio; el compilador elige.
3. **`SocioDAOImpl`** (40 s): `PreparedStatement`, `try-with-resources`, claves generadas.
4. **`GimnasioRepository` + `RepositoryFactory`** (40 s): interfaces DAO, inyección por constructor, composición y reportes con streams.
5. **`ConsolaGymFlow` + `LectorConsola`** (40 s): menús con `Scanner`, validación con reintentos y tablas formateadas; la consola solo conoce el repositorio.

Cierra con:

> “La idea es que cada capa tenga una responsabilidad: la consola no escribe SQL ni decide reglas de negocio, el repositorio coordina los DAO y los DAO contienen el SQL y el mapeo de datos.”

### 3.6 Pruebas, Git y cierre (13:30–15:00)

> “El proyecto incluye **38 pruebas**: 22 de validaciones, 4 del modelo de membresías, 7 del escape y escritura de CSV, 3 del repositorio con DAOs en memoria y 2 de integración contra la base real. Una de integración lee datos y reportes; la otra inserta un socio, un pago y una asistencia, crea un repositorio nuevo para simular un reinicio y verifica que todo sigue en MySQL, y luego limpia los datos.
>
> El repositorio público tiene el historial de commits, las ramas de funcionalidad fusionadas con `merge --no-ff` y los tags `v1.0.0`, `v1.1.0`, `v1.1.1`, `v1.2.0` y `v2.0.0`. El ZIP incluye la carpeta `.git`, el script SQL y la documentación, sin la carpeta `target`.
>
> Como cierre: GymFlow es una aplicación de consola en Java 21 que cumple DAO/Repository, herencia, polimorfismo, interfaces, excepciones, colecciones tipadas, validaciones, CRUD, filtros, reportes, exportación CSV y persistencia real en MySQL con consultas parametrizadas. Quedo atento a sus preguntas.”

---

## 4. Demo paso a paso

### 4.1 Inicio y resumen (30–45 s)

**Acción:** ejecuta `.\mvnw.cmd clean compile exec:java` (o el JAR) y quédate en el menú principal.

La consola muestra:

```text
============================================================
  GYMFLOW - GESTIÓN DE GIMNASIO (MySQL)
============================================================
Resumen: 10 socios (7 activos) | 15 pagos | 12 asistencias | Ingresos del mes: $169.940
```

**Qué decir:**

> “Este es el resumen inicial. Se calcula en vivo desde la base: socios registrados, socios activos, pagos, asistencias e ingresos del mes. No hay datos hardcodeados: el repositorio consulta MySQL y agrupa con streams.”

**No expliques cada número**; menciona que se obtiene con `repository.listarSocios()`, `listarPagos()`, `listarAsistencias()` y `totalIngresosMesActual()`.

### 4.2 Socios (3–4 min)

1. Elige `1` (Socios) y luego `1` (Listar socios).
   > “La consola imprime una tabla formateada con ID, RUT, nombre, membresía, fechas, estado y precio.”
2. Elige `3` (Agregar socio).
3. Escribe el RUT inválido `12.345.678-9` y completa nombres `Alumno`, apellidos `Defensa`, email `defensa@gymflow.cl`, teléfono `+56 9 1111 1111`, fecha de nacimiento `01-01-2000`.
   > “El RUT se valida con módulo 11 antes de llegar a la base. La consola captura `ValidacionException` y muestra `[Validación] ...` sin cerrar la aplicación.”
4. Vuelve a elegir `3` (Agregar socio) y usa el RUT válido `11.111.111-1` (o `22.222.222-2`).
5. En membresía elige `1` (Plan Full), en fecha de inicio presiona Enter (hoy), en estado Enter (Activo).
   > “Al guardar, la consola llama al repositorio, este al DAO, el DAO hace el `INSERT` con `PreparedStatement` y devuelve el ID generado. La consola muestra ‘Socio #N registrado y guardado en MySQL’.”
6. Elige `6` (Ver ficha del socio), ingresa el RUT del socio creado. Muestra datos, 0 pagos y 0 asistencias.
7. Elige `7` (Registrar asistencia a un socio), ingresa el RUT.
   > “Solo permite registrar asistencia a socios activos. La fecha y la hora se toman del sistema y se insertan en `asistencias`.”
8. Elige `8` (Agregar pago a un socio), ingresa el RUT, acepta el monto sugerido `$34.990` con Enter, Enter en fecha, método `2` (Tarjeta) y estado `1` (Pagado).
   > “El monto sugerido sale del precio final de la membresía, calculado con polimorfismo. El pago se inserta con el ID del socio.”
9. Elige `6` (Ver ficha del socio) otra vez y muestra que ya aparecen 1 pago y 1 asistencia.
10. Opcional: elige `4` (Editar socio), cambia el teléfono y guarda.
    > “La edición reutiliza el mismo modelo y el `UPDATE` parametrizado; los campos vacíos conservan el valor actual.”
11. **No elimines al socio todavía**; lo usarás para demostrar la persistencia y el reporte.

### 4.3 Membresías (1–2 min)

1. Vuelve (`0`) y elige `2` (Membresías), luego `1` (Listar membresías).
2. Ubica **Plan Anual Premium**.
   > “El precio base es $29.990. El precio final no está guardado: se calcula como base × 12 meses × 0,9. Por eso el plan anual muestra $323.892 y el precio mensual equivalente es $26.991.”
3. Elige `2` (Agregar membresía): tipo `1` (Mensual), nombre `Plan Demo`, precio base `25000`, descripción `Temporal`.
   > “`MembresiaFactory` decide qué subclase crear según el tipo. El precio final y la duración se resuelven por polimorfismo.”
4. Lista de nuevo y muestra `Plan Demo` con duración 30 días y precio final $25.000.
5. Elige `4` (Eliminar membresía), ingresa su ID y confirma `s`.
   > “La base impide borrar un plan con socios asociados mediante `ON DELETE RESTRICT`; este plan temporal no tiene socios, así que se elimina sin problemas.”

### 4.4 Pagos (1–2 min)

1. Vuelve y elige `3` (Pagos), luego `1` (Listar pagos).
2. Elige `2` (Filtrar pagos) y escribe `Alumno` o `Pagado`.
   > “El filtro recorre en memoria la lista que trajo el repositorio y compara socio, RUT, método y estado.”
3. Elige `6` (Ver pagos de un socio) e ingresa el RUT de `Alumno Defensa` para mostrar que su pago quedó asociado.
4. Opcional: elige `4` (Editar pago), cambia el estado a `2` (Pendiente) y muestra que deja de sumar en los reportes; luego vuelve a `1` (Pagado).
   > “El estado afecta los ingresos del resumen y de los reportes, porque solo se suman los pagos pagados.”

### 4.5 Asistencias y entrenadores (30–45 s)

1. Vuelve y elige `4` (Asistencias), luego `2` (Listar asistencias de un socio), ingresa el RUT y muestra la asistencia recién creada.
   > “La asistencia es un registro histórico: se guarda con fecha y hora del sistema.”
2. Vuelve y elige `5` (Entrenadores), luego `1` (Listar entrenadores) y opcionalmente `2` (Buscar por RUT).
   > “Entrenadores sigue el mismo patrón: tabla en consola, validación de RUT único y CRUD con el repositorio.”

### 4.6 Reportes y CSV (1–2 min)

1. Vuelve y elige `6` (Reportes).
2. Opción `1` (Socios agrupados por membresía): muestra cantidad de socios e ingreso mensual estimado.
3. Opción `2` (Ingresos agrupados por mes): muestra el total histórico recaudado.
   > “Agrupa los pagos pagados por `YearMonth` con `Collectors.groupingBy` y suma con `mapToDouble`.”
4. Opción `3` (Socios con membresía por vencer): ingresa `30` o Enter.
5. Opción `4` (Historial de asistencias): muestra la tabla completa.
6. Opción `5` (Exportar un reporte a CSV): elige `1` (socios por membresía) y escribe `target/demo-reporte.csv`.
   > “El archivo usa punto y coma y BOM UTF-8 para que Excel reconozca los acentos. El escape de comillas, punto y coma y saltos de línea está cubierto por pruebas.”
7. Abre el CSV en Excel o muestra su contenido.

### 4.7 Cierre y reinicio: persistencia real (1 min)

1. Vuelve al menú principal (`0`) y elige `0` (Salir).
2. Ejecuta de nuevo la aplicación.
3. Entra a Socios (`1`) → Ver ficha del socio (`6`) e ingresa el RUT de `Alumno Defensa`.
   > “Cerré el proceso y abrí uno nuevo: el socio, su pago y su asistencia siguen en MySQL. No hay estado en memoria que se pierda.”
4. Opcional: en phpMyAdmin ejecuta:

   ```sql
   SELECT s.id_socio, s.rut, CONCAT(s.nombres, ' ', s.apellidos) AS socio
   FROM socios s WHERE s.rut = '11.111.111-1';
   SELECT p.id_pago, p.monto, p.fecha_pago, p.estado
   FROM pagos p JOIN socios s ON s.id_socio = p.id_socio WHERE s.rut = '11.111.111-1';
   SELECT a.id_asistencia, a.fecha, a.hora_entrada
   FROM asistencias a JOIN socios s ON s.id_socio = a.id_socio WHERE s.rut = '11.111.111-1';
   ```

5. Para dejar la base limpia: Socios (`1`) → Eliminar socio (`5`) → RUT del socio → `s`. La cascada borra sus pagos y asistencias.
   > “Eliminar un socio pide confirmación y borra en cascada sus pagos y asistencias por las claves foráneas.”

### 4.8 Versión corta de 8 minutos

Si el tiempo se acorta, prioriza:

1. Resumen inicial (30 s).
2. Socios: listar, RUT inválido, alta, asistencia y pago (3 min).
3. Cerrar y reabrir para mostrar la ficha con el pago y la asistencia (1 min).
4. Reportes: ingresos por mes + exportar CSV (1 min).
5. Código: polimorfismo + DAO (2 min).
6. Cierre (30 s).

Deja fuera membresías y entrenadores; menciónalos como “el mismo patrón se repite”.

---

## 5. Código clave: qué mostrar y qué decir

### 5.1 Herencia, encapsulamiento y composición

**Archivos:** `model/Persona.java`, `model/Socio.java`, `model/Entrenador.java`.

```java
public abstract class Persona {
    private int id;
    private String rut;
    private String nombres;
    // ...
    public abstract String getRol();
}
```

```java
public class Socio extends Persona {
    private Membresia membresia;
    private LocalDate fechaInicio;

    public LocalDate getFechaVencimiento() {
        return fechaInicio.plusDays(membresia.getDuracionDias());
    }
}
```

**Qué decir:** “`Persona` concentra los datos comunes y obliga a definir `getRol()`. `Socio` agrega la membresía por **composición**: un socio *tiene* una membresía, no *es* una membresía. Los atributos son privados y se acceden por getters/setters: eso es encapsulamiento.”

### 5.2 Polimorfismo

**Archivos:** `model/Membresia.java`, `MembresiaMensual.java`, `MembresiaAnual.java`, `MembresiaFactory.java`.

```java
public abstract class Membresia {
    public abstract int getDuracionDias();
    public abstract double calcularPrecioFinal();
    public abstract double getPrecioMensualEquivalente();
}
```

```java
@Override
public double calcularPrecioFinal() {
    return getPrecioBase() * MESES * DESCUENTO;
}
```

**Qué decir:** “El código cliente trabaja con `Membresia`, pero en ejecución el objeto es `MembresiaAnual` o `MembresiaMensual`. La llamada se resuelve dinámicamente. `MembresiaFactory` decide qué subclase crear según el `tipo` que viene de la base.”

### 5.3 DAO + `PreparedStatement`

**Archivos:** `dao/GenericDAO.java`, `dao/impl/SocioDAOImpl.java`.

```java
public interface GenericDAO<T> {
    List<T> listar() throws PersistenciaException;
    Optional<T> buscarPorId(int id) throws PersistenciaException;
    T insertar(T entidad) throws PersistenciaException;
    boolean actualizar(T entidad) throws PersistenciaException;
    boolean eliminar(int id) throws PersistenciaException;
}
```

```java
String sql = "SELECT ... FROM socios WHERE rut = ?";
try (Connection conexion = DatabaseConnection.getConnection();
     PreparedStatement sentencia = conexion.prepareStatement(sql)) {
    sentencia.setString(1, rut);
    try (ResultSet rs = sentencia.executeQuery()) {
        return rs.next() ? Optional.of(SocioMapper.mapear(rs)) : Optional.empty();
    }
}
```

**Qué decir:** “La interfaz define el contrato y la implementación contiene el SQL. Uso `PreparedStatement` con `?` para evitar inyección SQL; el driver escapa los valores. `try-with-resources` cierra conexión, sentencia y `ResultSet` incluso si hay excepción. Para insertar pido las claves generadas y asigno el ID al objeto.”

### 5.4 Repository

**Archivos:** `repository/GimnasioRepository.java`, `repository/RepositoryFactory.java`.

```java
public class GimnasioRepository {
    private final SocioDAO socioDAO;
    private final MembresiaDAO membresiaDAO;
    // ...

    public GimnasioRepository(SocioDAO socioDAO, MembresiaDAO membresiaDAO, ...) {
        this.socioDAO = socioDAO;
        this.membresiaDAO = membresiaDAO;
        // ...
    }
}

public final class RepositoryFactory {
    public static GimnasioRepository crear() {
        return new GimnasioRepository(
                new SocioDAOImpl(),
                new MembresiaDAOImpl(),
                new PagoDAOImpl(),
                new EntrenadorDAOImpl(),
                new AsistenciaDAOImpl());
    }
}
```

**Qué decir:** “El repositorio depende de las **interfaces** DAO, no de las implementaciones. `RepositoryFactory` es el único punto de composición: si mañana cambio a otro motor o a datos en memoria, solo cambio la factory. En las pruebas le paso DAOs en memoria y ejecuto las mismas reglas de negocio sin base de datos. Además el repositorio centraliza la unicidad de RUT y los reportes con streams.”

### 5.5 Consola: menús, validación y tablas

**Archivos:** `consola/ConsolaGymFlow.java`, `consola/LectorConsola.java`.

```java
public void iniciar() {
    try {
        mostrarResumen();
        int opcion;
        do {
            mostrarMenuPrincipal();
            opcion = lector.leerEntero("Opción: ");
            switch (opcion) {
                case 1 -> menuSocios();
                case 2 -> menuMembresias();
                case 3 -> menuPagos();
                case 4 -> menuAsistencias();
                case 5 -> menuEntrenadores();
                case 6 -> menuReportes();
                case 0 -> out.println("Hasta pronto.");
                default -> out.println("Opción no válida.");
            }
        } while (opcion != 0);
    } catch (LectorConsola.FinEntrada e) {
        out.println("Entrada finalizada. Saliendo de GymFlow.");
    }
}
```

```java
private void agregarSocio() throws ValidacionException {
    String rut = Validador.validarRut(lector.leerLinea("RUT (ej. 12345678-5): "));
    if (repository.existeRutSocio(rut, null)) {
        throw new ValidacionException("El RUT " + Formato.rut(rut) + " ya está registrado.");
    }
    // ... lectura y validación del resto de campos
    Socio creado = repository.insertarSocio(socio);
    out.println("Socio #" + creado.getId() + " registrado y guardado en MySQL.");
}
```

**Qué decir:** “`ConsolaGymFlow` es la capa de presentación: no escribe SQL ni abre conexiones. Cada operación llama al repositorio y captura `ValidacionException` o `PersistenciaException` para mostrar un mensaje en español. `LectorConsola` encapsula `Scanner`, reintenta cuando el dato no es válido y lanza `FinEntrada` si se cierra la entrada estándar. Las tablas se imprimen calculando el ancho de cada columna.”

### 5.6 Conexión centralizada, `db.properties` y MySQL Connector/J

**Archivos:** `database/DatabaseConnection.java`, `resources/db.properties`, `pom.xml`.

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/gimnasio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=
```

```java
public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(
            CONFIG.getProperty("db.url"),
            CONFIG.getProperty("db.user"),
            CONFIG.getProperty("db.password", ""));
}
```

**Qué decir:** “`DatabaseConnection` lee `db.properties`, carga el driver `com.mysql.cj.jdbc.Driver` y entrega conexiones nuevas. Los DAO las cierran con `try-with-resources`. El proyecto usa la dependencia `com.mysql:mysql-connector-j:8.4.0`; al arrancar, `App` prueba la conexión y, si falla, muestra un mensaje claro en vez de terminar con una excepción.”

### 5.7 SQL normalizado

**Archivo:** `database/gimnasio_db.sql`.

**Qué decir:** “Cada tabla tiene PK. Las FK conectan socio con membresía, pagos y asistencias. Los `CHECK` limitan estados y montos. Los índices aceleran búsquedas por apellido, pagos por fecha/estado y asistencias por fecha. La duración y el vencimiento no se guardan porque se derivan del plan y de la fecha de inicio.”

### 5.8 Sobrecarga de métodos

**Archivos:** `util/Validador.java`; usos en `ConsolaGymFlow`.

```java
public static void validarRango(int valor, int minimo, int maximo, String campo)
        throws ValidacionException { ... }

public static void validarRango(double valor, double minimo, double maximo, String campo)
        throws ValidacionException { ... }
```

**Qué decir:** “Estos dos métodos se llaman igual, pero reciben tipos distintos. El compilador decide cuál usar: `validarRango(edad, 14, 120, ...)` usa la firma `int`; `validarRango(precio, 1000, 100000000, ...)` usa la firma `double`. Eso es sobrecarga: misma clase, mismo nombre, distinta lista de parámetros. No es sobrescritura: la sobrescritura es la de `calcularPrecioFinal()` en las subclases de `Membresia`, y se resuelve en ejecución.”

**Demo:** en Socios, fecha de nacimiento de un menor de 14 años; en Membresías, precio menor a $1.000. Ambos errores salen de la misma familia de métodos.

---

## 6. Trazabilidad con la rúbrica

| Indicador | Dónde mostrarlo | Frase para decirlo |
|---|---|---|
| IE 1.1.1 Tipos y clases | `model/` | “Todos los atributos están tipados; no uso `Object` ni variables sueltas.” |
| IE 1.2.1 Sobrecarga de métodos | `Validador`, `ConsolaGymFlow` | “Dos métodos con el mismo nombre y distinta firma: `validarRango(int...)` para la edad y `validarRango(double...)` para el precio; el compilador elige.” |
| Control de flujo | `MembresiaFactory`, `Validador`, consola y reportes | “Uso `switch` exhaustivo, ciclos y métodos con parámetros y retorno.” |
| IE 1.3.1 Encapsulamiento | `Persona`, `Membresia` | “Atributos privados, constructores y getters/setters.” |
| IE 1.5.1 Polimorfismo y excepciones | `MembresiaAnual`, `exception/` | “Sobrescribo con comportamiento distinto, uso colecciones de subtipos y excepciones propias.” |
| IE 1.6.1 Colecciones tipadas | `GimnasioRepository`, `ConsolaGymFlow` | “`List`, `Map`, `Optional` y listas de filas para las tablas de consola.” |
| IE 2.1.1 JavaFX y módulos | — | **No aplica en esta versión:** se reemplazó JavaFX/FXML por consola; no hay `module-info.java`. |
| IE 2.2.1 FXML y `@FXML` | — | **No aplica en esta versión:** se eliminaron los FXML y controladores. |
| IE 2.3.1 `initialize` y eventos | — | **No aplica en esta versión:** la interacción se maneja con `Scanner` y `switch` en `ConsolaGymFlow`. |
| IE 2.5.1 Tabla y filtro | `ConsolaGymFlow` | “Tablas formateadas en consola y filtro de pagos con streams; sin JavaFX.” |
| IE 2.6.1 Vista secundaria y validación | submenús y `LectorConsola` | “Submenús con retorno al menú principal, validación con `ValidacionException` y mensajes descriptivos.” |
| IE 2.7.1 DAO/Repository | `dao/`, `repository/` | “Interfaz DAO, implementación JDBC y Repository como fachada.” |
| IE 2.8.1 Flujo completo | demo | “Consola → repositorio → DAO → MySQL → repositorio → consola.” |
| IE 3.1.1 Driver JDBC | `pom.xml` | “Dependencia de MySQL Connector/J 8.4.0.” |
| IE 3.2.1 SQL normalizado | `gimnasio_db.sql`, `MER.md` | “PK, FK, CHECK, índices y 3FN.” |
| IE 3.2.2 Conexión centralizada | `DatabaseConnection` | “Un solo punto de conexión y cierre de recursos.” |
| IE 3.3.1 CRUD parametrizado | DAO | “`PreparedStatement`, mapeo de `ResultSet` y filas afectadas.” |
| IE 3.4.1 DAO concreto / Repository | `GimnasioRepository` | “El repositorio depende de las interfaces, no de las implementaciones.” |
| IE 3.6.1 Git | terminal | “Commits descriptivos, ramas fusionadas con `--no-ff`, `.gitignore`, tags y repositorio público.” |

---

## 7. Preguntas clave (respuestas cortas)

> El banco completo con 60 preguntas está en [PREGUNTAS-DEFENSA.md](PREGUNTAS-DEFENSA.md).

**¿Por qué la aplicación es de consola y no JavaFX?**
Porque el equipo decidió reemplazar la interfaz gráfica JavaFX/FXML/MVC y el driver MariaDB por una aplicación de consola con MySQL Connector/J. Se conservó todo el dominio, la persistencia JDBC, DAO/Repository, validaciones y reportes; lo que cambió fue la capa de presentación.

**¿Entonces no cumplen los indicadores de JavaFX/FXML/MVC?**
Correcto, esos indicadores no se cumplen en esta versión. Lo explico con transparencia: la pauta pedía JavaFX/FXML/MVC, y el equipo optó por consola. Lo que sí se demuestra es la arquitectura por capas, POO, DAO/Repository, JDBC con MySQL, SQL normalizado, CRUD, validaciones y pruebas.

**¿Por qué `Persona` es abstracta y no una interfaz?**
Porque comparte estado y comportamiento (RUT, nombres, email, `getNombreCompleto()`). Una interfaz no puede guardar estado; además, no existe una “persona” genérica en el dominio, solo socios y entrenadores.

**¿Dónde está el polimorfismo en ejecución?**
En `Membresia.calcularPrecioFinal()` y `getDuracionDias()`: la referencia es `Membresia`, pero el objeto real es `MembresiaMensual` o `MembresiaAnual`. También en `Persona.getRol()`.

**¿Por qué no guardas la duración ni el vencimiento en la base?**
Son datos derivados del tipo de plan y de la fecha de inicio. Guardarlos duplicaría información y podría crear inconsistencias; se calculan en Java.

**¿Diferencia entre DAO y Repository?**
El DAO sabe *cómo* persistir una entidad (SQL, `ResultSet`). El Repository ofrece operaciones de negocio y agrupa varios DAO; la consola solo conoce el Repository.

**¿Cómo evitas la inyección SQL?**
Todas las consultas usan `PreparedStatement` con parámetros `?`; nunca concateno datos del usuario en el SQL.

**¿Cómo se refleja el cambio de datos en la consola?**
Cada vez que se elige una opción de listado o ficha, la consola vuelve a consultar el repositorio, que lee MySQL. No hay una caché que pueda quedar desactualizada. Al reiniciar la aplicación, los datos siguen en la base.

**¿Usas transacciones?**
No para operaciones multi-paso: cada operación DAO usa autocommit. Es una limitación consciente; si tuviera que registrar un pago y actualizar la membresía en una sola unidad, usaría `setAutoCommit(false)`, `commit()` y `rollback()`.

**¿Por qué usas `double` para dinero?**
Por simplicidad y porque los montos de la demo son enteros en CLP. En producción usaría `BigDecimal` para evitar errores de redondeo. La base sí usa `DECIMAL(10,2)`.

**¿Qué mejorarías?**
Login y roles, pool de conexiones, transacciones, `BigDecimal`, paginación en SQL, borrado lógico, CRUD completo de asistencias desde la consola (el DAO ya lo tiene), exportación a PDF e interfaz gráfica si se requiere.

---

## 8. Plan B: fallas técnicas

| Problema | Causa probable | Solución rápida |
|---|---|---|
| MySQL no inicia en XAMPP | Puerto 3306 ocupado o servicio detenido | Detener el otro servicio o cambiar el puerto; actualizar `db.url` |
| `Unknown database 'gimnasio_db'` | Script no importado | Importar `database/gimnasio_db.sql` en phpMyAdmin |
| `Access denied for user 'root'` | Contraseña distinta | Actualizar `db.password` en `db.properties` |
| `Communications link failure` | MySQL detenido | Iniciar MySQL y reintentar |
| La app no inicia | JDK distinto o sin conexión | Verificar JDK 21 y MySQL activo; ejecutar `.\mvnw.cmd clean compile exec:java` o el JAR |
| Aparece “No se pudo conectar a MySQL” | Driver/base/datos incorrectos | Leer el detalle en pantalla; revisar `db.properties` y la importación del SQL |
| Acentos raros en Windows | Codificación de consola | Ejecutar `java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -jar ...` o `chcp 65001` |
| Maven no descarga dependencias | Sin internet | Usar `.\mvnw.cmd -o` si ya están en caché, o el Maven de NetBeans |
| NetBeans ejecuta otra acción | Acción Run sin configurar | Verificar `nbactions.xml` (debe ejecutar `process-classes` + `exec:exec` con `exec.executable=java`, `exec.classpathScope=runtime` y la clase `cl.gymflow.gimnasio.App`) o configurar `Project Properties > Actions > Run project` con esos mismos valores |
| Se corrompieron los datos | Ediciones de ensayo | Reimportar el SQL (borra y recrea la base) |
| No alcanza el tiempo | Demo muy larga | Aplicar la versión de 8 minutos del punto 4.8 |

**Respaldo recomendado:** antes de la defensa, guarda las salidas de `evidencias/consola/` y, si quieres, una copia de la salida de la consola de la demo. Si la base falla, muestras las evidencias y el código, y explicas el flujo.

---

## 9. Consejos para hablar y manejar nervios

- Habla a **140–160 palabras por minuto**; haz pausas después de cada idea.
- No leas el código línea por línea: señala el método y explica **qué problema resuelve**.
- Mira al docente, no solo a la pantalla.
- Si no sabes algo: “Ese caso no lo implementé; lo resolvería con **X** porque **Y**”. Nunca inventes.
- Si te corrigen: “Tienes razón, esa es una limitación; la mejoraría con **X**”. No discutas.
- Si te interrumpen: responde en 20 segundos y retoma con “Como decía…”.
- No digas “esto lo hice rápido” ni “esto lo copié”. Presenta las decisiones como propias y explícalas.
- Ten agua a mano y ve al baño antes.

---

## 10. Plan de ensayo (4 sesiones)

| Sesión | Duración | Actividad |
|---|---|---|
| 1 | 60 min | Leer esta guía y ejecutar la demo dos veces sin cronómetro |
| 2 | 45 min | Grabar la defensa completa, verla y anotar tres mejoras |
| 3 | 45 min | Responder 20 preguntas aleatorias del banco en voz alta |
| 4 | 20 min | Ensayo general con cronómetro y solo el cheatsheet |

**Checklist de ensayo:**

- [ ] La demo completa cabe en 10 minutos.
- [ ] Sé explicar los snippets sin leer.
- [ ] Sé decir los números: 5 tablas, 0 FXML, 38 pruebas, 3 ramas fusionadas y tags hasta `v2.0.0`.
- [ ] Sé explicar 3FN sin mirar apuntes.
- [ ] Sé diferenciar DAO, Repository y capa de consola.
- [ ] Sé explicar con honestidad por qué esta versión es de consola y no JavaFX/FXML/MVC.
- [ ] Sé qué responder si la base falla.
- [ ] No digo “no sé” sin ofrecer una alternativa.
- [ ] Termino con una frase de cierre, no con silencio.

---

## 11. Honestidad académica y modalidad

- La pauta **prohíbe el uso de IA**. Si te preguntan, responde con la verdad; esta guía no enseña a ocultarlo. La mejor protección es poder explicar y reproducir cada decisión del código.
- La modalidad individual debe estar **confirmada con el docente**. Si la pauta exigía pareja, no inventes un compañero ni un reparto de tareas.
- Si te preguntan “¿qué parte hiciste tú?”, responde con honestidad y demuestra dominio del conjunto. En una defensa individual se evalúa que puedas explicar todo.
- Si te preguntan por el cambio de JavaFX/MVC a consola, reconócelo como una decisión del equipo y explica qué se conservó y qué se reemplazó.

---

## 12. Checklist final antes de entrar

- [ ] App de consola abierta en el menú principal, con resumen y datos.
- [ ] phpMyAdmin abierto en `gimnasio_db`.
- [ ] IDE con los archivos clave en pestañas.
- [ ] Terminal en `GimnasioFT` por si piden ejecutar pruebas.
- [ ] Cheatsheet impreso o en el celular.
- [ ] Evidencias de respaldo disponibles (`evidencias/consola/`).
- [ ] Celular en silencio.
- [ ] Agua.
- [ ] Cronómetro visible.
- [ ] Frase de apertura y cierre memorizadas.
