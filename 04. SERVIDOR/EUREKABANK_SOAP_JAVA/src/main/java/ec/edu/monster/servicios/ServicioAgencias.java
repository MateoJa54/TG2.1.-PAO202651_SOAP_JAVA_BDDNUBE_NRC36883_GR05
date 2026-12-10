package ec.edu.monster.servicios;

import ec.edu.monster.datos.IAgenciaDAO;
import ec.edu.monster.modelos.CodigoRespuesta;
import ec.edu.monster.modelos.RespuestaAgencias;
import ec.edu.monster.seguridad.TokenServicio;
import java.util.Objects;

/**
 * Servicio de agencias (contrato v2.0, operacion 10: {@code listarAgencias}).
 *
 * <p>Devuelve solo las agencias ACTIVAS con su ubicacion, para que el cliente
 * muestre el mapa y calcule las rutas. Como el resto de operaciones, exige
 * token valido: el validar token va primero (regla de la seccion 6).
 */
public class ServicioAgencias {

    private final IAgenciaDAO agenciaDAO;
    private final TokenServicio tokenServicio;

    /**
     * @param agenciaDAO    repositorio de agencias
     * @param tokenServicio registro de tokens
     */
    public ServicioAgencias(IAgenciaDAO agenciaDAO, TokenServicio tokenServicio) {
        this.agenciaDAO = Objects.requireNonNull(agenciaDAO, "El repositorio de agencias es obligatorio");
        this.tokenServicio = Objects.requireNonNull(tokenServicio,
                "El registro de tokens es obligatorio");
    }

    /**
     * Operacion 10: lista las agencias activas.
     *
     * @param token token de sesion
     * @return el sobre de respuesta
     */
    public RespuestaAgencias listarAgencias(String token) {
        CodigoRespuesta acceso = tokenServicio.validarToken(token);
        if (acceso != CodigoRespuesta.OK_200) {
            return FabricaRespuestas.agenciasFallidas(acceso);
        }
        return FabricaRespuestas.agenciasExitosas(agenciaDAO.listarActivas());
    }
}
