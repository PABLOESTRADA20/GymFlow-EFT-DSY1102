# GymFlow - Sistema de Gestión de Gimnasio

Aplicación de escritorio desarrollada en **Java 21 + JavaFX 21** para la Evaluación Final Transversal de **DSY1102**. Implementa una arquitectura **MVC** con separación **DAO / Repository**, conexión centralizada a **MariaDB/MySQL (XAMPP)** y una interfaz gráfica completa en español.

> Caso de negocio: administración de un gimnasio (socios, membresías, pagos, entrenadores, asistencias y reportes).

---

## 1. Funcionalidades

- **Panel de control** con socios registrados, socios activos, ingresos del mes, membresías por vencer, próximos vencimientos y últimos pagos.
- **Socios**: listado, búsqueda dinámica, alta, edición, eliminación y registro de asistencia.
- **Membresías**: planes mensuales y anuales, cálculo polimórfico de duración, precio final, precio mensual equivalente y beneficios.
- **Pagos**: registro, edición, eliminación y filtro por socio, RUT, método o estado.
- **Entrenadores**: CRUD completo con validación de RUT único.
- **Reportes**:
  - Socios agrupados por membresía e ingreso mensual estimado.
  - Ingresos agrupados por mes.
  - Socios con membresía por vencer (15, 30 o 60 días).
  - Historial de asistencias.
  - Exportación del reporte visible a **CSV** compatible con Excel.
- **Validaciones** de RUT chileno (módulo 11), email, teléfono, fechas y montos.
- **Manejo de errores** con excepciones personalizadas y alertas JavaFX.

---

## 2. Stack tecnológico

| Elemento | Versión / herramienta |
|---|---|
| Lenguaje | Java 21 |
| Interfaz | JavaFX 21.0.2 + FXML |
| Build | Maven 3.9+ (incluye Maven Wrapper) |
| Base de datos | MariaDB / MySQL de XAMPP |
| Driver JDBC | MariaDB Connector/J 3.4.1 |
| Pruebas | JUnit 5 |
| IDE sugerido | Apache NetBeans (proyecto Maven) |

---

## 3. Requisitos previos

1. **JDK 21** instalado (`java -version`).
2. **XAMPP** con MySQL/MariaDB iniciado desde el Panel de Control.
3. **NetBeans** (opcional, para abrir el proyecto) o usar Maven desde consola.
4. El proyecto incluye **Maven Wrapper**, por lo que no es obligatorio instalar Maven.

---

## 4. Configuración de la base de datos

### 4.1 Crear la base de datos

1. Abre **XAMPP** e inicia el módulo **MySQL**.
2. Entra a **phpMyAdmin** (`http://localhost/phpmyadmin`).
3. Ve a la pestaña **Importar**, selecciona el archivo:

   ```
   database/gimnasio_db.sql
   ```

4. Ejecuta la importación. El script crea la base `gimnasio_db`, las tablas, restricciones y datos de prueba.

También puedes importarlo por consola:

```bash
mysql -u root -p < database/gimnasio_db.sql
```

> En una instalación estándar de XAMPP el usuario es `root` y la contraseña está vacía.

### 4.2 Configurar la conexión

Edita `src/main/resources/db.properties` si tu instalación usa otro puerto, usuario o contraseña:

```properties
db.driver=org.mariadb.jdbc.Driver
db.url=jdbc:mariadb://localhost:3306/gimnasio_db
db.user=root
db.password=
```

La clase `DatabaseConnection` lee este archivo y centraliza la obtención de conexiones.

> Si tu XAMPP usa otro puerto (por ejemplo, `3308`), cambia la URL a `jdbc:mariadb://localhost:3308/gimnasio_db`. El puerto por defecto de XAMPP es `3306`.

---

## 5. Ejecución

### 5.1 Desde NetBeans

1. `File > Open Project...` y selecciona la carpeta `GimnasioFT`.
2. NetBeans detecta el `pom.xml` como proyecto Maven.
3. Verifica que el JDK del proyecto sea **21**.
4. Ejecuta con **Run Project (F6)**. El archivo `nbactions.xml` incluido configura esa acción para ejecutar `javafx:run`, el goal correcto para JavaFX.
5. Si el proyecto ya estaba abierto antes de agregar `nbactions.xml`, ciérralo y vuelve a abrirlo. También puedes revisar `Project Properties > Actions > Run project`: debe decir `javafx:run`.

### 5.2 Desde consola (Maven Wrapper)

```bash
# Windows
mvnw.cmd clean javafx:run

# Linux / macOS
./mvnw clean javafx:run
```

Si tienes Maven instalado también puedes usar:

```bash
mvn clean javafx:run
```

### 5.3 Generar el JAR

```bash
mvnw.cmd clean package
```

El artefacto se genera en `target/`. Para ejecutar una aplicación JavaFX modular se recomienda `javafx:run` durante la evaluación.

---

## 6. Pruebas

```bash
# Pruebas unitarias (validaciones, modelo, polimorfismo, CSV e inyección DAO)
mvnw.cmd test
```

Pruebas opcionales de integración (requieren la base de datos creada y MySQL activo):

```bash
mvnw.cmd "-Ddb.test=true" test          # repositorio + reportes contra MariaDB/MySQL
mvnw.cmd "-Djavafx.test=true" test      # carga todos los FXML y controladores
```

En PowerShell los parámetros `-D` deben ir entre comillas para que no se interpreten como propiedades del shell.

La suite completa suma **37 pruebas**: 35 unitarias (incluye 3 del repositorio con DAOs en memoria, sin base de datos) y 2 de integración opcionales.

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
├── src/main/java/
│   ├── module-info.java             Módulo JavaFX (opens/exports)
│   └── cl/gymflow/gimnasio/
│       ├── App.java                 Punto de entrada JavaFX
│       ├── controller/              Controladores MVC (FXML)
│       ├── dao/                     Interfaces DAO
│       │   └── impl/                Implementaciones JDBC con PreparedStatement
│       ├── database/                Conexión centralizada
│       ├── dto/                     DTO de reportes
│       ├── exception/               Excepciones personalizadas
│       ├── model/                   Entidades, herencia, polimorfismo y enums
│       ├── repository/              GimnasioRepository + RepositoryFactory
│       └── util/                    Formatos, validaciones y alertas
├── src/main/resources/
│   ├── css/styles.css               Estilos de la interfaz
│   ├── fxml/                        Vistas FXML
│   └── db.properties                Configuración JDBC
├── src/test/java/cl/gymflow/gimnasio/
│   ├── dao/memoria/                 DAOs en memoria para pruebas sin BD
│   └── repository/                  Pruebas de inyección y reglas de negocio
└── pom.xml
```

---

## 8. Arquitectura

```
Vista FXML  →  Controlador  →  GimnasioRepository  →  DAO  →  JDBC  →  MariaDB/MySQL
```

- **Vista (FXML):** define la interfaz y usa `fx:id` / `onAction`.
- **Controlador:** recibe eventos, valida, transfiere datos a formularios secundarios y actualiza `ObservableList`.
- **Repository:** única puerta de acceso a datos para los controladores; recibe las interfaces DAO por constructor y agrupa operaciones y reportes.
- **RepositoryFactory:** punto de composición; es la única clase que instancia las implementaciones JDBC.
- **DAO:** interfaz genérica + implementaciones JDBC; usa `PreparedStatement`, `try-with-resources` y `ResultSet`. Las pruebas usan DAOs en memoria para validar la sustituibilidad.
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

Los RUT de prueba son válidos y pueden utilizarse para demostrar las validaciones.

---

## 10. Consideraciones para la defensa

- El proyecto **debe compilar** y conectarse a la base de datos para ser evaluado.
- Importa `database/gimnasio_db.sql` antes de ejecutar.
- Si XAMPP usa otro puerto (por ejemplo, `3308`), cambia `db.url` en `db.properties`.
- Revisa [docs/CHECKLIST.md](docs/CHECKLIST.md) para ver el mapeo punto por punto con la pauta.
- Sigue [docs/GUIA-DEFENSA.md](docs/GUIA-DEFENSA.md) para el recorrido de la demo.
- Practica con [docs/PREGUNTAS-DEFENSA.md](docs/PREGUNTAS-DEFENSA.md) y lleva [docs/CHEATSHEET-DEFENSA.md](docs/CHEATSHEET-DEFENSA.md) a la defensa.

---

## 11. Flujo de trabajo Git

- `main`: rama estable con la entrega final (tags `v1.0.0`, `v1.1.0`, `v1.1.1` y `v1.2.0`).
- `feature/exportar-reportes`: rama de la exportación CSV, integrada con `merge --no-ff`.
- `feature/inyeccion-dao`: rama de la inyección de DAOs, factory y pruebas en memoria, integrada con `merge --no-ff`.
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
- Proyecto: aplicación de escritorio con JavaFX, MVC, DAO/Repository y base de datos relacional.
