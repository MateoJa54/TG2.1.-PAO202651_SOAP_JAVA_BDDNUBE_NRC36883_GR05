package ec.edu.monster.web.modelo;

import java.math.BigDecimal;

/**
 * Respuesta de la operación {@code pagarConQr}: el pago y el saldo nuevo de la
 * cuenta del cliente.
 */
public class RespuestaPagoQr extends RespuestaBase {

    /** Pago registrado. */
    private PagoQrDTO pago;

    /** Saldo de la cuenta del cliente después del pago. */
    private BigDecimal saldoNuevo;

    public RespuestaPagoQr() {
    }

    public RespuestaPagoQr(String estado, String codigo, String mensaje) {
        super(estado, codigo, mensaje);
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
