package ec.edu.monster.web.modelo;

/**
 * Respuesta de la operación {@code consultarComercioQr}: el comercio del
 * código QR escaneado o escrito por el cliente.
 */
public class RespuestaComercioQr extends RespuestaBase {

    /** Comercio asociado al código QR. */
    private ComercioQrDTO comercio;

    public RespuestaComercioQr() {
    }

    public RespuestaComercioQr(String estado, String codigo, String mensaje) {
        super(estado, codigo, mensaje);
    }

    public ComercioQrDTO getComercio() {
        return comercio;
    }

    public void setComercio(ComercioQrDTO comercio) {
        this.comercio = comercio;
    }
}
