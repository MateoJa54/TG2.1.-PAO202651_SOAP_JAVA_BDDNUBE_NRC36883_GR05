package ec.edu.monster.datos;

import ec.edu.monster.modelos.PagoQrDTO;
import ec.edu.monster.utilidades.Codigos;
import ec.edu.monster.utilidades.FormatoDinero;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Repositorio JDBC de pagos QR (tabla {@code pago_qr}).
 */
public class PagoQrDAO implements IPagoQrDAO {

    private static final String CONSULTA_POR_CLAVE =
            "SELECT p.vch_referencia, p.chr_cuenorigen, p.chr_cuendestino, p.chr_qrtoken, "
            + "q.vch_nombre, p.dec_monto, p.chr_monecodigo, p.vch_estado, p.dtt_fecha "
            + "FROM pago_qr p "
            + "JOIN comercio_qr q ON q.chr_qrtoken = p.chr_qrtoken "
            + "WHERE p.vch_clave_idempotencia = ?";

    private static final String INSERCION =
            "INSERT INTO pago_qr (vch_referencia, chr_cuenorigen, chr_cuendestino, chr_qrtoken, "
            + "dec_monto, chr_monecodigo, vch_estado, vch_clave_idempotencia) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern(Codigos.FORMATO_FECHA_HORA);

    private final ProveedorConexion proveedor;

    /**
     * Constructor por defecto: usa la configuracion del entorno.
     */
    public PagoQrDAO() {
        this(new ProveedorConexion());
    }

    /**
     * @param proveedor proveedor de conexiones
     */
    public PagoQrDAO(ProveedorConexion proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public Optional<PagoQrDTO> buscarPorClave(String claveIdempotencia) {
        if (claveIdempotencia == null || claveIdempotencia.isBlank()) {
            return Optional.empty();
        }
        try (Connection conexion = proveedor.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_POR_CLAVE)) {
            consulta.setString(1, claveIdempotencia);
            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    Timestamp fecha = resultado.getTimestamp("dtt_fecha");
                    return Optional.of(new PagoQrDTO(
                            resultado.getString("vch_referencia"),
                            resultado.getString("chr_cuenorigen"),
                            resultado.getString("chr_cuendestino"),
                            resultado.getString("chr_qrtoken"),
                            resultado.getString("vch_nombre"),
                            FormatoDinero.aDosDecimales(resultado.getBigDecimal("dec_monto")),
                            resultado.getString("chr_monecodigo"),
                            resultado.getString("vch_estado"),
                            FORMATO_FECHA_HORA.format(fecha.toLocalDateTime())));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el pago de la clave indicada", e);
        }
        return Optional.empty();
    }

    @Override
    public void insertar(Connection conexion, PagoQrDTO pago, String claveIdempotencia) {
        try (PreparedStatement insercion = conexion.prepareStatement(INSERCION)) {
            insercion.setString(1, pago.getReferencia());
            insercion.setString(2, pago.getCuentaOrigen());
            insercion.setString(3, pago.getCuentaDestino());
            insercion.setString(4, pago.getTokenQr());
            insercion.setBigDecimal(5, FormatoDinero.aDosDecimales(pago.getMonto()));
            insercion.setString(6, pago.getMoneda());
            insercion.setString(7, pago.getEstado());
            insercion.setString(8, claveIdempotencia);
            insercion.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el pago " + pago.getReferencia(), e);
        }
    }
}
