# Diagrama de clases - GymFlow

## 1. Modelo de dominio

```mermaid
classDiagram
    class Persona {
        <<abstract>>
        -int id
        -String rut
        -String nombres
        -String apellidos
        -String email
        -String telefono
        +getRol()* String
        +getNombreCompleto() String
    }

    class Socio {
        -LocalDate fechaNacimiento
        -Membresia membresia
        -LocalDate fechaInicio
        -EstadoSocio estado
        +getRol() String
        +getFechaVencimiento() LocalDate
        +isActivo() boolean
    }

    class Entrenador {
        -String especialidad
        +getRol() String
    }

    class Membresia {
        <<abstract>>
        -int id
        -String nombre
        -double precioBase
        -String descripcion
        +getTipo()* TipoMembresia
        +getDuracionDias()* int
        +calcularPrecioFinal()* double
        +getPrecioMensualEquivalente()* double
        +getBeneficios()* String
    }

    class MembresiaMensual {
        +getDuracionDias() int
        +calcularPrecioFinal() double
    }

    class MembresiaAnual {
        +getDuracionDias() int
        +calcularPrecioFinal() double
    }

    class Pago {
        -int id
        -Socio socio
        -double monto
        -LocalDate fechaPago
        -MetodoPago metodoPago
        -EstadoPago estado
    }

    class Asistencia {
        -int id
        -Socio socio
        -LocalDate fecha
        -LocalTime horaEntrada
    }

    Persona <|-- Socio
    Persona <|-- Entrenador
    Membresia <|-- MembresiaMensual
    Membresia <|-- MembresiaAnual
    Socio --> Membresia : contrata
    Socio "1" --> "*" Pago : realiza
    Socio "1" --> "*" Asistencia : registra
```

## 2. Persistencia y arquitectura

```mermaid
classDiagram
    class GenericDAO~T~ {
        <<interface>>
        +listar() List~T~
        +buscarPorId(int) Optional~T~
        +insertar(T) T
        +actualizar(T) boolean
        +eliminar(int) boolean
    }

    class SocioDAO {
        <<interface>>
        +buscarPorRut(String) Optional~Socio~
    }

    class EntrenadorDAO {
        <<interface>>
        +buscarPorRut(String) Optional~Entrenador~
    }

    class MembresiaDAO
    class PagoDAO
    class AsistenciaDAO {
        +listarPorSocio(int) List~Asistencia~
    }

    class SocioDAOImpl
    class MembresiaDAOImpl
    class PagoDAOImpl
    class EntrenadorDAOImpl
    class AsistenciaDAOImpl
    class GimnasioRepository
    class RepositoryFactory
    class DatabaseConnection

    GenericDAO <|.. SocioDAO
    GenericDAO <|.. MembresiaDAO
    GenericDAO <|.. PagoDAO
    GenericDAO <|.. EntrenadorDAO
    GenericDAO <|.. AsistenciaDAO

    SocioDAO <|.. SocioDAOImpl
    MembresiaDAO <|.. MembresiaDAOImpl
    PagoDAO <|.. PagoDAOImpl
    EntrenadorDAO <|.. EntrenadorDAOImpl
    AsistenciaDAO <|.. AsistenciaDAOImpl

    GimnasioRepository --> SocioDAO
    GimnasioRepository --> MembresiaDAO
    GimnasioRepository --> PagoDAO
    GimnasioRepository --> EntrenadorDAO
    GimnasioRepository --> AsistenciaDAO
    RepositoryFactory ..> GimnasioRepository : crea
    RepositoryFactory ..> SocioDAOImpl : instancia
    RepositoryFactory ..> MembresiaDAOImpl : instancia
    RepositoryFactory ..> PagoDAOImpl : instancia
    RepositoryFactory ..> EntrenadorDAOImpl : instancia
    RepositoryFactory ..> AsistenciaDAOImpl : instancia
    SocioDAOImpl --> DatabaseConnection
    MembresiaDAOImpl --> DatabaseConnection
    PagoDAOImpl --> DatabaseConnection
    EntrenadorDAOImpl --> DatabaseConnection
    AsistenciaDAOImpl --> DatabaseConnection
```

## 3. Controladores y navegación

```mermaid
classDiagram
    class MainController {
        -GimnasioRepository repository
        +mostrarInicio()
        +mostrarSocios()
        +mostrarMembresias()
        +mostrarPagos()
        +mostrarEntrenadores()
        +mostrarReportes()
    }

    class RepositoryAware {
        <<interface>>
        +setRepository(GimnasioRepository)
    }

    class Cargable {
        <<interface>>
        +cargarDatos()
    }

    class SociosController
    class SocioFormController
    class MembresiasController
    class MembresiaFormController
    class PagosController
    class PagoFormController
    class EntrenadoresController
    class EntrenadorFormController
    class DashboardController
    class ReportesController

    MainController --> RepositoryAware
    MainController --> Cargable
    RepositoryAware <|.. SociosController
    RepositoryAware <|.. MembresiasController
    RepositoryAware <|.. PagosController
    RepositoryAware <|.. EntrenadoresController
    RepositoryAware <|.. DashboardController
    RepositoryAware <|.. ReportesController
    Cargable <|.. SociosController
    Cargable <|.. MembresiasController
    Cargable <|.. PagosController
    Cargable <|.. EntrenadoresController
    Cargable <|.. DashboardController
    Cargable <|.. ReportesController
    SociosController --> SocioFormController : abre modal
    MembresiasController --> MembresiaFormController : abre modal
    PagosController --> PagoFormController : abre modal
    EntrenadoresController --> EntrenadorFormController : abre modal
```

## 4. Decisiones de diseño

1. **Herencia**: `Persona` y `Membresia` son abstractas. `Socio` y `Entrenador` heredan de `Persona`; `MembresiaMensual` y `MembresiaAnual` heredan de `Membresia`.
2. **Polimorfismo**: el precio final, la duración, los beneficios y el vencimiento se resuelven mediante métodos sobrescritos, sin `if` por tipo en los controladores.
3. **Interfaces**: `GenericDAO<T>` define el contrato CRUD; `RepositoryAware` y `Cargable` desacoplan la navegación y la carga de datos.
4. **Repository**: los controladores nunca instancian DAOs ni usan JDBC directamente. `RepositoryFactory` es el único punto de composición; en pruebas se inyectan DAOs en memoria.
5. **DAO**: cada implementación usa `PreparedStatement`, `try-with-resources` y mapeo explícito de `ResultSet`.
6. **Excepciones**: `ValidacionException` para datos de entrada y `PersistenciaException` para errores de base de datos.
7. **JavaFX**: vistas FXML con `fx:id` y `@FXML`, `ObservableList` con `FilteredList`/`SortedList` para filtros dinámicos y formularios modales para vistas secundarias.
8. **Sustituibilidad**: los DAOs en memoria implementan las mismas interfaces que los JDBC, lo que permite probar el repositorio sin base de datos.
