package ec.edu.monster.web.controlador;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.modelo.RespuestaAgencias;
import ec.edu.monster.web.modelo.SesionUsuario;

/**
 * Controlador del mapa de agencias (mashup de agencias y rutas).
 */
public class ControladorAgencias extends ControladorProtegido {

    /**
     * @param cliente cliente del servicio, obligatorio
     * @param sesion  sesión local del usuario, obligatoria
     */
    public ControladorAgencias(IClienteEUREKABANK cliente, SesionUsuario sesion) {
        super(cliente, sesion);
    }

    /**
     * Lista las agencias activas con su ubicación.
     *
     * @return el sobre con las agencias, o con el error del catálogo
     */
    public RespuestaAgencias listarAgencias() {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaAgencias());
        }
        return revisarSesion(cliente.listarAgencias(obtenerToken()));
    }
}
