package ec.edu.monster.modelos;

/**
 * Sobre de la operacion {@code consultarComercioQr} (contrato v2.0, operacion 11).
 */
public class RespuestaComercioQr extends RespuestaBase {

    private ComercioQrDTO comercio;

    public RespuestaComercioQr() {
    }

    public RespuestaComercioQr(String estado, String codigo, String mensaje, ComercioQrDTO comercio) {
        super(estado, codigo, mensaje);
        this.comercio = comercio;
    }

    public ComercioQrDTO getComercio() {
        return comercio;
    }

    public void setComercio(ComercioQrDTO comercio) {
        this.comercio = comercio;
    }
}
