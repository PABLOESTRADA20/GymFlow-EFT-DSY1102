package cl.gymflow.gimnasio.dao;

import cl.gymflow.gimnasio.model.Socio;

import java.util.Optional;

public interface SocioDAO extends GenericDAO<Socio> {

    Optional<Socio> buscarPorRut(String rut);
}
