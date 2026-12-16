package cl.gymflow.gimnasio.dao.memoria;

import cl.gymflow.gimnasio.dao.SocioDAO;
import cl.gymflow.gimnasio.model.Socio;

import java.util.Optional;

/**
 * DAO de socios en memoria para pruebas sin base de datos.
 */
public class SocioDAOMemoria extends GenericDAOMemoria<Socio> implements SocioDAO {

    public SocioDAOMemoria() {
        super(Socio::getId, Socio::setId);
    }

    @Override
    public Optional<Socio> buscarPorRut(String rut) {
        return listar().stream()
                .filter(socio -> socio.getRut().equalsIgnoreCase(rut))
                .findFirst();
    }
}
