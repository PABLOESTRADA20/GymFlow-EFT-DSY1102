# GymFlow - Sistema de Gestión de Gimnasio (consola + MySQL)

Aplicación de **consola** desarrollada en **Java 21** para la Evaluación Final Transversal de **DSY1102**. Implementa los patrones **DAO / Repository**, conexión centralizada a **MySQL (XAMPP)** mediante **MySQL Connector/J** y una interfaz de menús en español basada en `Scanner`.

> **Alcance de la versión 2.0.0:** se reemplazó la interfaz JavaFX/FXML/MVC y el driver de MariaDB por una aplicación de consola con MySQL Connector/J, según lo solicitado. Se conservan el modelo de dominio, la herencia, el polimorfismo, los DAO JDBC, el repositorio, las validaciones, los reportes y la persistencia real en la base de datos.
>
> Caso de negocio: administración de un gimnasio (socios, membresías, pagos, entrenadores, asistencias y reportes).

---

## 1. Funcionalidades

- **Menú principal de consola** con resumen en vivo desde MySQL: socios registrados y activos, pagos, asistencias e ingresos del mes.
- **Socios**: listar, buscar por RUT, agregar, editar, eliminar y ver la ficha completa (datos, pagos y asistencias). Desde la ficha o el menú de socios se puede **registrar una asistencia** o **agregar un pago** al socio.
- **Membresías**: listar, agregar, editar y eliminar planes mensuales y anuales; cálculo polimórfico de duración, precio final, precio mensual equivalente y beneficios.
- **Pagos**: listar, filtrar por texto (socio, RUT, método o estado), agregar a un socio, editar, eliminar y ver los pagos de un socio.
- **Asistencias**: listar todas, listar las de un socio y registrar una asistencia (solo para socios activos).
- **Entrenadores**: listar, buscar por RUT, agregar, editar y eliminar.
- **Reportes**:
  - Socios agrupados por membresía e ingreso mensual estimado.
  - Ingresos agrupados por mes y total histórico recaudado.
  - Socios con membresía por vencer (días configurables, por defecto 30).
  - Historial de asistencias.
  - Exportación de cualquiera de los cuatro reportes a **CSV** compatible con Excel (separador `;` y BOM UTF-8).
- **Validaciones** de RUT chileno (módulo 11), email, teléfono, nombres, fechas y montos, con reintentos en consola.
- **Manejo de errores** con excepciones personalizadas (`ValidacionException`, `PersistenciaException`) y mensajes `[Validación]` / `[Base de datos]` en consola.
- **Persistencia real**: cada alta, edición, eliminación, pago y asistencia se guarda en MySQL y se mantiene al cerrar y volver a abrir la aplicación.

---

## 2. Stack tecnológico

| Elemento | Versión / herramienta |
|---|---|
| Lenguaje | Java 21 |
| Interfaz | Consola (menús con `Scanner`) |
| Build | Maven 3.9+ (incluye Maven Wrapper) |
| Base de datos | MySQL de XAMPP (`localhost:3306`, base `gimnasio_db`) |
| Driver JDBC | MySQL Connector/J 8.4.0 (`com.mysql:mysql-connector-j`) |
| Pruebas | JUnit 5 |
| IDE sugerido | Apache NetBeans (proyecto Maven) |

No se utilizan JavaFX, FXML, CSS ni controladores MVC.

---

## 3. Requisitos previos

1. **JDK 21** instalado (`java -version`).
2. **XAMPP** con el módulo **MySQL** iniciado desde el Panel de Control.
3. **NetBeans** (opcional, para abrir el proyecto) o usar Maven desde consola.
4. El proyecto incluye **Maven Wrapper**, por lo que no es obligatorio instalar Maven. La primera compilación descarga MySQL Connector/J y JUnit 5 si no están en la caché local.

---

## 4. Configuración de la base de datos

### 4.1 Crear la base de datos

1. Abre **XAMPP** e inicia el módulo **MySQL**.
2. Entra a **phpMyAdmin** (`http://localhost/phpmyadmin`).
3. Ve a la pestaña **Importar**, selecciona el archivo:

   ```
   database/gimnasio_db.sql
   ```

4. Ejecuta la importación. El script crea la base `gimnasio_db`, las tablas, restricciones, índices y datos de prueba.

También puedes importarlo por consola:

```bash
mysql -u root < database/gimnasio_db.sql
```

> En una instalación estándar de XAMPP el usuario es `root` y la contraseña está vacía.

### 4.2 Configurar la conexión

Edita `src/main/resources/db.properties` si tu instalación usa otro puerto, usuario o contraseña:

```properties
# Configuracion de conexion a MySQL (XAMPP)
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/gimnasio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=
```

La clase `DatabaseConnection` lee este archivo, carga el driver MySQL y centraliza la obtención de conexiones. Al iniciar, `App` ejecuta `DatabaseConnection.probarConexion()` y, si falla, muestra un mensaje claro con las instrucciones de configuración.

> Si tu MySQL usa otro puerto (por ejemplo, `3308`), cambia la URL a `jdbc:mysql://localhost:3308/gimnasio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`. El puerto por defecto de XAMPP es `3306`.

---

## 5. Ejecución

### 5.1 Desde NetBeans

1. `File > Open Project...` y selecciona la carpeta `GimnasioFT`.
2. NetBeans detecta el `pom.xml` como proyecto Maven.
3. Verifica que el JDK del proyecto sea **21**.
4. Ejecuta con **Run Project (F6)**. El archivo `nbactions.xml` incluido configura esa acción para ejecutar `process-classes` y `exec:exec` con una JVM hija (`java ... cl.gymflow.gimnasio.App`) en UTF-8.
5. La aplicación se muestra en la pestaña **Output** de NetBeans. Haz clic en esa pestaña, escribe el número de la opción y presiona Enter (por ejemplo `0` para salir).

### 5.2 Desde consola (Maven Wrapper)

```bash
# Windows
mvnw.cmd clean compile exec:java

# Linux / macOS
./mvnw clean compile exec:java
```

Si tienes Maven instalado también puedes usar:

```bash
mvn clean compile exec:java
```

La aplicación muestra el menú principal. Escribe el número de la opción y presiona Enter. Para salir elige `0` en el menú principal (o `0` en un submenú para volver). Si la entrada estándar se cierra (por ejemplo, con entrada redirigida), la aplicación termina de forma limpia.

### 5.3 Generar y ejecutar el JAR

```bash
mvnw.cmd clean package
java -jar target/gimnasio-ft-2.0.0.jar
```

El plugin `maven-shade-plugin` empaqueta las dependencias (incluido MySQL Connector/J) en `target/gimnasio-ft-2.0.0.jar`. En Windows, si los acentos no se ven bien, usa:

```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -jar target/gimnasio-ft-2.0.0.jar
```

### 5.4 Recorrido rápido del menú

- **1. Socios**: listar/buscar/agregar/editar/eliminar, ver ficha (pagos y asistencias), registrar asistencia y agregar pago.
- **2. Membresías**: CRUD de planes.
- **3. Pagos**: listar, filtrar, agregar, editar, eliminar y ver pagos de un socio.
- **4. Asistencias**: listar todas, listar por socio y registrar.
- **5. Entrenadores**: CRUD de entrenadores.
- **6. Reportes**: reportes por membresía, ingresos por mes, vencimientos, asistencias y exportación CSV.

---

## 6. Pruebas

```bash
# Pruebas unitarias (sin base de datos)
mvnw.cmd clean test
```

Pruebas de integración opcionales (requieren la base creada y MySQL activo):

```bash
mvnw.cmd "-Ddb.test=true" test
```

En PowerShell los parámetros `-D` deben ir entre comillas para que no se interpreten como propiedades del shell.

La suite suma **38 pruebas**: **36 unitarias** y **2 de integración opcionales**.

| Prueba | Tipo | Cantidad | Qué cubre |
|---|---|---|---|
| `ValidadorTest` | Unitaria | 22 | RUT, email, teléfono, nombres, fechas y montos. |
| `MembresiaTest` | Unitaria | 4 | Duración, precio final y equivalente mensual con polimorfismo. |
| `CsvUtilTest` | Unitaria | 7 | Escape de campos y escritura de CSV con BOM UTF-8. |
| `GimnasioRepositoryInyeccionTest` | Unitaria | 3 | Repositorio con DAOs en memoria (sin base de datos). |
| `RepositorySmokeTest` | Integración (`-Ddb.test=true`) | 1 | Lectura de datos y reportes contra MySQL real. |
| `PersistenciaDatosIntegracionTest` | Integración (`-Ddb.test=true`) | 1 | Inserta socio, pago y asistencia; crea un repositorio nuevo y verifica que siguen en MySQL; luego limpia los datos. |

### Evidencia de persistencia

La carpeta `evidencias/consola/` contiene la salida real del recorrido de verificación:

1. `01-agregar-socio-pago-asistencia.txt`: alta del socio `20.000.000-5` (Demo Persistencia), registro de asistencia y de pago en MySQL.
2. `02-reinicio-verificacion.txt`: nueva ejecución del JAR (nuevo proceso) consultando la ficha del socio y confirmando que el socio, el pago y la asistencia siguen ahí.
3. `03-consulta-mysql.txt`: consulta directa con `mysql.exe` a las tablas `socios`, `pagos` y `asistencias`.
4. `04-eliminar-demo.txt`: eliminación del socio de prueba y verificación de que los conteos vuelven a los datos originales (10 socios, 15 pagos, 12 asistencias).

---

## 7. Estructura del proyecto

```
GimnasioFT/
├── database/
│   └── gimnasio_db.sql              Script de creación, restricciones y datos de prueba
├── docs/
│   ├── MER.md                       Modelo Entidad-Relación y normalización
│   ├── DIAGRAMA-CLASES.md           Diagrama de clases
│   ├── MIGRACION-ARCHIVO-BD.md      Comparación archivo → base de datos
│   ├── CHECKLIST.md                 Trazabilidad con la pauta de evaluación
│   ├── GUIA-DEFENSA.md              Guion completo de la defensa oral
│   ├── PREGUNTAS-DEFENSA.md         Banco de 60 preguntas y respuestas
│   └── CHEATSHEET-DEFENSA.md        Resumen de una página para imprimir
├── evidencias/
│   └── consola/                     Salidas reales de la verificación de persistencia
├── src/main/java/cl/gymflow/gimnasio/
│   ├── App.java                     Punto de entrada (verifica conexión e inicia consola)
│   ├── consola/                     Menú de consola y lector con reintentos
│   ├── dao/                         Interfaces DAO
│   │   └── impl/                    Implementaciones JDBC con PreparedStatement
│   ├── database/                    Conexión centralizada (DatabaseConnection)
│   ├── dto/                         DTO de reportes
│   ├── exception/                   Excepciones personalizadas
│   ├── model/                       Entidades, herencia, polimorfismo y enums
│   ├── repository/                  GimnasioRepository + RepositoryFactory
│   └── util/                        Formatos, validaciones, fechas y CSV
├── src/main/resources/
│   └── db.properties                Configuración JDBC (MySQL)
├── src/test/java/cl/gymflow/gimnasio/
│   ├── dao/memoria/                 DAOs en memoria para pruebas sin BD
│   ├── repository/                  Pruebas de inyección y reglas de negocio
│   └── util/                        Pruebas de validaciones y CSV
├── nbactions.xml                    Acción Run de NetBeans (process-classes + exec:exec)
├── pom.xml
└── README.md
```

---

## 8. Arquitectura

```
Menú de consola (Scanner)  →  GimnasioRepository  →  DAO (interfaces)  →  DAOImpl JDBC  →  MySQL
```

- **Consola (`consola/`):** `ConsolaGymFlow` presenta menús, lee opciones, muestra tablas formateadas y delega las operaciones en el repositorio. `LectorConsola` gestiona la lectura, validación y reintentos.
- **Repository:** única puerta de acceso a datos para la consola; recibe las interfaces DAO por constructor y agrupa operaciones y reportes con streams.
- **RepositoryFactory:** punto de composición; es la única clase que instancia las implementaciones JDBC.
- **DAO:** interfaz genérica + implementaciones JDBC; usan `PreparedStatement`, `try-with-resources`, `ResultSet` y `RETURN_GENERATED_KEYS`. Las pruebas usan DAOs en memoria para validar la sustituibilidad.
- **Modelo:** `Persona` y `Membresia` son abstractas; `Socio`/`Entrenador` y `MembresiaMensual`/`MembresiaAnual` aplican herencia y polimorfismo.
- **Base de datos:** esquema normalizado (3FN) con claves foráneas, `UNIQUE`, `CHECK` e índices.

Más detalle en [docs/MER.md](docs/MER.md) y [docs/DIAGRAMA-CLASES.md](docs/DIAGRAMA-CLASES.md).

---

## 9. Datos de prueba

El script incluye:

- 5 membresías (3 mensuales y 2 anuales).
- 10 socios con distintos estados y fechas de inicio.
- 4 entrenadores.
- 15 pagos (incluye pagos pendientes y anulados).
- 12 asistencias.

Los RUT de prueba son válidos y pueden utilizarse para demostrar las validaciones. La base se puede restaurar en cualquier momento reimportando `database/gimnasio_db.sql`.

---

## 10. Consideraciones para la defensa

- El proyecto **debe compilar** y conectarse a la base de datos para ser evaluado.
- Importa `database/gimnasio_db.sql` antes de ejecutar.
- Si MySQL usa otro puerto (por ejemplo, `3308`), cambia `db.url` en `db.properties`.
- Revisa [docs/CHECKLIST.md](docs/CHECKLIST.md) para ver el mapeo punto por punto con la pauta.
- Sigue [docs/GUIA-DEFENSA.md](docs/GUIA-DEFENSA.md) para el recorrido de la demo.
- Practica con [docs/PREGUNTAS-DEFENSA.md](docs/PREGUNTAS-DEFENSA.md) y lleva [docs/CHEATSHEET-DEFENSA.md](docs/CHEATSHEET-DEFENSA.md) a la defensa.
- Ten presente que esta versión es de **consola**: si el docente pregunta por JavaFX/FXML/MVC, explica con honestidad que se reemplazó por consola y MySQL Connector/J, y muestra que la arquitectura DAO/Repository, la persistencia y las reglas de negocio se mantienen.

---

## 11. Flujo de trabajo Git

- `main`: rama estable con la entrega final (tags `v1.0.0`, `v1.1.0`, `v1.1.1`, `v1.2.0` y `v2.0.0`).
- `feature/exportar-reportes`: rama de la exportación CSV, integrada con `merge --no-ff`.
- `feature/inyeccion-dao`: rama de la inyección de DAOs, factory y pruebas en memoria, integrada con `merge --no-ff`.
- `feature/consola-mysql`: rama del cambio a consola y MySQL Connector/J, integrada con `merge --no-ff`.
- Repositorio público: <https://github.com/PABLOESTRADA20/GymFlow-EFT-DSY1102>.
- Historial con commits convencionales (`feat`, `test`, `docs`, `chore`).

Para revisar el historial y las ramas:

```bash
git log --oneline --graph --all
git branch -a
```

---

## 12. Contexto académico

- Asignatura: **DSY1102 - Desarrollo de Software**
- Evaluación: **Final Transversal (EFT)**
- Carrera: Analista Programador / Ingeniería en Informática - DUOC UC
- Proyecto: aplicación de consola en Java 21 con MySQL Connector/J, DAO/Repository y base de datos relacional. Esta versión reemplaza la interfaz JavaFX/FXML/MVC y el driver de MariaDB por consola y MySQL.
