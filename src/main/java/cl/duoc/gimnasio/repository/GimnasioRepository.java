package cl.duoc.gimnasio.repository;

import cl.duoc.gimnasio.dao.AsistenciaDAO;
import cl.duoc.gimnasio.dao.EntrenadorDAO;
import cl.duoc.gimnasio.dao.MembresiaDAO;
import cl.duoc.gimnasio.dao.PagoDAO;
import cl.duoc.gimnasio.dao.SocioDAO;
import cl.duoc.gimnasio.dao.impl.AsistenciaDAOImpl;
import cl.duoc.gimnasio.dao.impl.EntrenadorDAOImpl;
import cl.duoc.gimnasio.dao.impl.MembresiaDAOImpl;
import cl.duoc.gimnasio.dao.impl.PagoDAOImpl;
import cl.duoc.gimnasio.dao.impl.SocioDAOImpl;
import cl.duoc.gimnasio.dto.ReporteIngresoMes;
import cl.duoc.gimnasio.dto.ReporteMembresia;
import cl.duoc.gimnasio.model.Asistencia;
import cl.duoc.gimnasio.model.Entrenador;
import cl.duoc.gimnasio.model.EstadoPago;
import cl.duoc.gimnasio.model.Membresia;
import cl.duoc.gimnasio.model.Pago;
import cl.duoc.gimnasio.model.Socio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio central. Los controladores solo interactúan con esta clase;
 * las implementaciones DAO quedan encapsuladas aquí.
 */
public class GimnasioRepository {

    private final SocioDAO socioDAO;
    private final MembresiaDAO membresiaDAO;
    private final PagoDAO pagoDAO;
    private final EntrenadorDAO entrenadorDAO;
    private final AsistenciaDAO asistenciaDAO;

    public GimnasioRepository() {
        this(new SocioDAOImpl(), new MembresiaDAOImpl(), new PagoDAOImpl(),
                new EntrenadorDAOImpl(), new AsistenciaDAOImpl());
    }

    /**
     * Constructor con inyección de dependencias para pruebas o futuras implementaciones.
     */
    public GimnasioRepository(SocioDAO socioDAO, MembresiaDAO membresiaDAO, PagoDAO pagoDAO,
                              EntrenadorDAO entrenadorDAO, AsistenciaDAO asistenciaDAO) {
        this.socioDAO = socioDAO;
        this.membresiaDAO = membresiaDAO;
        this.pagoDAO = pagoDAO;
        this.entrenadorDAO = entrenadorDAO;
        this.asistenciaDAO = asistenciaDAO;
    }

    // ---------------------------------------------------------------------
    // Socios
    // ---------------------------------------------------------------------

    public List<Socio> listarSocios() {
        return socioDAO.listar();
    }

    public Optional<Socio> buscarSocioPorId(int id) {
        return socioDAO.buscarPorId(id);
    }

    public Optional<Socio> buscarSocioPorRut(String rut) {
        return socioDAO.buscarPorRut(rut);
    }

    public boolean existeRutSocio(String rut, Integer idExcluir) {
        return socioDAO.buscarPorRut(rut)
                .filter(socio -> idExcluir == null || socio.getId() != idExcluir)
                .isPresent();
    }

    public Socio insertarSocio(Socio socio) {
        return socioDAO.insertar(socio);
    }

    public boolean actualizarSocio(Socio socio) {
        return socioDAO.actualizar(socio);
    }

    public boolean eliminarSocio(int id) {
        return socioDAO.eliminar(id);
    }

    public List<Socio> listarSociosActivos() {
        return socioDAO.listar().stream()
                .filter(Socio::isActivo)
                .toList();
    }

    public List<Socio> obtenerSociosPorVencer(int dias) {
        LocalDate hoy = LocalDate.now();
        return socioDAO.listar().stream()
                .filter(Socio::isActivo)
                .filter(socio -> {
                    LocalDate vencimiento = socio.getFechaVencimiento();
                    return vencimiento != null
                            && !vencimiento.isBefore(hoy)
                            && !vencimiento.isAfter(hoy.plusDays(dias));
                })
                .sorted(Comparator.comparing(Socio::getFechaVencimiento))
                .toList();
    }

    // ---------------------------------------------------------------------
    // Membresías
    // ---------------------------------------------------------------------

    public List<Membresia> listarMembresias() {
        return membresiaDAO.listar();
    }

    public Optional<Membresia> buscarMembresiaPorId(int id) {
        return membresiaDAO.buscarPorId(id);
    }

    public Membresia insertarMembresia(Membresia membresia) {
        return membresiaDAO.insertar(membresia);
    }

    public boolean actualizarMembresia(Membresia membresia) {
        return membresiaDAO.actualizar(membresia);
    }

    public boolean eliminarMembresia(int id) {
        return membresiaDAO.eliminar(id);
    }

    // ---------------------------------------------------------------------
    // Pagos
    // ---------------------------------------------------------------------

    public List<Pago> listarPagos() {
        return pagoDAO.listar();
    }

    public Optional<Pago> buscarPagoPorId(int id) {
        return pagoDAO.buscarPorId(id);
    }

    public Pago insertarPago(Pago pago) {
        return pagoDAO.insertar(pago);
    }

    public boolean actualizarPago(Pago pago) {
        return pagoDAO.actualizar(pago);
    }

    public boolean eliminarPago(int id) {
        return pagoDAO.eliminar(id);
    }

    public double totalIngresosMesActual() {
        YearMonth mesActual = YearMonth.now();
        return pagoDAO.listar().stream()
                .filter(pago -> pago.getEstado() == EstadoPago.PAGADO)
                .filter(pago -> YearMonth.from(pago.getFechaPago()).equals(mesActual))
                .mapToDouble(Pago::getMonto)
                .sum();
    }

    // ---------------------------------------------------------------------
    // Entrenadores
    // ---------------------------------------------------------------------

    public List<Entrenador> listarEntrenadores() {
        return entrenadorDAO.listar();
    }

    public Optional<Entrenador> buscarEntrenadorPorRut(String rut) {
        return entrenadorDAO.buscarPorRut(rut);
    }

    public boolean existeRutEntrenador(String rut, Integer idExcluir) {
        return entrenadorDAO.buscarPorRut(rut)
                .filter(entrenador -> idExcluir == null || entrenador.getId() != idExcluir)
                .isPresent();
    }

    public Entrenador insertarEntrenador(Entrenador entrenador) {
        return entrenadorDAO.insertar(entrenador);
    }

    public boolean actualizarEntrenador(Entrenador entrenador) {
        return entrenadorDAO.actualizar(entrenador);
    }

    public boolean eliminarEntrenador(int id) {
        return entrenadorDAO.eliminar(id);
    }

    // ---------------------------------------------------------------------
    // Asistencias
    // ---------------------------------------------------------------------

    public List<Asistencia> listarAsistencias() {
        return asistenciaDAO.listar();
    }

    public Asistencia registrarAsistencia(Socio socio) {
        Asistencia asistencia = new Asistencia(
                socio,
                LocalDate.now(),
                LocalTime.now().withNano(0)
        );
        return asistenciaDAO.insertar(asistencia);
    }

    // ---------------------------------------------------------------------
    // Reportes (uso de colecciones y streams)
    // ---------------------------------------------------------------------

    /**
     * Agrupa los socios por membresía y calcula el ingreso mensual estimado.
     */
    public List<ReporteMembresia> generarReportePorMembresia() {
        List<Socio> socios = socioDAO.listar();
        Map<Integer, List<Socio>> agrupados = socios.stream()
                .collect(Collectors.groupingBy(socio -> socio.getMembresia().getId()));

        List<ReporteMembresia> reporte = new ArrayList<>();
        for (List<Socio> grupo : agrupados.values()) {
            Membresia membresia = grupo.get(0).getMembresia();
            double ingresoMensual = grupo.stream()
                    .mapToDouble(socio -> socio.getMembresia().getPrecioMensualEquivalente())
                    .sum();
            reporte.add(new ReporteMembresia(
                    membresia.getNombre(),
                    membresia.getTipo().toString(),
                    grupo.size(),
                    ingresoMensual
            ));
        }
        reporte.sort(Comparator.comparing(ReporteMembresia::getTipo)
                .thenComparing(ReporteMembresia::getMembresia));
        return reporte;
    }

    /**
     * Agrupa los pagos pagados por mes y calcula el total recaudado.
     */
    public List<ReporteIngresoMes> generarReporteIngresosPorMes() {
        Map<YearMonth, List<Pago>> agrupados = pagoDAO.listar().stream()
                .filter(pago -> pago.getEstado() == EstadoPago.PAGADO)
                .collect(Collectors.groupingBy(pago -> YearMonth.from(pago.getFechaPago())));

        return agrupados.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entrada -> new ReporteIngresoMes(
                        entrada.getKey(),
                        entrada.getValue().size(),
                        entrada.getValue().stream().mapToDouble(Pago::getMonto).sum()
                ))
                .toList();
    }

    /**
     * Total histórico recaudado por pagos en estado PAGADO.
     */
    public double totalIngresosHistoricos() {
        return pagoDAO.listar().stream()
                .filter(pago -> pago.getEstado() == EstadoPago.PAGADO)
                .mapToDouble(Pago::getMonto)
                .sum();
    }
}
