package cl.gymflow.gimnasio.dao.memoria;

import cl.gymflow.gimnasio.dao.EntrenadorDAO;
import cl.gymflow.gimnasio.model.Entrenador;

import java.util.Optional;

/**
 * DAO de entrenadores en memoria para pruebas sin base de datos.
 */
public class EntrenadorDAOMemoria extends GenericDAOMemoria<Entrenador> implements EntrenadorDAO {

    public EntrenadorDAOMemoria() {
        super(Entrenador::getId, Entrenador::setId);
    }

    @Override
    public Optional<Entrenador> buscarPorRut(String rut) {
        return listar().stream()
                .filter(entrenador -> entrenador.getRut().equalsIgnoreCase(rut))
                .findFirst();
    }
}
