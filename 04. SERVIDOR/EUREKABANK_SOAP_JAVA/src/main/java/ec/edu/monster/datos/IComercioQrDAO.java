package ec.edu.monster.datos;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repositorio de codigos QR de comercios (tabla {@code comercio_qr}).
 *
 * <p>Es un puerto (interfaz) para que las pruebas unitarias usen un doble.
 */
public interface IComercioQrDAO {

    /**
     * Busca el codigo QR por su token, junto con la cuenta receptora y su moneda.
     *
     * @param token token UUID contenido en el QR
     * @return el registro, o vacio si el token no existe
     */
    Optional<Registro> buscarPorToken(String token);

    /**
     * Datos de un codigo QR tal como estan en la base de datos.
     *
     * @param token             token UUID
     * @param nombre            nombre comercial
     * @param estadoQr          ACTIVO o INACTIVO
     * @param expiracion        fecha de expiracion, o {@code null} si no expira
     * @param cuentaReceptora   cuenta que recibe los pagos
     * @param moneda            moneda de la cuenta receptora
     */
    record Registro(String token, String nombre, String estadoQr, LocalDateTime expiracion,
            String cuentaReceptora, String moneda) {
    }
}
