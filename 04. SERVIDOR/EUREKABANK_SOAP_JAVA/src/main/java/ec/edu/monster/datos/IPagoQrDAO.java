package ec.edu.monster.datos;

import ec.edu.monster.modelos.PagoQrDTO;
import java.sql.Connection;
import java.util.Optional;

/**
 * Repositorio de pagos con codigo QR (tabla {@code pago_qr}).
 *
 * <p>Es un puerto (interfaz) para que las pruebas unitarias usen un doble.
 */
public interface IPagoQrDAO {

    /**
     * Busca un pago por su clave de idempotencia.
     *
     * @param claveIdempotencia clave enviada con la peticion
     * @return el pago ya registrado, o vacio si la clave no existe
     */
    Optional<PagoQrDTO> buscarPorClave(String claveIdempotencia);

    /**
     * Registra un pago dentro de la transaccion en curso.
     *
     * @param conexion          conexion de la transaccion
     * @param pago              datos del pago (la fecha la pone la base de datos)
     * @param claveIdempotencia clave que impide registrar el mismo pago dos veces
     */
    void insertar(Connection conexion, PagoQrDTO pago, String claveIdempotencia);
}
