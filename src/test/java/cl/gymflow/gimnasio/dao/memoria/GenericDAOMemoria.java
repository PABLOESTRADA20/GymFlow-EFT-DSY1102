package cl.gymflow.gimnasio.dao.memoria;

import cl.gymflow.gimnasio.dao.GenericDAO;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Implementación en memoria de {@link GenericDAO} para pruebas unitarias.
 *
 * Permite ejecutar el repositorio y sus reglas de negocio sin base de datos.
 * Es la segunda implementación que demuestra la sustituibilidad del contrato DAO.
 */
abstract class GenericDAOMemoria<T> implements GenericDAO<T> {

    private final List<T> datos = new ArrayList<>();
    private final Function<T, Integer> obtenerId;
    private final BiConsumer<T, Integer> asignarId;
    private int siguienteId = 1;

    protected GenericDAOMemoria(Function<T, Integer> obtenerId,
                                BiConsumer<T, Integer> asignarId) {
        this.obtenerId = obtenerId;
        this.asignarId = asignarId;
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(datos);
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return datos.stream()
                .filter(dato -> obtenerId.apply(dato) == id)
                .findFirst();
    }

    @Override
    public T insertar(T entidad) {
        asignarId.accept(entidad, siguienteId++);
        datos.add(entidad);
        return entidad;
    }

    @Override
    public boolean actualizar(T entidad) {
        int id = obtenerId.apply(entidad);
        for (int i = 0; i < datos.size(); i++) {
            if (obtenerId.apply(datos.get(i)) == id) {
                datos.set(i, entidad);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean eliminar(int id) {
        return datos.removeIf(dato -> obtenerId.apply(dato) == id);
    }
}
