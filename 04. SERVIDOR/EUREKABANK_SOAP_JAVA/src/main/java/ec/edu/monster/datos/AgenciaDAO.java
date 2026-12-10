package ec.edu.monster.datos;

import ec.edu.monster.modelos.AgenciaDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio JDBC de agencias: une {@code sucursal} con {@code ubicacion_sucursal}.
 */
public class AgenciaDAO implements IAgenciaDAO {

    private static final String CONSULTA_ACTIVAS =
            "SELECT s.chr_sucucodigo, s.vch_sucunombre, s.vch_sucuciudad, s.vch_sucudireccion, "
            + "u.vch_telefono, u.vch_horario, u.vch_servicios, u.dec_latitud, u.dec_longitud "
            + "FROM sucursal s "
            + "JOIN ubicacion_sucursal u ON u.chr_sucucodigo = s.chr_sucucodigo "
            + "WHERE u.vch_estado = 'ACTIVA' "
            + "ORDER BY s.chr_sucucodigo";

    private final ProveedorConexion proveedor;

    /**
     * Constructor por defecto: usa la configuracion del entorno.
     */
    public AgenciaDAO() {
        this(new ProveedorConexion());
    }

    /**
     * @param proveedor proveedor de conexiones
     */
    public AgenciaDAO(ProveedorConexion proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public List<AgenciaDTO> listarActivas() {
        List<AgenciaDTO> agencias = new ArrayList<>();
        try (Connection conexion = proveedor.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_ACTIVAS);
                ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                agencias.add(new AgenciaDTO(
                        resultado.getString("chr_sucucodigo"),
                        resultado.getString("vch_sucunombre"),
                        resultado.getString("vch_sucuciudad"),
                        resultado.getString("vch_sucudireccion"),
                        resultado.getString("vch_telefono"),
                        resultado.getString("vch_horario"),
                        resultado.getString("vch_servicios"),
                        resultado.getBigDecimal("dec_latitud"),
                        resultado.getBigDecimal("dec_longitud")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron listar las agencias", e);
        }
        return agencias;
    }
}
