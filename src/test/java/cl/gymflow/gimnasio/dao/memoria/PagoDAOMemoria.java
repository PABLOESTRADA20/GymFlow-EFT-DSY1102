package cl.gymflow.gimnasio.dao.memoria;

import cl.gymflow.gimnasio.dao.PagoDAO;
import cl.gymflow.gimnasio.model.Pago;

/**
 * DAO de pagos en memoria para pruebas sin base de datos.
 */
public class PagoDAOMemoria extends GenericDAOMemoria<Pago> implements PagoDAO {

    public PagoDAOMemoria() {
        super(Pago::getId, Pago::setId);
    }
}
