package cl.duoc.gimnasio.controller;

import cl.duoc.gimnasio.repository.GimnasioRepository;

/**
 * Permite inyectar el repositorio en los controladores que carga MainController.
 */
public interface RepositoryAware {

    void setRepository(GimnasioRepository repository);
}
