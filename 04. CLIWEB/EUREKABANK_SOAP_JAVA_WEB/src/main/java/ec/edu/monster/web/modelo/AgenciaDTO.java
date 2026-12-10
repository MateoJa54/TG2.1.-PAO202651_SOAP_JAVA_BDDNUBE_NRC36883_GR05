package ec.edu.monster.web.modelo;

import java.math.BigDecimal;

/**
 * Agencia activa del banco que viaja dentro de {@link RespuestaAgencias}.
 *
 * <p>Los nombres de los atributos son exactamente los nombres de los elementos
 * del XSD v2.0.
 */
public class AgenciaDTO {

    /** Código de la sucursal. */
    private String codigo;

    /** Nombre de la agencia. */
    private String nombre;

    /** Ciudad donde está la agencia. */
    private String ciudad;

    /** Dirección física de la agencia. */
    private String direccion;

    /** Teléfono de contacto. */
    private String telefono;

    /** Horario de atención. */
    private String horario;

    /** Servicios que ofrece la agencia. */
    private String servicios;

    /** Latitud en grados decimales. */
    private BigDecimal latitud;

    /** Longitud en grados decimales. */
    private BigDecimal longitud;

    public AgenciaDTO() {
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
