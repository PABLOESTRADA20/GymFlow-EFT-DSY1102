package cl.duoc.gimnasio.dao;

import cl.duoc.gimnasio.model.Socio;

import java.util.Optional;

public interface SocioDAO extends GenericDAO<Socio> {

    Optional<Socio> buscarPorRut(String rut);
}
