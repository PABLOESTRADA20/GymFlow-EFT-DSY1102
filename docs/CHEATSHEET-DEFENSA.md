# Cheatsheet de defensa — GymFlow

> Una página para imprimir o tener en el celular. Guía completa: [GUIA-DEFENSA.md](GUIA-DEFENSA.md).

## Pitch en 30 segundos

> “GymFlow es un sistema de escritorio para administrar un gimnasio: socios, membresías, pagos, entrenadores, asistencias y reportes. Está hecho en Java 21 con JavaFX y FXML, aplica MVC, DAO y Repository, y se conecta a MariaDB/MySQL de XAMPP con JDBC y consultas parametrizadas.”

## Ruta de 15 minutos

| Tiempo | Qué hacer |
|---|---|
| 0:00–1:00 | Apertura y problema |
| 1:00–3:00 | Arquitectura y POO (paquetes) |
| 3:00–4:30 | Base de datos y 3FN |
| 4:30–10:30 | Demo: socios, membresías, pagos, reportes |
| 10:30–13:30 | Código: polimorfismo, DAO, Repository, filtro |
| 13:30–15:00 | Pruebas, Git y cierre |

## Comandos

```bash
mvnw.cmd javafx:run
mvnw.cmd clean test
mvnw.cmd "-Ddb.test=true" test
mvnw.cmd "-Djavafx.test=true" test
mvnw.cmd clean verify
mvnw.cmd clean verify "-Ddb.test=true" "-Djavafx.test=true"
```

## Archivos para tener abiertos

1. `module-info.java`
2. `model/Persona.java` + `model/Socio.java`
3. `model/Membresia.java` + `model/MembresiaAnual.java`
4. `dao/GenericDAO.java` + `dao/impl/SocioDAOImpl.java`
5. `repository/GimnasioRepository.java` + `RepositoryFactory.java`
6. `controller/SociosController.java` + `SocioFormController.java`
7. `database/gimnasio_db.sql`
8. `docs/MER.md`

## Seis definiciones

- **MVC:** vista FXML → controlador → repositorio → DAO → JDBC → BD.
- **Herencia:** `Persona` → `Socio`/`Entrenador`; `Membresia` → `Mensual`/`Anual`.
- **Polimorfismo:** `Membresia.calcularPrecioFinal()` se resuelve en la subclase.
- **Sobrecarga:** `Validador.validarRango` tiene una firma `int` (edad) y otra `double` (precio); el compilador elige.
- **DAO:** contrato + implementación JDBC con `PreparedStatement` y `try-with-resources`.
- **Repository:** fachada que recibe los DAO por constructor; la factory los compone. El controlador no escribe SQL.

## Números

- **5** tablas: membresías, socios, entrenadores, pagos, asistencias.
- **11** archivos FXML.
- **37** pruebas (22 validador + 4 membresías + 6 CSV + 3 inyección + 1 BD + 1 FXML).
- **24** commits, 2 ramas fusionadas, tags `v1.0.0`, `v1.1.0`, `v1.1.1` y `v1.2.0`.
- **2** clases abstractas, **4** subclases, **5** DAO.

## Datos de la demo

- RUT inválido: `12.345.678-9`.
- RUT válido nuevo: `11.111.111-1`.
- Socio: `Alumno Defensa` / `Prueba Final`, `defensa@gymflow.cl`, `+56 9 1111 1111`.
- Plan: `Plan Full` ($34.990). Pago: tarjeta, `Pagado`.
- Anual Premium: base $29.990 → final $323.892 → mensual $26.991.

## Frases de transición

- “Ahora voy a mostrar cómo esto se refleja en la base de datos.”
- “Este mismo patrón se repite en pagos y entrenadores.”
- “Como decía, la capa que contiene el SQL es el DAO.”

## Si algo falla

- MySQL detenido → iniciar en XAMPP; revisar `db.url`.
- Base no existe → importar `database/gimnasio_db.sql`.
- App no abre → `mvnw.cmd javafx:run` con JDK 21.
- Sin internet → `mvnw.cmd -o` o Maven de NetBeans.
- Poco tiempo → demo de 8 minutos: dashboard, socios, reportes, código.

## No hacer

- No leer el código línea por línea.
- No decir “eso lo hizo otro” ni inventar.
- No disculparse tres veces por un fallo.
- No empezar por el código; empieza por el problema.
- No terminar en silencio: usa la frase de cierre.

## Cierre

> “GymFlow cumple MVC, DAO/Repository, herencia, polimorfismo, interfaces, excepciones, colecciones tipadas, CRUD, filtros dinámicos, reportes y consultas parametrizadas. Incluye 37 pruebas, documentación del MER, repositorio público en GitHub y el historial Git completo. Quedo atento a sus preguntas.”
