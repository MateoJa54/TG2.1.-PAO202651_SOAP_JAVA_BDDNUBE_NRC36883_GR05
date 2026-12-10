package ec.edu.monster.modelos;

/**
 * Comercio identificado por un codigo QR (contrato v2.0, operacion 11).
 * No expone la cuenta receptora: el cliente solo necesita el nombre y la moneda.
 * Solo atributos, constructores, getters y setters: sin logica.
 */
public class ComercioQrDTO {

    private String token;
    private String nombre;
    private String moneda;
    private String estado;

    public ComercioQrDTO() {
    }

    public ComercioQrDTO(String token, String nombre, String moneda, String estado) {
        this.token = token;
        this.nombre = nombre;
        this.moneda = moneda;
        this.estado = estado;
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
