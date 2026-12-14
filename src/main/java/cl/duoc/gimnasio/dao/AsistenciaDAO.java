package cl.duoc.gimnasio.dao;

import cl.duoc.gimnasio.model.Asistencia;

import java.util.List;

public interface AsistenciaDAO extends GenericDAO<Asistencia> {

    List<Asistencia> listarPorSocio(int idSocio);
}
