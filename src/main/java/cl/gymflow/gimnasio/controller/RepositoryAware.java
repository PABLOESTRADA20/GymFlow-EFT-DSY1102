package cl.gymflow.gimnasio.controller;

import cl.gymflow.gimnasio.repository.GimnasioRepository;

/**
 * Permite inyectar el repositorio en los controladores que carga MainController.
 */
public interface RepositoryAware {

    void setRepository(GimnasioRepository repository);
}
