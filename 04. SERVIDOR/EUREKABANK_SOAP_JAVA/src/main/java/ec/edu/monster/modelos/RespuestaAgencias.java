package ec.edu.monster.modelos;

import java.util.ArrayList;
import java.util.List;

/**
 * Sobre de la operacion {@code listarAgencias} (contrato v2.0, operacion 10).
 */
public class RespuestaAgencias extends RespuestaBase {

    private List<AgenciaDTO> agencias = new ArrayList<>();

    public RespuestaAgencias() {
    }

    public RespuestaAgencias(String estado, String codigo, String mensaje, List<AgenciaDTO> agencias) {
        super(estado, codigo, mensaje);
        this.agencias = agencias;
    }

    public List<AgenciaDTO> getAgencias() {
        return agencias;
    }

    public void setAgencias(List<AgenciaDTO> agencias) {
        this.agencias = agencias;
    }
}
