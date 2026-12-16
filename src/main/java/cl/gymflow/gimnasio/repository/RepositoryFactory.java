package cl.gymflow.gimnasio.repository;

import cl.gymflow.gimnasio.dao.AsistenciaDAO;
import cl.gymflow.gimnasio.dao.EntrenadorDAO;
import cl.gymflow.gimnasio.dao.MembresiaDAO;
import cl.gymflow.gimnasio.dao.PagoDAO;
import cl.gymflow.gimnasio.dao.SocioDAO;
import cl.gymflow.gimnasio.dao.impl.AsistenciaDAOImpl;
import cl.gymflow.gimnasio.dao.impl.EntrenadorDAOImpl;
import cl.gymflow.gimnasio.dao.impl.MembresiaDAOImpl;
import cl.gymflow.gimnasio.dao.impl.PagoDAOImpl;
import cl.gymflow.gimnasio.dao.impl.SocioDAOImpl;

/**
 * Punto de composición de la aplicación.
 *
 * Es el único lugar que conoce las implementaciones JDBC concretas. El repositorio
 * recibe las interfaces DAO, de modo que puede sustituirse la persistencia (por
 * ejemplo, por una implementación en memoria) sin modificar la lógica de negocio.
 */
public final class RepositoryFactory {

    private RepositoryFactory() {
    }

    /**
     * Crea un repositorio con las implementaciones JDBC respaldadas por MariaDB/MySQL.
     */
    public static GimnasioRepository crear() {
        SocioDAO socioDAO = new SocioDAOImpl();
        MembresiaDAO membresiaDAO = new MembresiaDAOImpl();
        PagoDAO pagoDAO = new PagoDAOImpl();
        EntrenadorDAO entrenadorDAO = new EntrenadorDAOImpl();
        AsistenciaDAO asistenciaDAO = new AsistenciaDAOImpl();

        return new GimnasioRepository(socioDAO, membresiaDAO, pagoDAO,
                entrenadorDAO, asistenciaDAO);
    }
}
