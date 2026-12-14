package cl.duoc.gimnasio.dao;

import cl.duoc.gimnasio.model.Entrenador;

import java.util.Optional;

public interface EntrenadorDAO extends GenericDAO<Entrenador> {

    Optional<Entrenador> buscarPorRut(String rut);
}
