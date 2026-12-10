package ec.edu.monster.datos;

import ec.edu.monster.modelos.AgenciaDTO;
import java.util.List;

/**
 * Repositorio de agencias (sucursales con ubicacion geografica).
 *
 * <p>Es un puerto (interfaz) para que las pruebas unitarias usen un doble.
 */
public interface IAgenciaDAO {

    /**
     * Lista las agencias ACTIVAS, ordenadas por codigo.
     *
     * @return lista de agencias (vacia si no hay ninguna activa)
     */
    List<AgenciaDTO> listarActivas();
}
