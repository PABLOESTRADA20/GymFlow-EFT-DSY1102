package cl.gymflow.gimnasio.dao;

import cl.gymflow.gimnasio.model.Asistencia;

import java.util.List;

public interface AsistenciaDAO extends GenericDAO<Asistencia> {

    List<Asistencia> listarPorSocio(int idSocio);
}
