package cl.gymflow.gimnasio.dao.memoria;

import cl.gymflow.gimnasio.dao.AsistenciaDAO;
import cl.gymflow.gimnasio.model.Asistencia;

import java.util.List;

/**
 * DAO de asistencias en memoria para pruebas sin base de datos.
 */
public class AsistenciaDAOMemoria extends GenericDAOMemoria<Asistencia> implements AsistenciaDAO {

    public AsistenciaDAOMemoria() {
        super(Asistencia::getId, Asistencia::setId);
    }

    @Override
    public List<Asistencia> listarPorSocio(int idSocio) {
        return listar().stream()
                .filter(asistencia -> asistencia.getSocio().getId() == idSocio)
                .toList();
    }
}
