package cl.duoc.gimnasio.dao.memoria;

import cl.duoc.gimnasio.dao.PagoDAO;
import cl.duoc.gimnasio.model.Pago;

/**
 * DAO de pagos en memoria para pruebas sin base de datos.
 */
public class PagoDAOMemoria extends GenericDAOMemoria<Pago> implements PagoDAO {

    public PagoDAOMemoria() {
        super(Pago::getId, Pago::setId);
    }
}
