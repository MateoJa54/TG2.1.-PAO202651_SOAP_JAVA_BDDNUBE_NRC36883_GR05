package ec.edu.monster.modelos;

import java.math.BigDecimal;

/**
 * Agencia de EURECABANK con su ubicacion geografica (contrato v2.0, operacion 10).
 * Solo atributos, constructores, getters y setters: sin logica.
 */
public class AgenciaDTO {

    private String codigo;
    private String nombre;
    private String ciudad;
    private String direccion;
    private String telefono;
    private String horario;
    private String servicios;
    private BigDecimal latitud;
    private BigDecimal longitud;

    public AgenciaDTO() {
    }

    public AgenciaDTO(String codigo, String nombre, String ciudad, String direccion,
            String telefono, String horario, String servicios,
            BigDecimal latitud, BigDecimal longitud) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.direccion = direccion;
        this.telefono = telefono;
        this.horario = horario;
        this.servicios = servicios;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getServicios() {
        return servicios;
    }

    public void setServicios(String servicios) {
        this.servicios = servicios;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public void setLatitud(BigDecimal latitud) {
        this.latitud = latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public void setLongitud(BigDecimal longitud) {
        this.longitud = longitud;
    }
}
