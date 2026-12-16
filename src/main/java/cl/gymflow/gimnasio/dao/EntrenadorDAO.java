package cl.gymflow.gimnasio.dao;

import cl.gymflow.gimnasio.model.Entrenador;

import java.util.Optional;

public interface EntrenadorDAO extends GenericDAO<Entrenador> {

    Optional<Entrenador> buscarPorRut(String rut);
}
