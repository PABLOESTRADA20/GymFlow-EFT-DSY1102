package cl.duoc.gimnasio.dao.memoria;

import cl.duoc.gimnasio.dao.MembresiaDAO;
import cl.duoc.gimnasio.model.Membresia;

/**
 * DAO de membresías en memoria para pruebas sin base de datos.
 */
public class MembresiaDAOMemoria extends GenericDAOMemoria<Membresia> implements MembresiaDAO {

    public MembresiaDAOMemoria() {
        super(Membresia::getId, Membresia::setId);
    }
}
