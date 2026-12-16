# Guía de defensa oral — GymFlow (EFT DSY1102)

> Documento maestro para preparar y ejecutar la defensa de 15 minutos.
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

---

## 1. Antes de la defensa: checklist de 10 minutos

### 1.1 Entorno

- [ ] XAMPP abierto y **MySQL/MariaDB en verde**.
- [ ] phpMyAdmin abierto en `http://localhost/phpmyadmin` con `gimnasio_db` visible.
- [ ] Terminal o NetBeans abierto en la carpeta `GimnasioFT`.
- [ ] Aplicación ejecutándose con `mvnw.cmd javafx:run`.
- [ ] Notificaciones de Windows y del celular silenciadas.
- [ ] Pantalla en 1280×800, escala 100 %, letra del IDE grande (14–16 px).
- [ ] Navegador sin pestañas ajenas; escritorio limpio.

### 1.2 Archivos abiertos en el IDE (en este orden)

1. `src/main/java/module-info.java`
2. `model/Persona.java` y `model/Socio.java`
3. `model/Membresia.java` y `model/MembresiaAnual.java`
4. `dao/GenericDAO.java` y `dao/impl/SocioDAOImpl.java`
5. `repository/GimnasioRepository.java`
6. `controller/SociosController.java` y `controller/SocioFormController.java`
7. `database/gimnasio_db.sql`
8. `docs/MER.md`

### 1.3 Datos preparados para la demo

| Dato | Valor |
|---|---|
| RUT inválido para mostrar el error | `12.345.678-9` |
| RUT válido para crear el socio | `11.111.111-1` |
| Nombre / apellidos | `Alumno Defensa` / `Prueba Final` |
| Email / teléfono | `defensa@gymflow.cl` / `+56 9 1111 1111` |
| Fecha de nacimiento | `01-01-2000` |
| Membresía | `Plan Full` |
| Fecha de inicio | hoy |
| Pago | `$34.990`, tarjeta, estado `Pagado` |

> Si el RUT `11.111.111-1` ya existe porque ensayaste antes, borra ese socio o usa `22.222.222-2`.

### 1.4 Regla de oro

Si algo falla, **no te disculpes tres veces ni reinicies todo**. Di: “Voy a mostrar el mismo flujo con el respaldo que tengo preparado”, y usa phpMyAdmin, las capturas o el código. La calma vale más que la demo perfecta.

---

## 2. Estructura de la defensa (15 minutos)

| Tiempo | Bloque | Objetivo | Qué mostrar |
|---|---|---|---|
| 0:00–1:00 | Apertura | Contexto y alcance | App abierta en el dashboard |
| 1:00–3:00 | Arquitectura y POO | MVC, capas, herencia, polimorfismo | Paquetes y diagrama de clases |
| 3:00–4:30 | Base de datos | Modelo, 3FN, integridad | `gimnasio_db.sql` y `MER.md` |
| 4:30–10:30 | Demo funcional | CRUD, filtros, validación, reportes | Socios, membresías, pagos, reportes |
| 10:30–13:30 | Código clave | DAO, Repository, `PreparedStatement`, `ObservableList` | 4 archivos del IDE |
| 13:30–15:00 | Pruebas, Git y cierre | Calidad y entrega | Terminal y `.git` |

> El docente puede interrumpir. Este orden es una ruta, no una camisa de fuerza. Si te apura, salta a la versión de 8 minutos del punto 4.7.

---

## 3. Guion palabra por palabra

### 3.1 Apertura (0:00–1:00)

> “Buenos días. Soy **[tu nombre]** y voy a presentar **GymFlow**, un sistema de escritorio para administrar un gimnasio. Resuelve el problema de llevar socios, membresías, pagos, entrenadores y asistencias en planillas separadas: aquí todo queda centralizado en una base de datos relacional.
>
> Está desarrollado en **Java 21 con JavaFX y FXML**, aplica **MVC**, los patrones **DAO y Repository**, y se conecta a **MariaDB/MySQL de XAMPP** mediante JDBC con consultas parametrizadas.
>
> La aplicación permite crear, editar, eliminar y buscar registros, validar datos como el RUT chileno, registrar asistencias y generar reportes de ingresos y vencimientos.”

**No empieces mostrando código.** Empieza mostrando el dashboard y el problema que resuelve.

### 3.2 Arquitectura y POO (1:00–3:00)

> “La arquitectura sigue el flujo **vista → controlador → repositorio → DAO → JDBC → base de datos**.
>
> La **vista** son 11 archivos FXML con `fx:id` y `onAction`. El **controlador** captura eventos, valida, actualiza la tabla y abre formularios modales. El **repositorio** es la única puerta que tienen los controladores hacia los datos y recibe los DAO por constructor; una **factory** los compone al arrancar. Los **DAO** contienen el SQL y el mapeo del `ResultSet`. Ningún controlador escribe SQL ni abre conexiones.”

Señala en el IDE:

- `model/`: `Persona` y `Membresia` son **abstractas**; `Socio` y `Entrenador` heredan de `Persona`; `MembresiaMensual` y `MembresiaAnual` heredan de `Membresia`.
- `dao/`: `GenericDAO<T>` define el contrato CRUD; `SocioDAOImpl` lo implementa con JDBC.
- `repository/`: `GimnasioRepository` recibe los cinco DAO por constructor; `RepositoryFactory` es el único punto que crea las implementaciones.
- `controller/`: `MainController` navega; `SociosController` filtra y abre el formulario.

> “El polimorfismo se ve cuando el repositorio y los controladores trabajan con una referencia `Membresia` sin saber si es mensual o anual. Al llamar `calcularPrecioFinal()`, Java ejecuta la versión de la subclase. Lo mismo pasa con `Persona.getRol()` en `Socio` y `Entrenador`.”

### 3.3 Base de datos y MER (3:00–4:30)

> “El modelo tiene **cinco tablas**: `membresias`, `socios`, `entrenadores`, `pagos` y `asistencias`. Está en **tercera forma normal**.
>
> Los datos del plan viven solo en `membresias`; el socio referencia el plan con `id_membresia`. La duración, el vencimiento y la edad se calculan en Java porque son datos derivados: guardarlos duplicaría información y podría generar inconsistencias.
>
> Los pagos y asistencias referencian al socio con clave foránea. Si se elimina un socio, sus pagos y asistencias se eliminan en cascada; si se intenta eliminar una membresía con socios asociados, la base lo impide con `ON DELETE RESTRICT`. Además hay `UNIQUE` en RUT, `CHECK` en estados, tipos y montos, e índices para las búsquedas y reportes.”

Muestra `docs/MER.md` y, si está abierto, phpMyAdmin con las tablas.

### 3.4 Demo funcional (4:30–10:30)

> “Ahora voy a recorrer el flujo completo: primero el panel, luego el CRUD de socios con validación, después membresías y pagos, y termino con reportes.”

Sigue el detalle del punto 4. Mientras haces clic, narra lo que estás demostrando; no hagas clics en silencio.

### 3.5 Código clave (10:30–13:30)

> “Voy a mostrar cinco puntos concretos: polimorfismo, sobrecarga, acceso a datos, repositorio y filtro dinámico.”

1. **`Membresia` + `MembresiaAnual`** (30 s): métodos abstractos y sobrescritura.
2. **`Validador.validarRango`** (30 s): dos firmas con el mismo nombre, `int` para la edad y `double` para el precio; el compilador elige.
3. **`SocioDAOImpl`** (40 s): `PreparedStatement`, `try-with-resources`, claves generadas.
4. **`GimnasioRepository` + `RepositoryFactory`** (40 s): interfaces DAO, inyección por constructor, composición y reportes con streams.
5. **`SociosController`** (40 s): `ObservableList`, `FilteredList`, `SortedList`, listener y formulario modal.

Cierra con:

> “La idea es que cada capa tenga una responsabilidad: la vista no valida reglas de negocio, el controlador no escribe SQL y el DAO no decide la interfaz.”

### 3.6 Pruebas, Git y cierre (13:30–15:00)

> “El proyecto incluye **37 pruebas**: 22 de validaciones, 4 del modelo de membresías, 6 del escape de CSV, 3 del repositorio con DAOs en memoria, una de integración contra la base real y una que carga los 11 FXML con sus controladores.
>
> El repositorio público tiene **24 commits**, dos ramas de funcionalidad (`feature/exportar-reportes` y `feature/inyeccion-dao`) fusionadas con `merge --no-ff`, y los tags `v1.0.0`, `v1.1.0`, `v1.1.1` y `v1.2.0`. El ZIP incluye la carpeta `.git`, el script SQL y la documentación, sin la carpeta `target`.
>
> Como cierre: GymFlow cumple MVC, DAO/Repository, herencia, polimorfismo, interfaces, excepciones, colecciones tipadas, CRUD, filtros dinámicos, reportes y consultas parametrizadas. Quedo atento a sus preguntas.”

---

## 4. Demo paso a paso

### 4.1 Dashboard (30–45 s)

**Acción:** abre la app y quédate en el panel.

**Qué decir:**

> “Este es el panel de control. Las cuatro tarjetas se calculan en vivo desde la base: socios registrados, socios activos, ingresos del mes y membresías por vencer en 30 días. Abajo están los próximos vencimientos y los últimos pagos.”

**No expliques cada número**; di que se obtienen con streams y que el dashboard no tiene datos hardcodeados.

### 4.2 Socios (3–4 min)

1. **Filtro dinámico:** escribe `juan` en el buscador.
   > “El filtro es en tiempo real: recorre RUT, nombre, email, teléfono, membresía y estado. No vuelve a consultar la base; filtra la colección en memoria con `FilteredList`.”
2. Borra el filtro.
3. **Nuevo socio:** clic en “Nuevo socio”.
4. Escribe el RUT inválido `12.345.678-9` y completa el resto.
5. Clic en “Guardar”.
   > “El formulario valida el RUT chileno con módulo 11 antes de llegar a la base. El mensaje aparece en el formulario, no en un modal, para que el usuario corrija sin perder lo escrito.”
6. Corrige el RUT a `11.111.111-1` y guarda.
   > “Al guardar, el formulario llama al repositorio, este al DAO, el DAO hace el `INSERT` con `PreparedStatement` y devuelve el ID generado. El callback `onSaved` refresca la tabla.”
7. **Asistencia:** selecciona el socio creado y pulsa “Registrar asistencia”.
   > “Solo permite registrar asistencia a socios activos. La fecha y la hora se toman del sistema y se insertan en `asistencias`.”
8. **Editar:** doble clic sobre el socio, cambia el teléfono y guarda.
   > “El mismo formulario sirve para crear y editar; recibe la entidad y precarga los campos.”
9. **Eliminar:** no lo ejecutes si necesitas el socio para el pago. Puedes señalar el botón:
   > “Eliminar pide confirmación y advierte que también se borran sus pagos y asistencias por la cascada de la base.”

### 4.3 Membresías (1–2 min)

1. Abre “Membresías”.
2. Ubica **Plan Anual Premium** y muestra la fila.
   > “El precio base es $29.990. El precio final no está guardado: se calcula como base × 12 meses × 0,9. Por eso el plan anual muestra $323.892.”
3. Clic en “Editar”, cambia el precio base a `31990`.
   > “La vista previa usa polimorfismo: la fábrica crea una `MembresiaAnual` temporal y llama a `calcularPrecioFinal()` y `getPrecioMensualEquivalente()`.”
4. Muestra la vista previa: duración 365 días, precio final $345.492, equivalente mensual $28.791.
5. **Cancela** para no alterar los datos de la demo.
   > “Cancelo para mantener los datos originales; el cálculo ya quedó demostrado.”

### 4.4 Pagos (1–2 min)

1. Abre “Pagos” y clic en “Nuevo pago”.
2. Selecciona **Alumno Defensa**.
   > “Al elegir el socio, el formulario propone automáticamente el precio final de su membresía.”
3. Verifica monto `34990`, método `Tarjeta`, estado `Pagado`, fecha hoy. Guarda.
4. Filtra por `Alumno` o por estado `Pagado`.
   > “El filtro también es dinámico y cubre socio, RUT, método y estado.”
5. Si sobra tiempo: edita el pago, cámbialo a `Pendiente` y muestra cómo desaparece del filtro `Pagado`; luego vuelve a `Pagado`.
   > “El estado afecta los ingresos del dashboard y los reportes, porque solo se suman los pagos pagados.”

### 4.5 Entrenadores (30–45 s)

1. Abre “Entrenadores”.
2. Filtra `yoga`.
3. Abre el formulario de edición, muestra los campos y cancela.
   > “Entrenadores comparte la misma estructura: tabla, filtro, formulario modal y validación de RUT único. No lo guardo para no alargar la demo.”

### 4.6 Reportes y CSV (1–2 min)

1. Abre “Reportes”.
2. Cambia el selector de días: 15 → 30 → 60.
   > “El reporte de vencimientos se recalcula con la fecha de hoy y la duración polimórfica de cada plan.”
3. Pestaña “Ingresos por mes”.
   > “Agrupa los pagos pagados por `YearMonth` con `Collectors.groupingBy` y suma con `mapToDouble`.”
4. Pestaña “Asistencias”: muestra la asistencia recién registrada.
5. Clic en **“Exportar CSV”**, guarda en el escritorio y abre el archivo.
   > “Exporta la tabla visible con separador punto y coma y BOM UTF-8 para que Excel reconozca los acentos. El escape de comillas y saltos de línea está cubierto por pruebas.”

### 4.7 Versión corta de 8 minutos

Si el tiempo se acorta, prioriza:

1. Dashboard (30 s).
2. Socios: filtro + RUT inválido + alta (3 min).
3. Reportes: cambio de días + CSV (1 min).
4. Código: polimorfismo + DAO (2 min).
5. Cierre (30 s).

Deja fuera membresías, pagos y entrenadores; menciónalos como “el mismo patrón se repite”.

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

**Archivo:** `repository/GimnasioRepository.java`.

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

### 5.5 MVC, `ObservableList` y filtro

**Archivos:** `controller/MainController.java`, `controller/SociosController.java`.

```java
private final ObservableList<Socio> datos = FXCollections.observableArrayList();
private final FilteredList<Socio> filtrados = new FilteredList<>(datos, socio -> true);
private final SortedList<Socio> ordenados = new SortedList<>(filtrados);

ordenados.comparatorProperty().bind(tblSocios.comparatorProperty());
tblSocios.setItems(ordenados);
txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro(nuevo));
```

**Qué decir:** “`ObservableList` notifica cambios a la tabla. `FilteredList` aplica el predicado del buscador y `SortedList` permite ordenar por columna sin perder el filtro. El listener actualiza el predicado en cada tecla; no se consulta la base de nuevo.”

### 5.6 Conexión centralizada y modularidad

**Archivos:** `database/DatabaseConnection.java`, `resources/db.properties`, `module-info.java`.

**Qué decir:** “`DatabaseConnection` lee `db.properties`, carga el driver y entrega conexiones nuevas. Los DAO las cierran con `try-with-resources`. `module-info.java` declara los módulos de JavaFX, JDBC y MariaDB, y abre los paquetes de controladores y modelo para que FXML pueda acceder por reflexión.”

### 5.7 SQL normalizado

**Archivo:** `database/gimnasio_db.sql`.

**Qué decir:** “Cada tabla tiene PK. Las FK conectan socio con membresía, pagos y asistencias. Los `CHECK` limitan estados y montos. Los índices aceleran búsquedas por apellido, pagos por fecha/estado y asistencias por fecha. La duración y el vencimiento no se guardan porque se derivan del plan y de la fecha de inicio.”

### 5.8 Sobrecarga de métodos

**Archivos:** `util/Validador.java`; usos en `SocioFormController` y `MembresiaFormController`.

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
| IE 1.2.1 Sobrecarga de métodos | `Validador`, `SocioFormController`, `MembresiaFormController` | “Dos métodos con el mismo nombre y distinta firma: `validarRango(int...)` para la edad y `validarRango(double...)` para el precio; el compilador elige.” |
| Control de flujo | `MembresiaFactory`, `Validador`, reportes | “Uso `switch` exhaustivo, ciclos y métodos con parámetros y retorno.” |
| IE 1.3.1 Encapsulamiento | `Persona`, `Membresia` | “Atributos privados, constructores y getters/setters.” |
| IE 1.5.1 Polimorfismo y excepciones | `MembresiaAnual`, `exception/` | “Sobrescribo con comportamiento distinto, uso colecciones de subtipos y excepciones propias.” |
| IE 1.6.1 Colecciones tipadas | `GimnasioRepository`, controladores | “`List`, `Map`, `Optional`, `ObservableList` con su API.” |
| IE 2.1.1 JavaFX y módulos | `pom.xml`, `module-info.java`, `App` | “JavaFX 21, FXML y módulo con `requires`/`opens`.” |
| IE 2.2.1 FXML y `@FXML` | `resources/fxml/` | “Cada vista tiene `fx:controller`, `fx:id` y atributos `@FXML`.” |
| IE 2.3.1 `initialize` y eventos | controladores | “`initialize()` configura tablas y listeners; los eventos actualizan el estado.” |
| IE 2.5.1 Tabla y filtro | `SociosController` | “`TableView` con `ObservableList` y `FilteredList` en tiempo real.” |
| IE 2.6.1 Vista secundaria y validación | formularios | “Modal con transferencia de datos, validación y mensajes descriptivos.” |
| IE 2.7.1 DAO/Repository | `dao/`, `repository/` | “Interfaz DAO, implementación JDBC y Repository como fachada.” |
| IE 2.8.1 Flujo completo | demo | “Vista → controlador → repositorio → DAO → BD → vista.” |
| IE 3.1.1 Driver JDBC | `pom.xml` | “Dependencia de MariaDB Connector/J.” |
| IE 3.2.1 SQL normalizado | `gimnasio_db.sql`, `MER.md` | “PK, FK, CHECK, índices y 3FN.” |
| IE 3.2.2 Conexión centralizada | `DatabaseConnection` | “Un solo punto de conexión y cierre de recursos.” |
| IE 3.3.1 CRUD parametrizado | DAO | “`PreparedStatement`, mapeo de `ResultSet` y filas afectadas.” |
| IE 3.4.1 DAO concreto / Repository | `GimnasioRepository` | “El repositorio depende de las interfaces, no de las implementaciones.” |
| IE 3.6.1 Git | terminal | “24 commits, dos ramas fusionadas, `.gitignore`, tags y repositorio público.” |

---

## 7. Preguntas clave (respuestas cortas)

> El banco completo con 60 preguntas está en [PREGUNTAS-DEFENSA.md](PREGUNTAS-DEFENSA.md).

**¿Por qué `Persona` es abstracta y no una interfaz?**
Porque comparte estado y comportamiento (RUT, nombres, email, `getNombreCompleto()`). Una interfaz no puede guardar estado; además, no existe una “persona” genérica en el dominio, solo socios y entrenadores.

**¿Dónde está el polimorfismo en ejecución?**
En `Membresia.calcularPrecioFinal()` y `getDuracionDias()`: la referencia es `Membresia`, pero el objeto real es `MembresiaMensual` o `MembresiaAnual`. También en `Persona.getRol()`.

**¿Por qué no guardas la duración ni el vencimiento en la base?**
Son datos derivados del tipo de plan y de la fecha de inicio. Guardarlos duplicaría información y podría crear inconsistencias; se calculan en Java.

**¿Diferencia entre DAO y Repository?**
El DAO sabe *cómo* persistir una entidad (SQL, `ResultSet`). El Repository ofrece operaciones de negocio y agrupa varios DAO; los controladores solo conocen el Repository.

**¿Cómo evitas la inyección SQL?**
Todas las consultas usan `PreparedStatement` con parámetros `?`; nunca concateno datos del usuario en el SQL.

**¿Diferencia entre `ObservableList`, `FilteredList` y `SortedList`?**
`ObservableList` es la fuente de datos y notifica cambios; `FilteredList` es una vista filtrada por un predicado; `SortedList` es una vista ordenada. La tabla usa la `SortedList`.

**¿Cómo pasas datos a la vista secundaria?**
El controlador principal carga el FXML, obtiene el controlador con `loader.getController()`, le inyecta el repositorio y la entidad (`setSocio`, `setPago`, etc.) y registra un callback `onSaved` para refrescar la tabla.

**¿Usas transacciones?**
No para operaciones multi-paso: cada operación DAO usa autocommit. Es una limitación consciente; si tuviera que registrar un pago y actualizar la membresía en una sola unidad, usaría `setAutoCommit(false)`, `commit()` y `rollback()`.

**¿Por qué usas `double` para dinero?**
Por simplicidad y porque los montos de la demo son enteros en CLP. En producción usaría `BigDecimal` para evitar errores de redondeo. La base sí usa `DECIMAL(10,2)`.

**¿Qué mejorarías?**
Login y roles, pool de conexiones, transacciones, `BigDecimal`, paginación, borrado lógico, CRUD completo de asistencias, exportación a PDF y más pruebas de controladores.

---

## 8. Plan B: fallas técnicas

| Problema | Causa probable | Solución rápida |
|---|---|---|
| MySQL no inicia en XAMPP | Puerto 3306 ocupado o servicio detenido | Detener el otro servicio o cambiar el puerto; actualizar `db.url` |
| `Unknown database 'gimnasio_db'` | Script no importado | Importar `database/gimnasio_db.sql` en phpMyAdmin |
| `Access denied for user 'root'` | Contraseña distinta | Actualizar `db.password` en `db.properties` |
| `Communications link failure` | MySQL detenido | Iniciar MySQL y reintentar |
| La app no abre | Falta JavaFX o JDK incorrecto | Usar `mvnw.cmd javafx:run` con JDK 21; no `java -jar` |
| Maven no descarga dependencias | Sin internet | Usar `mvnw.cmd -o` si ya están en caché, o el Maven de NetBeans |
| El proyecto no compila en el PC de la defensa | JDK distinto | Configurar JDK 21 en NetBeans o `JAVA_HOME` |
| NetBeans ejecuta `exec:exec` y la app no abre | Acción Run sin configurar | Verificar `nbactions.xml` o `Project Properties > Actions > Run project` = `javafx:run` |
| La demo se ve cortada | Resolución baja | Usar 1280×800 o reducir la escala de Windows |
| Se corrompieron los datos | Ediciones de ensayo | Reimportar el SQL (borra y recrea la base) |
| No alcanza el tiempo | Demo muy larga | Aplicar la versión de 8 minutos del punto 4.7 |

**Respaldo recomendado:** antes de la defensa, toma capturas del dashboard, socios, reportes y formularios. Si la base falla, muestras las capturas y el código, y explicas el flujo.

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
- [ ] Sé explicar los 4 snippets sin leer.
- [ ] Sé decir los números: 5 tablas, 11 FXML, 37 pruebas, 24 commits y 2 ramas fusionadas.
- [ ] Sé explicar 3FN sin mirar apuntes.
- [ ] Sé diferenciar DAO, Repository y controlador.
- [ ] Sé qué responder si la base falla.
- [ ] No digo “no sé” sin ofrecer una alternativa.
- [ ] Termino con una frase de cierre, no con silencio.

---

## 11. Honestidad académica y modalidad

- La pauta **prohíbe el uso de IA**. Si te preguntan, responde con la verdad; esta guía no enseña a ocultarlo. La mejor protección es poder explicar y reproducir cada decisión del código.
- La modalidad individual debe estar **confirmada con el docente**. Si la pauta exigía pareja, no inventes un compañero ni un reparto de tareas.
- Si te preguntan “¿qué parte hiciste tú?”, responde con honestidad y demuestra dominio del conjunto. En una defensa individual se evalúa que puedas explicar todo.

---

## 12. Checklist final antes de entrar

- [ ] App abierta en el dashboard, con datos.
- [ ] phpMyAdmin abierto en `gimnasio_db`.
- [ ] IDE con los 8 archivos clave en pestañas.
- [ ] Terminal en `GimnasioFT` por si piden ejecutar pruebas.
- [ ] Cheatsheet impreso o en el celular.
- [ ] Capturas de respaldo en el escritorio.
- [ ] Celular en silencio.
- [ ] Agua.
- [ ] Cronómetro visible.
- [ ] Frase de apertura y cierre memorizadas.
