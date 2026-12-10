package ec.edu.monster.modelos;

import java.math.BigDecimal;

/**
 * Sobre de la operacion {@code pagarConQr} (contrato v2.0, operacion 12).
 * En una repeticion por clave de idempotencia {@code saldoNuevo} viene nulo.
 */
public class RespuestaPagoQr extends RespuestaBase {

    private PagoQrDTO pago;
    private BigDecimal saldoNuevo;

    public RespuestaPagoQr() {
    }

    public RespuestaPagoQr(String estado, String codigo, String mensaje,
            PagoQrDTO pago, BigDecimal saldoNuevo) {
        super(estado, codigo, mensaje);
        this.pago = pago;
        this.saldoNuevo = saldoNuevo;
    }

    public PagoQrDTO getPago() {
        return pago;
    }

    public void setPago(PagoQrDTO pago) {
        this.pago = pago;
    }

    public BigDecimal getSaldoNuevo() {
        return saldoNuevo;
    }

    public void setSaldoNuevo(BigDecimal saldoNuevo) {
        this.saldoNuevo = saldoNuevo;
    }
}
