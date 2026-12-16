# Cheatsheet de defensa — GymFlow (consola + MySQL)

> Una página para imprimir o tener en el celular. Guía completa: [GUIA-DEFENSA.md](GUIA-DEFENSA.md).

## Pitch en 30 segundos

> “GymFlow es un sistema de consola para administrar un gimnasio: socios, membresías, pagos, entrenadores, asistencias y reportes. Está hecho en Java 21 con menús de consola, aplica los patrones DAO y Repository, y se conecta a MySQL de XAMPP mediante MySQL Connector/J con consultas parametrizadas. Esta versión reemplaza la interfaz JavaFX/FXML por consola.”

## Ruta de 15 minutos

| Tiempo | Qué hacer |
|---|---|
| 0:00–1:00 | Apertura, problema y alcance (app de consola) |
| 1:00–3:00 | Arquitectura y POO (paquetes, consola → repository → DAO) |
| 3:00–4:30 | Base de datos y 3FN |
| 4:30–10:30 | Demo: socios, membresías, pagos, asistencias, reportes y CSV |
| 10:30–13:30 | Código: polimorfismo, DAO, Repository, validaciones |
| 13:30–15:00 | Pruebas, persistencia real, Git y cierre |

## Comandos

```powershell
cd GimnasioFT
.\mvnw.cmd clean compile exec:java
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -jar target\gimnasio-ft-2.0.0.jar
.\mvnw.cmd clean test
.\mvnw.cmd "-Ddb.test=true" test
```

## Archivos para tener abiertos

1. `pom.xml` y `src/main/resources/db.properties`
2. `model/Persona.java` + `model/Socio.java`
3. `model/Membresia.java` + `model/MembresiaAnual.java`
4. `dao/GenericDAO.java` + `dao/impl/SocioDAOImpl.java`
5. `repository/GimnasioRepository.java` + `RepositoryFactory.java`
6. `consola/ConsolaGymFlow.java` + `database/DatabaseConnection.java`
7. `database/gimnasio_db.sql`
8. `docs/MER.md`

## Seis definiciones

- **Arquitectura:** menú de consola (`Scanner`) → `GimnasioRepository` → interfaces DAO → `DAOImpl` JDBC → MySQL.
- **Herencia:** `Persona` → `Socio`/`Entrenador`; `Membresia` → `Mensual`/`Anual`.
- **Polimorfismo:** `Membresia.calcularPrecioFinal()` se resuelve en la subclase.
- **Sobrecarga:** `Validador.validarRango` tiene una firma `int` (edad) y otra `double` (precio); el compilador elige.
- **DAO:** contrato + implementación JDBC con `PreparedStatement` y `try-with-resources`.
- **Repository:** fachada que recibe los DAO por constructor; la factory los compone. La consola no escribe SQL.

## Números

- **5** tablas: membresías, socios, entrenadores, pagos, asistencias.
- **0** archivos FXML / **0** hojas de estilo CSS / **0** controladores MVC (reemplazados por consola).
- **38** pruebas: 36 unitarias (22 validador + 4 membresías + 7 CSV + 3 inyección) + 2 de integración opcionales (1 smoke de lectura + 1 persistencia real).
- **3** ramas de funcionalidad fusionadas (`feature/exportar-reportes`, `feature/inyeccion-dao`, `feature/consola-mysql`) y tags `v1.0.0`, `v1.1.0`, `v1.1.1`, `v1.2.0` y `v2.0.0`.
- **2** clases abstractas, **4** subclases, **5** DAO.

## Datos de la demo

- RUT inválido: `12.345.678-9`.
- RUT válido nuevo: `11.111.111-1` (o `22.222.222-2` si ya existe).
- Socio: `Alumno Defensa` / `Prueba Final`, `defensa@gymflow.cl`, `+56 9 1111 1111`, nacimiento `01-01-2000`.
- Plan: `Plan Full` ($34.990). Pago: `$34.990`, método `Tarjeta`, estado `Pagado`.
- Anual Premium: base $29.990 → final $323.892 → mensual $26.991.
- Fechas por consola: `dd-MM-yyyy` (también acepta `dd/MM/yyyy` y `yyyy-MM-dd`).

## Frases de transición

- “Ahora voy a mostrar cómo esto se refleja en la base de datos.”
- “Este mismo patrón se repite en pagos, membresías y entrenadores.”
- “Como decía, la capa que contiene el SQL es el DAO.”
- “Al cerrar y volver a abrir la aplicación, los datos siguen en MySQL.”

## Si algo falla

- MySQL detenido → iniciar el módulo MySQL en XAMPP; revisar `db.url`.
- Base no existe → importar `database/gimnasio_db.sql`.
- No conecta → revisar usuario/clave en `db.properties` y que el puerto sea 3306.
- App no inicia → ejecutar con JDK 21: `.\mvnw.cmd clean compile exec:java` o el JAR generado.
- En NetBeans, F6 usa el `nbactions.xml` incluido (`process-classes` + `exec:exec`); escribir las opciones directamente en la pestaña Output.
- Acentos raros en Windows → usar `java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -jar ...`.
- Sin internet → `.\mvnw.cmd -o` si las dependencias ya están en caché.
- Poco tiempo → demo de 8 minutos: resumen, socios, ficha con pago/asistencia, reportes, código.

## No hacer

- No leer el código línea por línea.
- No decir “eso lo hizo otro” ni inventar.
- No disculparse tres veces por un fallo.
- No empezar por el código; empieza por el problema.
- No afirmar que hay JavaFX/FXML/MVC: esta versión es de consola.
- No terminar en silencio: usa la frase de cierre.

## Cierre

> “GymFlow es una aplicación de consola en Java 21 que cumple DAO/Repository, herencia, polimorfismo, interfaces, excepciones, colecciones tipadas, validaciones, CRUD, filtros, reportes, exportación CSV y persistencia real en MySQL con consultas parametrizadas. Incluye 38 pruebas, documentación del MER, evidencias de persistencia, repositorio público en GitHub y el historial Git completo. Quedo atento a sus preguntas.”
