package ec.edu.monster.modelos;

import java.math.BigDecimal;

/**
 * Pago realizado con un codigo QR (contrato v2.0, operacion 12).
 * Solo atributos, constructores, getters y setters: sin logica.
 */
public class PagoQrDTO {

    private String referencia;
    private String cuentaOrigen;
    private String cuentaDestino;
    private String tokenQr;
    private String nombreComercio;
    private BigDecimal monto;
    private String moneda;
    private String estado;
    private String fecha;

    public PagoQrDTO() {
    }

    public PagoQrDTO(String referencia, String cuentaOrigen, String cuentaDestino,
            String tokenQr, String nombreComercio, BigDecimal monto, String moneda,
            String estado, String fecha) {
        this.referencia = referencia;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.tokenQr = tokenQr;
        this.nombreComercio = nombreComercio;
        this.monto = monto;
        this.moneda = moneda;
        this.estado = estado;
        this.fecha = fecha;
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
