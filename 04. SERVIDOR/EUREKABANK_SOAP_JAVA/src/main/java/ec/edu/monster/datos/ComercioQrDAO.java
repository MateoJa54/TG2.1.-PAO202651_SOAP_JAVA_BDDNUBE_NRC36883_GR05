package ec.edu.monster.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repositorio JDBC de codigos QR de comercios.
 */
public class ComercioQrDAO implements IComercioQrDAO {

    private static final String CONSULTA_POR_TOKEN =
            "SELECT q.chr_qrtoken, q.vch_nombre, q.vch_estado, q.dtt_expiracion, "
            + "q.chr_cuencodigo, c.chr_monecodigo "
            + "FROM comercio_qr q "
            + "JOIN cuenta c ON c.chr_cuencodigo = q.chr_cuencodigo "
            + "WHERE q.chr_qrtoken = ?";

    private final ProveedorConexion proveedor;

    /**
     * Constructor por defecto: usa la configuracion del entorno.
     */
    public ComercioQrDAO() {
        this(new ProveedorConexion());
    }

    /**
     * @param proveedor proveedor de conexiones
     */
    public ComercioQrDAO(ProveedorConexion proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public Optional<Registro> buscarPorToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try (Connection conexion = proveedor.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_POR_TOKEN)) {
            consulta.setString(1, token);
            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    Timestamp expiracion = resultado.getTimestamp("dtt_expiracion");
                    LocalDateTime fechaExpiracion = expiracion == null
                            ? null : expiracion.toLocalDateTime();
                    return Optional.of(new Registro(
                            resultado.getString("chr_qrtoken"),
                            resultado.getString("vch_nombre"),
                            resultado.getString("vch_estado"),
                            fechaExpiracion,
                            resultado.getString("chr_cuencodigo"),
                            resultado.getString("chr_monecodigo")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el codigo QR", e);
        }
        return Optional.empty();
    }
}
