package ec.edu.monster.web.modelo;

/**
 * Comercio asociado a un código QR, tal como lo entrega
 * {@code consultarComercioQr}.
 */
public class ComercioQrDTO {

    /** Token del código QR. */
    private String token;

    /** Nombre comercial que se muestra al cliente antes de pagar. */
    private String nombre;

    /** Moneda en la que el comercio cobra. */
    private String moneda;

    /** Estado del código QR: ACTIVO, INACTIVO o EXPIRADO. */
    private String estado;

    public ComercioQrDTO() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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
}
