package ec.edu.monster.escritorio.controlador;

import ec.edu.monster.escritorio.cliente.IClienteEUREKABANK;
import ec.edu.monster.escritorio.modelo.RespuestaAutenticacion;
import ec.edu.monster.escritorio.modelo.RespuestaBase;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import ec.edu.monster.escritorio.util.HashClave;
import java.util.Objects;

/**
 * Controlador del inicio y el cierre de sesión (CU-01).
 *
 * <p>La contraseña se hashea con SHA-256 antes de enviarse: por la red solo
 * viaja el hash, nunca la contraseña en claro (regla RB-13 del contrato).
 */
public class ControladorAutenticacion {

    private final IClienteEUREKABANK cliente;
    private final SesionUsuario sesion;

    /**
     * @param cliente cliente del servicio, obligatorio
     * @param sesion  sesión local del usuario, obligatoria
     */
    public ControladorAutenticacion(IClienteEUREKABANK cliente, SesionUsuario sesion) {
        this.cliente = Objects.requireNonNull(cliente, "El cliente del servicio es obligatorio");
        this.sesion = Objects.requireNonNull(sesion, "La sesión es obligatoria");
    }

    /**
     * Autentica al empleado y, si el servidor lo acepta, guarda la sesión.
     *
     * @param usuario usuario del empleado
     * @param clave   contraseña en claro, que se hashea antes de enviarse
     * @return el sobre del servidor
     */
    public RespuestaAutenticacion autenticar(String usuario, String clave) {
        if (falta(usuario) || falta(clave)) {
            return sobreDatosIncompletos();
        }
        return autenticarConHash(usuario, HashClave.sha256(clave));
    }

    /**
     * Autentica al empleado con la clave ya hasheada.
     *
     * <p>La vista calcula el SHA-256 de la clave antes de llamar, para que la
     * clave nunca exista en claro fuera de este método: si se hasheara dos
     * veces, el servidor recibiría el hash del hash y rechazaría el acceso.
     *
     * @param usuario usuario del empleado
     * @param hash    hash SHA-256 hexadecimal de la contraseña
     * @return el sobre del servidor
     */
    public RespuestaAutenticacion autenticarConHash(String usuario, String hash) {
        if (falta(usuario) || falta(hash)) {
            return sobreDatosIncompletos();
        }
        RespuestaAutenticacion respuesta = cliente.autenticar(usuario, hash);
        if (esExitosa(respuesta) && respuesta.getToken() != null && !respuesta.getToken().isBlank()) {
            sesion.setToken(respuesta.getToken());
            sesion.setEmpleado(respuesta.getEmpleado());
            sesion.setNombreEmpleado(respuesta.getNombreEmpleado());
            sesion.setExpiracion(respuesta.getExpiracion());
            sesion.setRol(respuesta.getRol());
        } else {
            ControladorProtegido.descartarSesion(sesion);
        }
        return respuesta;
    }

    /**
     * Cierra la sesión en el servidor y descarta la sesión local.
     *
     * @return el sobre del servidor
     */
    public RespuestaBase cerrarSesion() {
        String token = sesion.getToken();
        try {
            if (token == null || token.isBlank()) {
                ControladorProtegido.descartarSesion(sesion);
                return sobreVacio();
            }
            return cliente.cerrarSesion(token);
        } finally {
            ControladorProtegido.descartarSesion(sesion);
        }
    }

    /**
     * @return {@code true} si hay sesión iniciada y sigue vigente
     */
    public boolean haySesionActiva() {
        return ControladorProtegido.sesionVigente(sesion);
    }

    /**
     * @return la sesión local del usuario
     */
    public SesionUsuario obtenerSesion() {
        return sesion;
    }

    private static boolean esExitosa(RespuestaBase respuesta) {
        return respuesta != null && "OK".equals(respuesta.getEstado());
    }

    /**
     * @param texto texto a comprobar
     * @return {@code true} si el texto falta
     */
    private static boolean falta(String texto) {
        return texto == null || texto.isBlank();
    }

    /**
     * Devuelve el sobre con el código {@code DAT-001}: faltan datos y no se
     * llama al servidor.
     *
     * @return el sobre con el código de datos incompletos
     */
    private static RespuestaAutenticacion sobreDatosIncompletos() {
        RespuestaAutenticacion sobre = new RespuestaAutenticacion();
        sobre.setEstado("ERROR");
        sobre.setCodigo(ControladorProtegido.CODIGO_DATOS_INCOMPLETOS);
        sobre.setMensaje(ControladorProtegido.MENSAJE_DATOS_INCOMPLETOS);
        return sobre;
    }

    private static RespuestaBase sobreVacio() {
        RespuestaBase sobre = new RespuestaBase();
        sobre.setEstado("ERROR");
        sobre.setCodigo(ControladorProtegido.CODIGO_TOKEN_INVALIDO);
        sobre.setMensaje(ControladorProtegido.MENSAJE_TOKEN_INVALIDO);
        return sobre;
    }
}
