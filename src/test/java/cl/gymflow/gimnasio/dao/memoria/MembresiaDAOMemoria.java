package cl.gymflow.gimnasio.dao.memoria;

import cl.gymflow.gimnasio.dao.MembresiaDAO;
import cl.gymflow.gimnasio.model.Membresia;

/**
 * DAO de membresías en memoria para pruebas sin base de datos.
 */
public class MembresiaDAOMemoria extends GenericDAOMemoria<Membresia> implements MembresiaDAO {

    public MembresiaDAOMemoria() {
        super(Membresia::getId, Membresia::setId);
    }
}
