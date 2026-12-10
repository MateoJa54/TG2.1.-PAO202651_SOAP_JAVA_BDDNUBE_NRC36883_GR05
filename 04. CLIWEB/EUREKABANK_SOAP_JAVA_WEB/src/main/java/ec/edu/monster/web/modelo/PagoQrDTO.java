package ec.edu.monster.web.modelo;

import java.math.BigDecimal;

/**
 * Pago realizado con un código QR, tal como lo devuelve {@code pagarConQr}.
 */
public class PagoQrDTO {

    /** Referencia única del pago, con formato PQR-yyyyMMdd-XXXXXXXX. */
    private String referencia;

    /** Cuenta del cliente que paga. */
    private String cuentaOrigen;

    /** Cuenta del comercio que recibe el pago. */
    private String cuentaDestino;

    /** Token del código QR usado. */
    private String tokenQr;

    /** Nombre del comercio que recibió el pago. */
    private String nombreComercio;

    /** Monto pagado. */
    private BigDecimal monto;

    /** Moneda del pago. */
    private String moneda;

    /** Estado del pago: COMPLETADO o ANULADO. */
    private String estado;

    /** Fecha y hora del pago, en ISO-8601. */
    private String fecha;

    public PagoQrDTO() {
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public void setCuentaOrigen(String cuentaOrigen) {
        this.cuentaOrigen = cuentaOrigen;
    }

    public String getCuentaDestino() {
        return cuentaDestino;
    }

    public void setCuentaDestino(String cuentaDestino) {
        this.cuentaDestino = cuentaDestino;
    }

    public String getTokenQr() {
        return tokenQr;
    }

    public void setTokenQr(String tokenQr) {
        this.tokenQr = tokenQr;
    }

    public String getNombreComercio() {
        return nombreComercio;
    }

    public void setNombreComercio(String nombreComercio) {
        this.nombreComercio = nombreComercio;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}
