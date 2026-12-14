# Guía de defensa - GymFlow (EFT DSY1102)

## 1. Preparación previa (5 minutos antes)

1. Abrir **XAMPP** e iniciar **MySQL**.
2. Abrir **phpMyAdmin** y verificar que existe `gimnasio_db` con datos.
   - Si no existe: importar `database/gimnasio_db.sql`.
3. Abrir el proyecto en **NetBeans** o una terminal en la carpeta `GimnasioFT`.
4. Verificar la conexión:

   ```bash
   mvnw.cmd "-Ddb.test=true" test
   ```

5. Ejecutar la aplicación:

   ```bash
   mvnw.cmd javafx:run
   ```

6. Tener abiertos en el IDE estos archivos para mostrar en la defensa:
   - `src/main/java/module-info.java`
   - `model/Persona.java`, `model/Socio.java`, `model/Membresia.java`, `model/MembresiaAnual.java`
   - `dao/GenericDAO.java`, `dao/impl/SocioDAOImpl.java`
   - `repository/GimnasioRepository.java`
   - `controller/SociosController.java`, `controller/SocioFormController.java`
   - `database/gimnasio_db.sql`
   - `docs/MER.md`

---

## 2. Guion de presentación (10–12 minutos)

### 2.1 Introducción (1 minuto)

> “GymFlow es un sistema de escritorio para administrar un gimnasio. Permite gestionar socios, membresías, pagos, entrenadores, asistencias y reportes. Está desarrollado en Java 21 con JavaFX y FXML, aplica MVC, DAO y Repository, y se conecta a MariaDB/MySQL de XAMPP.”

### 2.2 Arquitectura (2 minutos)

Mostrar el flujo:

```
FXML → Controlador → GimnasioRepository → DAO → JDBC → MariaDB
```

Explicar:

- **Vista FXML**: define la interfaz, usa `fx:id` y `onAction`.
- **Controlador**: captura eventos, valida, actualiza `ObservableList` y abre formularios modales.
- **Repository**: única clase que los controladores usan para acceder a datos.
- **DAO**: interfaces + implementaciones JDBC con `PreparedStatement` y `try-with-resources`.
- **Modelo**: `Persona` y `Membresia` son abstractas; las subclases aplican polimorfismo.

### 2.3 Base de datos (1 minuto)

Mostrar `database/gimnasio_db.sql` y `docs/MER.md`.

> “El modelo tiene cinco tablas: membresías, socios, entrenadores, pagos y asistencias. Está en 3FN: los datos del plan están solo en `membresias`, el socio referencia el plan con `id_membresia`, y la duración, el vencimiento y la edad se calculan en Java para evitar redundancia. Los pagos y asistencias se eliminan en cascada al borrar un socio.”

### 2.4 Demo funcional (5–6 minutos)

1. **Dashboard**: mostrar tarjetas y tablas de vencimientos y últimos pagos.
2. **Socios**:
   - Buscar por nombre o RUT con el filtro dinámico.
   - Crear un socio nuevo.
   - Intentar guardar con un RUT inválido (`12.345.678-9`) y mostrar el mensaje de validación.
   - Corregir el RUT y guardar.
   - Editar el socio creado.
   - Registrar una asistencia.
3. **Membresías**:
   - Mostrar tabla con precio base, duración, precio final y beneficios.
   - Editar un plan y observar la vista previa.
4. **Pagos**:
   - Registrar un pago para el socio creado.
   - Cambiar el estado a `PENDIENTE` y luego a `PAGADO`.
   - Filtrar por estado.
5. **Entrenadores**: crear o editar un entrenador.
6. **Reportes**:
   - Cambiar el selector de días (15/30/60) y mostrar cómo se recalculan los socios por vencer.
   - Mostrar ingresos agrupados por mes.
   - Exportar el reporte visible a CSV y comentar el formato (separador `;` y BOM UTF-8 para Excel).

### 2.5 Código clave (2 minutos)

Mostrar y explicar brevemente:

```java
// Polimorfismo: cada subclase define duración y precio
public abstract class Membresia {
    public abstract int getDuracionDias();
    public abstract double calcularPrecioFinal();
    public abstract double getPrecioMensualEquivalente();
}
```

```java
// PreparedStatement + try-with-resources
String sql = "SELECT ... FROM socios WHERE rut = ?";
try (Connection conexion = DatabaseConnection.getConnection();
     PreparedStatement sentencia = conexion.prepareStatement(sql)) {
    sentencia.setString(1, rut);
    try (ResultSet rs = sentencia.executeQuery()) {
        return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
    }
}
```

```java
// Filtro dinámico con ObservableList
FilteredList<Socio> filtrados = new FilteredList<>(datos, socio -> true);
txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
    filtrados.setPredicate(socio -> /* criterio */);
});
```

### 2.6 Cierre (30 segundos)

> “El proyecto cumple con MVC, DAO/Repository, herencia, polimorfismo, interfaces, excepciones, colecciones tipadas, CRUD completo, filtros dinámicos, reportes, conexión centralizada y consultas parametrizadas. Incluye pruebas unitarias, de integración y de carga de vistas, además de documentación del MER y una guía de instalación.”

---

## 3. Preguntas frecuentes del docente

### ¿Dónde se aplica herencia?

En `Persona` → `Socio` y `Entrenador`, y en `Membresia` → `MembresiaMensual` y `MembresiaAnual`. Las clases base son abstractas y definen métodos que las subclases implementan.

### ¿Dónde se aplica polimorfismo?

En `Membresia.calcularPrecioFinal()`, `getDuracionDias()`, `getPrecioMensualEquivalente()` y `getBeneficios()`. El repositorio y los controladores trabajan con `Membresia` sin conocer la subclase concreta. También en `Socio.getFechaVencimiento()`, que usa la duración del plan.

### ¿Por qué no guardar la duración o el vencimiento en la base de datos?

Porque se derivan del tipo de membresía y de la fecha de inicio. Almacenarlos duplicaría información y podría generar inconsistencias (violación de 3FN). Se calculan en Java.

### ¿Dónde está el patrón DAO?

En las interfaces `GenericDAO<T>` y sus derivadas (`SocioDAO`, `MembresiaDAO`, etc.), y en las implementaciones `*DAOImpl`, que contienen el SQL y el mapeo de `ResultSet`.

### ¿Dónde está el patrón Repository?

En `GimnasioRepository`, que encapsula los DAO y expone operaciones de negocio y reportes. Los controladores solo conocen el repositorio, nunca los DAO ni `Connection`.

### ¿Cómo se evita la inyección SQL?

Todas las consultas usan `PreparedStatement` con parámetros `?`; no se concatenan datos del usuario en el SQL.

### ¿Cómo se maneja la conexión?

`DatabaseConnection` lee `db.properties`, carga el driver y entrega conexiones nuevas. Cada DAO usa `try-with-resources` para cerrar conexión, sentencia y `ResultSet`.

### ¿Cómo funciona el filtro dinámico?

Cada controlador mantiene un `ObservableList` con todos los datos, un `FilteredList` con el predicado activo y un `SortedList` enlazado al comparador de la tabla. Al escribir en el `TextField`, se actualiza el predicado y se recalcula el conteo.

### ¿Cómo se transfieren datos a la vista secundaria?

El controlador principal abre el FXML del formulario, obtiene su controlador, le inyecta el repositorio y la entidad seleccionada (`setSocio`, `setMembresia`, etc.), y define un callback `onSaved` para refrescar la tabla al guardar.

### ¿Qué validaciones existen?

- RUT chileno con dígito verificador (módulo 11).
- Nombres y apellidos solo con letras y espacios.
- Email con formato válido.
- Teléfono con largo y caracteres permitidos.
- Fechas no futuras y fecha de nacimiento coherente.
- Montos positivos y con formato chileno.
- Unicidad de RUT en socios y entrenadores.

### ¿Qué excepciones personalizadas existen?

`ValidacionException` para errores de datos de entrada y `PersistenciaException` para errores de base de datos. Los controladores las capturan y muestran alertas amigables.

### ¿Cómo se generan los reportes?

`GimnasioRepository` obtiene las listas de los DAO y usa streams:

- `Collectors.groupingBy` para agrupar socios por membresía y pagos por `YearMonth`.
- `mapToDouble` + `sum` para totales.
- `filter` y `sorted` para socios por vencer.
- `Comparator` para ordenar resultados.

### ¿Por qué el proyecto es modular?

`module-info.java` declara `requires javafx.controls`, `javafx.fxml`, `java.sql` y el driver; además `opens` los paquetes de controladores/modelo/DTO para que FXML y JavaFX puedan acceder por reflexión.

### ¿Qué pasa si la base de datos no está disponible?

Los DAO lanzan `PersistenciaException`; los controladores muestran una alerta de error y la aplicación no se cierra. El dashboard y las tablas quedan vacías con un mensaje.

### ¿Cómo se puede cambiar la conexión a otro puerto o usuario?

Editando `src/main/resources/db.properties`. No hay credenciales codificadas en el código Java.

---

## 4. Comandos útiles durante la defensa

```bash
# Compilar y probar
mvnw.cmd clean test

# Prueba contra la base de datos
mvnw.cmd "-Ddb.test=true" test

# Prueba de carga de FXML
mvnw.cmd "-Djavafx.test=true" test

# Ejecutar
mvnw.cmd javafx:run

# Empaquetar
mvnw.cmd clean package
```

## 5. Problemas comunes y solución

| Problema | Causa probable | Solución |
|---|---|---|
| `Communications link failure` | MySQL detenido o puerto incorrecto | Iniciar MySQL en XAMPP y revisar `db.url`. |
| `Unknown database 'gimnasio_db'` | Script no importado | Importar `database/gimnasio_db.sql`. |
| `Access denied for user 'root'` | Contraseña distinta | Actualizar `db.password` en `db.properties`. |
| `JavaFX runtime components are missing` | Ejecución con `java -jar` sin módulos | Usar `mvnw.cmd javafx:run` o configurar el módulo en NetBeans. |
| La tabla no muestra datos | BD vacía o error de conexión | Revisar la alerta mostrada y volver a importar el script. |
| El RUT de prueba no valida | Se editó el script con un DV incorrecto | Usar los RUT del script o calcular el DV correctamente. |
