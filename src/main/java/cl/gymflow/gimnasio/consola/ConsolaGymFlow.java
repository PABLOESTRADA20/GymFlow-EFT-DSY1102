package cl.gymflow.gimnasio.consola;

import cl.gymflow.gimnasio.exception.PersistenciaException;
import cl.gymflow.gimnasio.exception.ValidacionException;
import cl.gymflow.gimnasio.model.Asistencia;
import cl.gymflow.gimnasio.model.Entrenador;
import cl.gymflow.gimnasio.model.EstadoPago;
import cl.gymflow.gimnasio.model.EstadoSocio;
import cl.gymflow.gimnasio.model.Membresia;
import cl.gymflow.gimnasio.model.MembresiaFactory;
import cl.gymflow.gimnasio.model.MetodoPago;
import cl.gymflow.gimnasio.model.Pago;
import cl.gymflow.gimnasio.model.Socio;
import cl.gymflow.gimnasio.model.TipoMembresia;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.util.CsvUtil;
import cl.gymflow.gimnasio.util.FechaUtil;
import cl.gymflow.gimnasio.util.Formato;
import cl.gymflow.gimnasio.util.Validador;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Menú de consola de GymFlow. Todas las operaciones se delegan en
 * {@link GimnasioRepository}, que persiste en MySQL mediante los DAO.
 */
public class ConsolaGymFlow {

    private final GimnasioRepository repository;
    private final LectorConsola lector;
    private final PrintStream out;

    public ConsolaGymFlow(GimnasioRepository repository, Scanner scanner, PrintStream out) {
        this.repository = repository;
        this.lector = new LectorConsola(scanner, out);
        this.out = out;
    }

    /**
     * Inicia el ciclo principal del menú hasta que el usuario elige salir o
     * se termina la entrada estándar.
     */
    public void iniciar() {
        try {
            out.println();
            out.println("============================================================");
            out.println("  GYMFLOW - GESTIÓN DE GIMNASIO (MySQL)");
            out.println("============================================================");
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
            out.println();
            out.println("Entrada finalizada. Saliendo de GymFlow.");
        }
    }

    private void mostrarResumen() {
        try {
            List<Socio> socios = repository.listarSocios();
            long activos = socios.stream().filter(Socio::isActivo).count();
            int pagos = repository.listarPagos().size();
            int asistencias = repository.listarAsistencias().size();
            out.printf("Resumen: %d socios (%d activos) | %d pagos | %d asistencias | Ingresos del mes: %s%n",
                    socios.size(), activos, pagos, asistencias,
                    Formato.moneda(repository.totalIngresosMesActual()));
        } catch (PersistenciaException e) {
            out.println("No se pudo cargar el resumen: " + e.getMessage());
        }
    }

    private void mostrarMenuPrincipal() {
        out.println();
        out.println("------------------------------------------------------------");
        out.println(" MENÚ PRINCIPAL");
        out.println("------------------------------------------------------------");
        out.println(" 1. Socios");
        out.println(" 2. Membresías");
        out.println(" 3. Pagos");
        out.println(" 4. Asistencias");
        out.println(" 5. Entrenadores");
        out.println(" 6. Reportes");
        out.println(" 0. Salir");
    }

    // ------------------------------------------------------------------
    // Socios
    // ------------------------------------------------------------------

    private void menuSocios() {
        int opcion;
        do {
            out.println();
            out.println("--- SOCIOS ---");
            out.println("1. Listar socios");
            out.println("2. Buscar socio por RUT");
            out.println("3. Agregar socio");
            out.println("4. Editar socio");
            out.println("5. Eliminar socio");
            out.println("6. Ver ficha del socio (datos, pagos y asistencias)");
            out.println("7. Registrar asistencia a un socio");
            out.println("8. Agregar pago a un socio");
            out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> listarSocios();
                    case 2 -> buscarSocioPorRut();
                    case 3 -> agregarSocio();
                    case 4 -> editarSocio();
                    case 5 -> eliminarSocio();
                    case 6 -> verFichaSocio();
                    case 7 -> {
                        Socio socio = elegirSocio("Registrar asistencia");
                        registrarAsistenciaA(socio);
                    }
                    case 8 -> {
                        Socio socio = elegirSocio("Agregar pago");
                        pedirNuevoPago(socio);
                    }
                    case 0 -> out.println("Volviendo al menú principal...");
                    default -> out.println("Opción no válida.");
                }
            } catch (ValidacionException e) {
                out.println("  [Validación] " + e.getMessage());
            } catch (PersistenciaException e) {
                out.println("  [Base de datos] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void listarSocios() {
        List<Socio> socios = repository.listarSocios();
        imprimirTabla(encabezadosSocios(), filasSocios(socios));
        out.println("Total: " + socios.size() + " socios.");
    }

    private List<String> encabezadosSocios() {
        return List.of("ID", "RUT", "Nombre", "Membresía", "Inicio", "Vence", "Estado", "Precio");
    }

    private List<List<String>> filasSocios(List<Socio> socios) {
        List<List<String>> filas = new ArrayList<>();
        for (Socio socio : socios) {
            filas.add(List.of(
                    String.valueOf(socio.getId()),
                    Formato.rut(socio.getRut()),
                    socio.getNombreCompleto(),
                    socio.getMembresia().getNombre(),
                    Formato.fecha(socio.getFechaInicio()),
                    Formato.fecha(socio.getFechaVencimiento()),
                    socio.getEstado().toString(),
                    Formato.moneda(socio.getMembresia().calcularPrecioFinal())
            ));
        }
        return filas;
    }

    private void buscarSocioPorRut() throws ValidacionException {
        Socio socio = elegirSocio("Buscar socio");
        imprimirSocioDetalle(socio);
    }

    private void imprimirSocioDetalle(Socio socio) {
        out.println("Socio #" + socio.getId() + ": " + socio.getNombreCompleto()
                + " (" + Formato.rut(socio.getRut()) + ")");
        out.println("  Estado: " + socio.getEstado()
                + " | Membresía: " + socio.getMembresia().getNombre()
                + " (" + socio.getMembresia().getTipo() + ")"
                + " | Precio final: " + Formato.moneda(socio.getMembresia().calcularPrecioFinal()));
        out.println("  Inicio: " + Formato.fecha(socio.getFechaInicio())
                + " | Vencimiento: " + Formato.fecha(socio.getFechaVencimiento())
                + " (" + FechaUtil.textoDiasRestantes(socio.getFechaVencimiento()) + ")");
        out.println("  Nacimiento: " + Formato.fecha(socio.getFechaNacimiento())
                + " | Email: " + valorSeguro(socio.getEmail())
                + " | Teléfono: " + valorSeguro(socio.getTelefono()));
    }

    private void agregarSocio() throws ValidacionException {
        String rut = Validador.validarRut(lector.leerLinea("RUT (ej. 12345678-5): "));
        if (repository.existeRutSocio(rut, null)) {
            throw new ValidacionException("El RUT " + Formato.rut(rut) + " ya está registrado.");
        }
        String nombres = Validador.validarNombre(lector.leerLinea("Nombres: "), "nombres");
        String apellidos = Validador.validarNombre(lector.leerLinea("Apellidos: "), "apellidos");
        String email = Validador.validarEmail(lector.leerLinea("Email (opcional): "));
        String telefono = Validador.validarTelefono(lector.leerLinea("Teléfono (opcional): "));
        LocalDate fechaNacimiento = leerFechaNacimientoOpcional();
        Membresia membresia = elegirMembresia(null);
        LocalDate fechaInicio = lector.leerFecha("Fecha de inicio (dd-MM-yyyy)", LocalDate.now());
        Validador.validarFechaNoFutura(fechaInicio, "fecha de inicio");
        EstadoSocio estado = elegirEnum("Estado del socio:", EstadoSocio.values(), EstadoSocio.ACTIVO, true);

        Socio socio = new Socio(rut, nombres, apellidos, email, telefono,
                fechaNacimiento, membresia, fechaInicio, estado);
        Socio creado = repository.insertarSocio(socio);
        out.println("Socio #" + creado.getId() + " registrado y guardado en MySQL.");
    }

    private void editarSocio() throws ValidacionException {
        Socio socio = elegirSocio("Editar socio");
        out.println("Presiona Enter para conservar el valor actual.");
        String rut = Validador.validarRut(textoConDefecto("RUT", Formato.rut(socio.getRut())));
        if (repository.existeRutSocio(rut, socio.getId())) {
            throw new ValidacionException("El RUT " + Formato.rut(rut) + " ya está registrado.");
        }
        String nombres = Validador.validarNombre(textoConDefecto("Nombres", socio.getNombres()), "nombres");
        String apellidos = Validador.validarNombre(textoConDefecto("Apellidos", socio.getApellidos()), "apellidos");
        String emailActual = socio.getEmail() == null ? "" : socio.getEmail();
        String email = Validador.validarEmail(textoConDefecto("Email", emailActual));
        String telefonoActual = socio.getTelefono() == null ? "" : socio.getTelefono();
        String telefono = Validador.validarTelefono(textoConDefecto("Teléfono", telefonoActual));
        LocalDate fechaNacimiento = leerFechaNacimientoEdicion(socio.getFechaNacimiento());
        Membresia membresia = elegirMembresia(socio.getMembresia());
        LocalDate fechaInicio = lector.leerFecha("Fecha de inicio (dd-MM-yyyy)", socio.getFechaInicio());
        Validador.validarFechaNoFutura(fechaInicio, "fecha de inicio");
        EstadoSocio estado = elegirEnum("Estado del socio:", EstadoSocio.values(), socio.getEstado(), true);

        Socio actualizado = new Socio(socio.getId(), rut, nombres, apellidos, email, telefono,
                fechaNacimiento, membresia, fechaInicio, estado);
        if (!repository.actualizarSocio(actualizado)) {
            throw new ValidacionException("El socio ya no existe en la base de datos.");
        }
        out.println("Socio #" + socio.getId() + " actualizado y guardado en MySQL.");
    }

    private void eliminarSocio() throws ValidacionException {
        Socio socio = elegirSocio("Eliminar socio");
        if (!lector.confirmar("¿Eliminar a " + socio.getNombreCompleto()
                + " y también sus pagos y asistencias?")) {
            out.println("Operación cancelada.");
            return;
        }
        if (repository.eliminarSocio(socio.getId())) {
            out.println("Socio #" + socio.getId() + " eliminado de MySQL.");
        } else {
            throw new ValidacionException("El socio no existe o ya fue eliminado.");
        }
    }

    private void verFichaSocio() throws ValidacionException {
        Socio socio = elegirSocio("Ver ficha de socio");
        imprimirSocioDetalle(socio);
        List<Pago> pagos = repository.listarPagos().stream()
                .filter(pago -> pago.getSocio().getId() == socio.getId())
                .toList();
        out.println();
        out.println("Pagos registrados: " + pagos.size());
        imprimirTabla(encabezadosPagos(), filasPagos(pagos));
        List<Asistencia> asistencias = repository.listarAsistencias().stream()
                .filter(asistencia -> asistencia.getSocio().getId() == socio.getId())
                .toList();
        out.println("Asistencias registradas: " + asistencias.size());
        imprimirTabla(encabezadosAsistencias(), filasAsistencias(asistencias));
    }

    private LocalDate leerFechaNacimientoOpcional() throws ValidacionException {
        String texto = lector.leerLinea("Fecha de nacimiento (dd-MM-yyyy, opcional): ");
        if (texto.isEmpty()) {
            return null;
        }
        return validarFechaNacimiento(FechaUtil.parseFecha(texto, "fecha de nacimiento"));
    }

    private LocalDate leerFechaNacimientoEdicion(LocalDate actual) throws ValidacionException {
        String texto = lector.leerLinea("Fecha de nacimiento (dd-MM-yyyy) ["
                + (actual == null ? "-" : Formato.fecha(actual)) + "]: ");
        if (texto.isEmpty()) {
            return actual;
        }
        return validarFechaNacimiento(FechaUtil.parseFecha(texto, "fecha de nacimiento"));
    }

    private LocalDate validarFechaNacimiento(LocalDate fecha) throws ValidacionException {
        Validador.validarFechaNacimiento(fecha);
        int edad = Period.between(fecha, LocalDate.now()).getYears();
        Validador.validarRango(edad, 14, 120, "edad del socio");
        return fecha;
    }

    // ------------------------------------------------------------------
    // Membresías
    // ------------------------------------------------------------------

    private void menuMembresias() {
        int opcion;
        do {
            out.println();
            out.println("--- MEMBRESÍAS ---");
            out.println("1. Listar membresías");
            out.println("2. Agregar membresía");
            out.println("3. Editar membresía");
            out.println("4. Eliminar membresía");
            out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> listarMembresias();
                    case 2 -> agregarMembresia();
                    case 3 -> editarMembresia();
                    case 4 -> eliminarMembresia();
                    case 0 -> out.println("Volviendo al menú principal...");
                    default -> out.println("Opción no válida.");
                }
            } catch (ValidacionException e) {
                out.println("  [Validación] " + e.getMessage());
            } catch (PersistenciaException e) {
                out.println("  [Base de datos] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void listarMembresias() {
        List<Membresia> membresias = repository.listarMembresias();
        List<List<String>> filas = new ArrayList<>();
        for (Membresia membresia : membresias) {
            filas.add(List.of(
                    String.valueOf(membresia.getId()),
                    membresia.getTipo().toString(),
                    membresia.getNombre(),
                    Formato.moneda(membresia.getPrecioBase()),
                    Formato.moneda(membresia.calcularPrecioFinal()),
                    membresia.getDuracionDias() + " días",
                    membresia.getDescripcion() == null ? "" : membresia.getDescripcion()
            ));
        }
        imprimirTabla(List.of("ID", "Tipo", "Nombre", "Precio base", "Precio final", "Duración", "Descripción"), filas);
        out.println("Total: " + membresias.size() + " membresías.");
    }

    private void agregarMembresia() throws ValidacionException {
        TipoMembresia tipo = elegirEnum("Tipo de membresía:", TipoMembresia.values(), TipoMembresia.MENSUAL, true);
        String nombre = Validador.requerido(lector.leerLinea("Nombre: "), "nombre");
        Validador.validarLongitud(nombre, "nombre", 80);
        double precio = Validador.parseMonto(lector.leerLinea("Precio base: "), "precio base");
        Validador.validarRango(precio, 1_000, 100_000_000, "precio base");
        String descripcion = lector.leerLinea("Descripción (opcional): ");
        Validador.validarLongitud(descripcion, "descripción", 255);

        Membresia membresia = repository.insertarMembresia(
                MembresiaFactory.crear(0, tipo, nombre, precio, descripcion));
        out.println("Membresía #" + membresia.getId() + " registrada y guardada en MySQL.");
    }

    private void editarMembresia() throws ValidacionException {
        listarMembresias();
        int id = lector.leerEntero("ID de la membresía a editar: ");
        Membresia actual = repository.buscarMembresiaPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la membresía #" + id + "."));
        out.println("Presiona Enter para conservar el valor actual.");
        TipoMembresia tipo = elegirEnum("Tipo de membresía:", TipoMembresia.values(), actual.getTipo(), true);
        String nombre = Validador.requerido(textoConDefecto("Nombre", actual.getNombre()), "nombre");
        Validador.validarLongitud(nombre, "nombre", 80);
        double precio = lector.leerMonto("Precio base", actual.getPrecioBase());
        Validador.validarRango(precio, 1_000, 100_000_000, "precio base");
        String descripcion = textoConDefecto("Descripción",
                actual.getDescripcion() == null ? "" : actual.getDescripcion());
        Validador.validarLongitud(descripcion, "descripción", 255);

        Membresia actualizada = MembresiaFactory.crear(actual.getId(), tipo, nombre, precio, descripcion);
        if (!repository.actualizarMembresia(actualizada)) {
            throw new ValidacionException("La membresía ya no existe en la base de datos.");
        }
        out.println("Membresía #" + id + " actualizada y guardada en MySQL.");
    }

    private void eliminarMembresia() throws ValidacionException {
        listarMembresias();
        int id = lector.leerEntero("ID de la membresía a eliminar: ");
        Membresia membresia = repository.buscarMembresiaPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe la membresía #" + id + "."));
        if (!lector.confirmar("¿Eliminar la membresía " + membresia.getNombre() + "?")) {
            out.println("Operación cancelada.");
            return;
        }
        if (repository.eliminarMembresia(id)) {
            out.println("Membresía #" + id + " eliminada de MySQL.");
        } else {
            throw new ValidacionException("La membresía no existe o ya fue eliminada.");
        }
    }

    // ------------------------------------------------------------------
    // Pagos
    // ------------------------------------------------------------------

    private void menuPagos() {
        int opcion;
        do {
            out.println();
            out.println("--- PAGOS ---");
            out.println("1. Listar pagos");
            out.println("2. Filtrar pagos");
            out.println("3. Agregar pago a un socio");
            out.println("4. Editar pago");
            out.println("5. Eliminar pago");
            out.println("6. Ver pagos de un socio");
            out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> listarPagos(repository.listarPagos());
                    case 2 -> filtrarPagos();
                    case 3 -> pedirNuevoPago(elegirSocio("Agregar pago"));
                    case 4 -> editarPago();
                    case 5 -> eliminarPago();
                    case 6 -> verPagosDeSocio();
                    case 0 -> out.println("Volviendo al menú principal...");
                    default -> out.println("Opción no válida.");
                }
            } catch (ValidacionException e) {
                out.println("  [Validación] " + e.getMessage());
            } catch (PersistenciaException e) {
                out.println("  [Base de datos] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void listarPagos(List<Pago> pagos) {
        imprimirTabla(encabezadosPagos(), filasPagos(pagos));
        out.println("Total: " + pagos.size() + " pagos.");
    }

    private List<String> encabezadosPagos() {
        return List.of("ID", "Fecha", "Socio", "RUT", "Monto", "Método", "Estado");
    }

    private List<List<String>> filasPagos(List<Pago> pagos) {
        List<List<String>> filas = new ArrayList<>();
        for (Pago pago : pagos) {
            filas.add(List.of(
                    String.valueOf(pago.getId()),
                    Formato.fecha(pago.getFechaPago()),
                    pago.getSocio().getNombreCompleto(),
                    Formato.rut(pago.getSocio().getRut()),
                    Formato.moneda(pago.getMonto()),
                    pago.getMetodoPago().toString(),
                    pago.getEstado().toString()
            ));
        }
        return filas;
    }

    private void filtrarPagos() {
        String criterio = lector.leerLinea("Texto a buscar (socio, RUT, método o estado): ")
                .toLowerCase(Locale.ROOT);
        List<Pago> filtrados = repository.listarPagos().stream()
                .filter(pago -> contiene(pago.getSocio().getNombreCompleto(), criterio)
                        || contiene(pago.getSocio().getRut(), criterio)
                        || contiene(pago.getMetodoPago().toString(), criterio)
                        || contiene(pago.getEstado().toString(), criterio))
                .toList();
        listarPagos(filtrados);
    }

    private void verPagosDeSocio() throws ValidacionException {
        Socio socio = elegirSocio("Ver pagos de socio");
        List<Pago> pagos = repository.listarPagos().stream()
                .filter(pago -> pago.getSocio().getId() == socio.getId())
                .toList();
        out.println("Pagos de " + socio.getNombreCompleto() + ":");
        listarPagos(pagos);
    }

    private Pago pedirNuevoPago(Socio socio) throws ValidacionException {
        double precioSugerido = socio.getMembresia().calcularPrecioFinal();
        out.println("Monto sugerido según la membresía de " + socio.getNombreCompleto() + ": "
                + Formato.moneda(precioSugerido));
        double monto = lector.leerMonto("Monto", precioSugerido);
        LocalDate fecha = lector.leerFecha("Fecha de pago (dd-MM-yyyy)", LocalDate.now());
        Validador.validarFechaNoFutura(fecha, "fecha de pago");
        MetodoPago metodo = elegirEnum("Método de pago:", MetodoPago.values(), MetodoPago.EFECTIVO, true);
        EstadoPago estado = elegirEnum("Estado del pago:", EstadoPago.values(), EstadoPago.PAGADO, true);

        Pago pago = repository.insertarPago(new Pago(socio, monto, fecha, metodo, estado));
        out.println("Pago #" + pago.getId() + " registrado para " + socio.getNombreCompleto()
                + " por " + Formato.moneda(monto) + " y guardado en MySQL.");
        return pago;
    }

    private void editarPago() throws ValidacionException {
        listarPagos(repository.listarPagos());
        int id = lector.leerEntero("ID del pago a editar: ");
        Pago actual = repository.buscarPagoPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el pago #" + id + "."));
        out.println("Presiona Enter para conservar el valor actual.");
        Socio socio = elegirSocioConDefecto(actual.getSocio());
        double monto = lector.leerMonto("Monto", actual.getMonto());
        LocalDate fecha = lector.leerFecha("Fecha de pago (dd-MM-yyyy)", actual.getFechaPago());
        Validador.validarFechaNoFutura(fecha, "fecha de pago");
        MetodoPago metodo = elegirEnum("Método de pago:", MetodoPago.values(), actual.getMetodoPago(), true);
        EstadoPago estado = elegirEnum("Estado del pago:", EstadoPago.values(), actual.getEstado(), true);

        Pago actualizado = new Pago(actual.getId(), socio, monto, fecha, metodo, estado);
        if (!repository.actualizarPago(actualizado)) {
            throw new ValidacionException("El pago ya no existe en la base de datos.");
        }
        out.println("Pago #" + id + " actualizado y guardado en MySQL.");
    }

    private void eliminarPago() throws ValidacionException {
        listarPagos(repository.listarPagos());
        int id = lector.leerEntero("ID del pago a eliminar: ");
        Pago pago = repository.buscarPagoPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe el pago #" + id + "."));
        if (!lector.confirmar("¿Eliminar el pago #" + id + " de " + pago.getSocio().getNombreCompleto() + "?")) {
            out.println("Operación cancelada.");
            return;
        }
        if (repository.eliminarPago(id)) {
            out.println("Pago #" + id + " eliminado de MySQL.");
        } else {
            throw new ValidacionException("El pago no existe o ya fue eliminado.");
        }
    }

    // ------------------------------------------------------------------
    // Asistencias
    // ------------------------------------------------------------------

    private void menuAsistencias() {
        int opcion;
        do {
            out.println();
            out.println("--- ASISTENCIAS ---");
            out.println("1. Listar todas las asistencias");
            out.println("2. Listar asistencias de un socio");
            out.println("3. Registrar asistencia a un socio");
            out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> {
                        List<Asistencia> asistencias = repository.listarAsistencias();
                        imprimirTabla(encabezadosAsistencias(), filasAsistencias(asistencias));
                        out.println("Total: " + asistencias.size() + " asistencias.");
                    }
                    case 2 -> verAsistenciasDeSocio();
                    case 3 -> registrarAsistenciaA(elegirSocio("Registrar asistencia"));
                    case 0 -> out.println("Volviendo al menú principal...");
                    default -> out.println("Opción no válida.");
                }
            } catch (ValidacionException e) {
                out.println("  [Validación] " + e.getMessage());
            } catch (PersistenciaException e) {
                out.println("  [Base de datos] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private List<String> encabezadosAsistencias() {
        return List.of("ID", "Socio", "RUT", "Fecha", "Hora entrada");
    }

    private List<List<String>> filasAsistencias(List<Asistencia> asistencias) {
        List<List<String>> filas = new ArrayList<>();
        for (Asistencia asistencia : asistencias) {
            filas.add(List.of(
                    String.valueOf(asistencia.getId()),
                    asistencia.getSocio().getNombreCompleto(),
                    Formato.rut(asistencia.getSocio().getRut()),
                    Formato.fecha(asistencia.getFecha()),
                    Formato.hora(asistencia.getHoraEntrada())
            ));
        }
        return filas;
    }

    private void verAsistenciasDeSocio() throws ValidacionException {
        Socio socio = elegirSocio("Ver asistencias de socio");
        List<Asistencia> asistencias = repository.listarAsistencias().stream()
                .filter(asistencia -> asistencia.getSocio().getId() == socio.getId())
                .toList();
        out.println("Asistencias de " + socio.getNombreCompleto() + ":");
        imprimirTabla(encabezadosAsistencias(), filasAsistencias(asistencias));
        out.println("Total: " + asistencias.size() + " asistencias.");
    }

    private void registrarAsistenciaA(Socio socio) throws ValidacionException {
        if (!socio.isActivo()) {
            throw new ValidacionException("Solo se puede registrar asistencia a socios activos. Estado actual: "
                    + socio.getEstado() + ".");
        }
        Asistencia asistencia = repository.registrarAsistencia(socio);
        out.println("Asistencia #" + asistencia.getId() + " registrada para " + socio.getNombreCompleto()
                + " el " + Formato.fecha(asistencia.getFecha())
                + " a las " + Formato.hora(asistencia.getHoraEntrada())
                + " y guardada en MySQL.");
    }

    // ------------------------------------------------------------------
    // Entrenadores
    // ------------------------------------------------------------------

    private void menuEntrenadores() {
        int opcion;
        do {
            out.println();
            out.println("--- ENTRENADORES ---");
            out.println("1. Listar entrenadores");
            out.println("2. Buscar entrenador por RUT");
            out.println("3. Agregar entrenador");
            out.println("4. Editar entrenador");
            out.println("5. Eliminar entrenador");
            out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> listarEntrenadores();
                    case 2 -> buscarEntrenadorPorRut();
                    case 3 -> agregarEntrenador();
                    case 4 -> editarEntrenador();
                    case 5 -> eliminarEntrenador();
                    case 0 -> out.println("Volviendo al menú principal...");
                    default -> out.println("Opción no válida.");
                }
            } catch (ValidacionException e) {
                out.println("  [Validación] " + e.getMessage());
            } catch (PersistenciaException e) {
                out.println("  [Base de datos] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void listarEntrenadores() {
        List<Entrenador> entrenadores = repository.listarEntrenadores();
        imprimirTablaEntrenadores(entrenadores);
        out.println("Total: " + entrenadores.size() + " entrenadores.");
    }

    private void buscarEntrenadorPorRut() throws ValidacionException {
        Entrenador entrenador = elegirEntrenador("Buscar entrenador");
        imprimirEntrenadorDetalle(entrenador);
    }

    private void imprimirEntrenadorDetalle(Entrenador entrenador) {
        out.println("Entrenador #" + entrenador.getId() + ": " + entrenador.getNombreCompleto()
                + " (" + Formato.rut(entrenador.getRut()) + ")");
        out.println("  Especialidad: " + valorSeguro(entrenador.getEspecialidad())
                + " | Email: " + valorSeguro(entrenador.getEmail())
                + " | Teléfono: " + valorSeguro(entrenador.getTelefono()));
    }

    private void imprimirTablaEntrenadores(List<Entrenador> entrenadores) {
        List<List<String>> filas = new ArrayList<>();
        for (Entrenador entrenador : entrenadores) {
            filas.add(List.of(
                    String.valueOf(entrenador.getId()),
                    Formato.rut(entrenador.getRut()),
                    entrenador.getNombreCompleto(),
                    valorSeguro(entrenador.getEspecialidad()),
                    valorSeguro(entrenador.getEmail()),
                    valorSeguro(entrenador.getTelefono())
            ));
        }
        imprimirTabla(List.of("ID", "RUT", "Nombre", "Especialidad", "Email", "Teléfono"), filas);
    }

    private void agregarEntrenador() throws ValidacionException {
        String rut = Validador.validarRut(lector.leerLinea("RUT (ej. 12345678-5): "));
        if (repository.existeRutEntrenador(rut, null)) {
            throw new ValidacionException("El RUT " + Formato.rut(rut) + " ya está registrado.");
        }
        String nombres = Validador.validarNombre(lector.leerLinea("Nombres: "), "nombres");
        String apellidos = Validador.validarNombre(lector.leerLinea("Apellidos: "), "apellidos");
        String especialidad = lector.leerLinea("Especialidad (opcional): ");
        Validador.validarLongitud(especialidad, "especialidad", 80);
        String email = Validador.validarEmail(lector.leerLinea("Email (opcional): "));
        String telefono = Validador.validarTelefono(lector.leerLinea("Teléfono (opcional): "));

        Entrenador entrenador = repository.insertarEntrenador(
                new Entrenador(rut, nombres, apellidos, email, telefono, especialidad));
        out.println("Entrenador #" + entrenador.getId() + " registrado y guardado en MySQL.");
    }

    private void editarEntrenador() throws ValidacionException {
        Entrenador entrenador = elegirEntrenador("Editar entrenador");
        out.println("Presiona Enter para conservar el valor actual.");
        String rut = Validador.validarRut(textoConDefecto("RUT", Formato.rut(entrenador.getRut())));
        if (repository.existeRutEntrenador(rut, entrenador.getId())) {
            throw new ValidacionException("El RUT " + Formato.rut(rut) + " ya está registrado.");
        }
        String nombres = Validador.validarNombre(textoConDefecto("Nombres", entrenador.getNombres()), "nombres");
        String apellidos = Validador.validarNombre(textoConDefecto("Apellidos", entrenador.getApellidos()), "apellidos");
        String especialidad = textoConDefecto("Especialidad",
                entrenador.getEspecialidad() == null ? "" : entrenador.getEspecialidad());
        Validador.validarLongitud(especialidad, "especialidad", 80);
        String emailActual = entrenador.getEmail() == null ? "" : entrenador.getEmail();
        String email = Validador.validarEmail(textoConDefecto("Email", emailActual));
        String telefonoActual = entrenador.getTelefono() == null ? "" : entrenador.getTelefono();
        String telefono = Validador.validarTelefono(textoConDefecto("Teléfono", telefonoActual));

        Entrenador actualizado = new Entrenador(entrenador.getId(), rut, nombres, apellidos,
                email, telefono, especialidad);
        if (!repository.actualizarEntrenador(actualizado)) {
            throw new ValidacionException("El entrenador ya no existe en la base de datos.");
        }
        out.println("Entrenador #" + entrenador.getId() + " actualizado y guardado en MySQL.");
    }

    private void eliminarEntrenador() throws ValidacionException {
        Entrenador entrenador = elegirEntrenador("Eliminar entrenador");
        if (!lector.confirmar("¿Eliminar a " + entrenador.getNombreCompleto() + "?")) {
            out.println("Operación cancelada.");
            return;
        }
        if (repository.eliminarEntrenador(entrenador.getId())) {
            out.println("Entrenador #" + entrenador.getId() + " eliminado de MySQL.");
        } else {
            throw new ValidacionException("El entrenador no existe o ya fue eliminado.");
        }
    }

    // ------------------------------------------------------------------
    // Reportes
    // ------------------------------------------------------------------

    private void menuReportes() {
        int opcion;
        do {
            out.println();
            out.println("--- REPORTES ---");
            out.println("1. Socios agrupados por membresía");
            out.println("2. Ingresos agrupados por mes");
            out.println("3. Socios con membresía por vencer");
            out.println("4. Historial de asistencias");
            out.println("5. Exportar un reporte a CSV");
            out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> mostrarReportePorMembresia();
                    case 2 -> mostrarReporteIngresos();
                    case 3 -> mostrarReportePorVencer();
                    case 4 -> mostrarReporteAsistencias();
                    case 5 -> exportarReporteCsv();
                    case 0 -> out.println("Volviendo al menú principal...");
                    default -> out.println("Opción no válida.");
                }
            } catch (ValidacionException e) {
                out.println("  [Validación] " + e.getMessage());
            } catch (PersistenciaException e) {
                out.println("  [Base de datos] " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void mostrarReportePorMembresia() {
        List<String> encabezados = encabezadosReportePorMembresia();
        List<List<String>> filas = filasReportePorMembresia();
        imprimirTabla(encabezados, filas);
        double total = repository.generarReportePorMembresia().stream()
                .mapToDouble(r -> r.getIngresoMensualEstimado()).sum();
        int socios = repository.generarReportePorMembresia().stream()
                .mapToInt(r -> r.getCantidadSocios()).sum();
        out.println("Total socios: " + socios + " | Ingreso mensual estimado: " + Formato.moneda(total));
    }

    private List<String> encabezadosReportePorMembresia() {
        return List.of("Membresía", "Tipo", "Cantidad socios", "Ingreso mensual estimado");
    }

    private List<List<String>> filasReportePorMembresia() {
        return repository.generarReportePorMembresia().stream()
                .map(r -> List.of(
                        r.getMembresia(),
                        r.getTipo(),
                        String.valueOf(r.getCantidadSocios()),
                        Formato.moneda(r.getIngresoMensualEstimado())))
                .toList();
    }

    private void mostrarReporteIngresos() {
        imprimirTabla(encabezadosReporteIngresos(), filasReporteIngresos());
        out.println("Total histórico recaudado: " + Formato.moneda(repository.totalIngresosHistoricos()));
    }

    private List<String> encabezadosReporteIngresos() {
        return List.of("Mes", "Cantidad pagos", "Total recaudado");
    }

    private List<List<String>> filasReporteIngresos() {
        return repository.generarReporteIngresosPorMes().stream()
                .map(r -> List.of(
                        Formato.mes(r.getPeriodo()),
                        String.valueOf(r.getCantidadPagos()),
                        Formato.moneda(r.getTotal())))
                .toList();
    }

    private void mostrarReportePorVencer() throws ValidacionException {
        int dias = lector.leerEntero("Días hacia adelante [30]: ", 30);
        Validador.validarRango(dias, 1, 365, "días");
        imprimirTabla(encabezadosReportePorVencer(), filasReportePorVencer(dias));
        out.println("Socios activos por vencer en " + dias + " días: "
                + repository.obtenerSociosPorVencer(dias).size());
    }

    private List<String> encabezadosReportePorVencer() {
        return List.of("ID", "Socio", "RUT", "Membresía", "Vencimiento", "Días restantes", "Estado");
    }

    private List<List<String>> filasReportePorVencer(int dias) {
        return repository.obtenerSociosPorVencer(dias).stream()
                .map(socio -> List.of(
                        String.valueOf(socio.getId()),
                        socio.getNombreCompleto(),
                        Formato.rut(socio.getRut()),
                        socio.getMembresia().getNombre(),
                        Formato.fecha(socio.getFechaVencimiento()),
                        FechaUtil.textoDiasRestantes(socio.getFechaVencimiento()),
                        socio.getEstado().toString()))
                .toList();
    }

    private void mostrarReporteAsistencias() {
        List<Asistencia> asistencias = repository.listarAsistencias();
        imprimirTabla(encabezadosAsistencias(), filasAsistencias(asistencias));
        out.println("Total de asistencias registradas: " + asistencias.size());
    }

    private void exportarReporteCsv() throws ValidacionException {
        out.println("1) Socios por membresía");
        out.println("2) Ingresos por mes");
        out.println("3) Socios por vencer");
        out.println("4) Asistencias");
        int opcion = lector.leerEntero("Reporte a exportar: ");
        String nombre;
        List<String> encabezados;
        List<List<String>> filas;
        switch (opcion) {
            case 1 -> {
                nombre = "socios-por-membresia";
                encabezados = encabezadosReportePorMembresia();
                filas = filasReportePorMembresia();
            }
            case 2 -> {
                nombre = "ingresos-por-mes";
                encabezados = encabezadosReporteIngresos();
                filas = filasReporteIngresos();
            }
            case 3 -> {
                int dias = lector.leerEntero("Días hacia adelante [30]: ", 30);
                Validador.validarRango(dias, 1, 365, "días");
                nombre = "membresias-por-vencer";
                encabezados = encabezadosReportePorVencer();
                filas = filasReportePorVencer(dias);
            }
            case 4 -> {
                nombre = "asistencias";
                encabezados = encabezadosAsistencias();
                filas = filasAsistencias(repository.listarAsistencias());
            }
            default -> throw new ValidacionException("Opción de reporte no válida.");
        }
        String rutaTexto = lector.leerLinea("Archivo de destino [reportes/" + nombre + ".csv]: ");
        Path destino = Path.of(rutaTexto.isEmpty() ? "reportes/" + nombre + ".csv" : rutaTexto);
        try {
            CsvUtil.escribir(destino, encabezados, filas);
            out.println("Reporte exportado a " + destino.toAbsolutePath());
        } catch (IOException e) {
            out.println("No se pudo escribir el archivo CSV: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Selección y utilidades
    // ------------------------------------------------------------------

    private Socio elegirSocio(String accion) throws ValidacionException {
        String rut = Validador.validarRut(lector.leerLinea(accion + " - RUT del socio (ej. 12345678-5): "));
        return repository.buscarSocioPorRut(rut)
                .orElseThrow(() -> new ValidacionException("No existe un socio con RUT " + Formato.rut(rut) + "."));
    }

    private Socio elegirSocioConDefecto(Socio actual) throws ValidacionException {
        String texto = lector.leerLinea("RUT del socio [" + Formato.rut(actual.getRut()) + "]: ");
        if (texto.isEmpty()) {
            return actual;
        }
        String rut = Validador.validarRut(texto);
        return repository.buscarSocioPorRut(rut)
                .orElseThrow(() -> new ValidacionException("No existe un socio con RUT " + Formato.rut(rut) + "."));
    }

    private Entrenador elegirEntrenador(String accion) throws ValidacionException {
        String rut = Validador.validarRut(lector.leerLinea(accion + " - RUT del entrenador: "));
        return repository.buscarEntrenadorPorRut(rut)
                .orElseThrow(() -> new ValidacionException("No existe un entrenador con RUT "
                        + Formato.rut(rut) + "."));
    }

    private Membresia elegirMembresia(Membresia actual) throws ValidacionException {
        List<Membresia> membresias = repository.listarMembresias();
        if (membresias.isEmpty()) {
            throw new ValidacionException("No hay membresías registradas. Crea una primero.");
        }
        out.println("Membresías disponibles:");
        for (Membresia membresia : membresias) {
            out.println("  " + membresia.getId() + ") " + membresia.getNombre()
                    + " (" + membresia.getTipo() + ") - "
                    + Formato.moneda(membresia.calcularPrecioFinal()));
        }
        String etiqueta = actual == null
                ? "ID de membresía: "
                : "ID de membresía [" + actual.getId() + "]: ";
        while (true) {
            String texto = lector.leerLinea(etiqueta);
            if (texto.isEmpty() && actual != null) {
                return actual;
            }
            try {
                int id = Integer.parseInt(texto);
                for (Membresia membresia : membresias) {
                    if (membresia.getId() == id) {
                        return membresia;
                    }
                }
                out.println("  No existe una membresía con ese ID.");
            } catch (NumberFormatException e) {
                out.println("  Ingresa un número de ID válido.");
            }
        }
    }

    private <E extends Enum<E>> E elegirEnum(String titulo, E[] opciones, E defecto, boolean permitirDefecto) {
        while (true) {
            out.println(titulo);
            for (int i = 0; i < opciones.length; i++) {
                out.println("  " + (i + 1) + ". " + opciones[i]);
            }
            String sufijo = defecto != null && permitirDefecto ? " [" + defecto + "]" : "";
            String texto = lector.leerLinea("Opción" + sufijo + ": ");
            if (texto.isEmpty() && defecto != null && permitirDefecto) {
                return defecto;
            }
            try {
                int indice = Integer.parseInt(texto);
                if (indice >= 1 && indice <= opciones.length) {
                    return opciones[indice - 1];
                }
            } catch (NumberFormatException ignored) {
                // Se informa el error abajo.
            }
            out.println("  Opción no válida.");
        }
    }

    private String textoConDefecto(String etiqueta, String actual) {
        String visible = actual == null || actual.isBlank() ? "-" : actual;
        String texto = lector.leerLinea(etiqueta + " [" + visible + "]: ");
        return texto.isEmpty() ? (actual == null ? "" : actual) : texto;
    }

    private String valorSeguro(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }

    private boolean contiene(String valor, String criterio) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(criterio);
    }

    private void imprimirTabla(List<String> encabezados, List<List<String>> filas) {
        int columnas = encabezados.size();
        int[] anchos = new int[columnas];
        for (int i = 0; i < columnas; i++) {
            anchos[i] = encabezados.get(i).length();
        }
        for (List<String> fila : filas) {
            for (int i = 0; i < columnas && i < fila.size(); i++) {
                String valor = fila.get(i) == null ? "" : fila.get(i);
                anchos[i] = Math.max(anchos[i], valor.length());
            }
        }
        String separador = construirSeparador(anchos);
        out.println(separador);
        imprimirFila(encabezados, anchos);
        out.println(separador);
        for (List<String> fila : filas) {
            imprimirFila(fila, anchos);
        }
        out.println(separador);
        if (filas.isEmpty()) {
            out.println("(sin registros)");
        }
    }

    private String construirSeparador(int[] anchos) {
        StringBuilder separador = new StringBuilder();
        for (int ancho : anchos) {
            separador.append("-".repeat(ancho + 2)).append(' ');
        }
        return separador.toString().stripTrailing();
    }

    private void imprimirFila(List<String> valores, int[] anchos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < anchos.length; i++) {
            String valor = i < valores.size() && valores.get(i) != null ? valores.get(i) : "";
            linea.append(valor).append(" ".repeat(Math.max(0, anchos[i] - valor.length() + 1)));
        }
        out.println(linea.toString().stripTrailing());
    }
}
