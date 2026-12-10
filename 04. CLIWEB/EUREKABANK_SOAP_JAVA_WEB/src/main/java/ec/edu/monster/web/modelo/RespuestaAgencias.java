package ec.edu.monster.web.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Respuesta de la operación {@code listarAgencias}: las agencias activas.
 */
public class RespuestaAgencias extends RespuestaBase {

    /** Agencias activas, con su ubicación. */
    private List<AgenciaDTO> agencias = new ArrayList<>();

    public RespuestaAgencias() {
    }

    public RespuestaAgencias(String estado, String codigo, String mensaje) {
        super(estado, codigo, mensaje);
    }

    public List<AgenciaDTO> getAgencias() {
        return agencias;
    }

    public void setAgencias(List<AgenciaDTO> agencias) {
        this.agencias = agencias;
    }
}
