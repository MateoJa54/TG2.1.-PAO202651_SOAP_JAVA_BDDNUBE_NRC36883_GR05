package ec.edu.monster.escritorio.controlador;

import ec.edu.monster.escritorio.cliente.IClienteEUREKABANK;
import ec.edu.monster.escritorio.modelo.RespuestaBase;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Base de los controladores que necesitan una sesión iniciada.
 *
 * <p>Valida que haya sesión antes de dejar operar: sin token no se llama al
 * servidor y se devuelve el sobre con el código {@code AUTH-003}, que es el
 * que corresponde a una petición sin sesión válida.
 *
 * <p>También vigila la sesión: si el servidor contesta que el token ya no es
 * válido o que expiró, se descarta la sesión local y hay que autenticarse de
 * nuevo.
 */
public abstract class ControladorProtegido {

    /** Código del catálogo para un token que el servidor no reconoce. */
    public static final String CODIGO_TOKEN_INVALIDO = "AUTH-003";

    /** Mensaje literal del catálogo para un token que el servidor no reconoce. */
    public static final String MENSAJE_TOKEN_INVALIDO = "El token de sesión no es válido";

    /** Código del catálogo para un token que ya expiró. */
    public static final String CODIGO_TOKEN_EXPIRADO = "AUTH-004";

    /** Mensaje literal del catálogo para un token que ya expiró. */
    public static final String MENSAJE_TOKEN_EXPIRADO =
            "El token de sesión ha expirado, inicie sesión nuevamente";

    /** Código del catálogo para una petición con datos incompletos. */
    public static final String CODIGO_DATOS_INCOMPLETOS = "DAT-001";

    /** Mensaje literal del catálogo para una petición con datos incompletos. */
    public static final String MENSAJE_DATOS_INCOMPLETOS =
            "Los datos de la petición están incompletos o son incorrectos";

    protected final IClienteEUREKABANK cliente;
    protected final SesionUsuario sesion;

    /**
     * @param cliente cliente del servicio, obligatorio
     * @param sesion  sesión local del usuario, obligatoria
     */
    protected ControladorProtegido(IClienteEUREKABANK cliente, SesionUsuario sesion) {
        this.cliente = Objects.requireNonNull(cliente, "El cliente del servicio es obligatorio");
        this.sesion = Objects.requireNonNull(sesion, "La sesión es obligatoria");
    }

    /**
     * @return {@code true} si hay un token guardado y se puede operar
     */
    public boolean haySesionActiva() {
        return sesionVigente();
    }

    /**
     * @return el token de la sesión local
     */
    public String obtenerToken() {
        return sesion.getToken();
    }

    /**
     * Devuelve la respuesta tal cual si hay sesión; si no, la devuelve con el
     * código {@code AUTH-003} y sin llamar al servidor.
     *
     * @param <R>     tipo de respuesta
     * @param respuesta sobre que se devuelve al usuario
     * @return el mismo sobre, corregido si no hay sesión
     */
    protected <R extends RespuestaBase> R exigirSesion(R respuesta) {
        if (!haySesionActiva()) {
            respuesta.setEstado("ERROR");
            respuesta.setCodigo(CODIGO_TOKEN_INVALIDO);
            respuesta.setMensaje(MENSAJE_TOKEN_INVALIDO);
        }
        return respuesta;
    }

    /**
     * Devuelve la respuesta con el código {@code DAT-001}, sin llamar al
     * servidor: falta un dato de la petición.
     *
     * @param <R>     tipo de respuesta
     * @param respuesta sobre que se devuelve al usuario
     * @return el mismo sobre, con el código de dato inválido
     */
    protected <R extends RespuestaBase> R exigirDato(R respuesta) {
        respuesta.setEstado("ERROR");
        respuesta.setCodigo(CODIGO_DATOS_INCOMPLETOS);
        respuesta.setMensaje(MENSAJE_DATOS_INCOMPLETOS);
        return respuesta;
    }

    /**
     * Descarta la sesión local si el servidor ya no reconoce el token.
     *
     * @param <R>      tipo de respuesta
     * @param respuesta sobre recibido del servidor
     * @return el mismo sobre
     */
    protected <R extends RespuestaBase> R revisarSesion(R respuesta) {
        if (respuesta != null && (CODIGO_TOKEN_INVALIDO.equals(respuesta.getCodigo())
                || CODIGO_TOKEN_EXPIRADO.equals(respuesta.getCodigo()))) {
            descartarSesion(sesion);
        }
        return respuesta;
    }

    /**
     * Indica si la sesión local todavía sirve para operar.
     *
     * @return {@code true} si hay token y la expiración, si la hay, no pasó
     */
    private boolean sesionVigente() {
        return sesionVigente(sesion);
    }

    /**
     * Regla de vigencia de una sesión: hay token y, si el servidor mandó una
     * expiración, esta todavía no pasó.
     *
     * @param sesion sesión local que se comprueba
     * @return {@code true} si la sesión todavía sirve para operar
     */
    static boolean sesionVigente(SesionUsuario sesion) {
        if (sesion == null) {
            return false;
        }
        String token = sesion.getToken();
        if (token == null || token.isBlank()) {
            return false;
        }
        Instant expiracion = instanteDeExpiracion(sesion.getExpiracion());
        return expiracion == null || Instant.now().isBefore(expiracion);
    }

    /**
     * Olvida la sesión local: el token ya no sirve.
     *
     * @param sesion sesión local que se descarta
     */
    static void descartarSesion(SesionUsuario sesion) {
        sesion.setToken(null);
        sesion.setEmpleado(null);
        sesion.setNombreEmpleado(null);
        sesion.setExpiracion(null);
        sesion.setRol(null);
    }

    /**
     * Convierte la expiración ISO-8601 del servidor en un instante. El
     * servidor la manda en UTC sin zona ("2026-11-03T12:15:00"); también se
     * aceptan las formas con zona.
     *
     * @param expiracion expiración de la sesión
     * @return el instante de expiración, o {@code null} si no se puede leer
     */
    private static Instant instanteDeExpiracion(String expiracion) {
        if (expiracion == null || expiracion.isBlank()) {
            return null;
        }
        String texto = expiracion.trim();
        try {
            return LocalDateTime.parse(texto, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    .toInstant(ZoneOffset.UTC);
        } catch (DateTimeParseException e) {
            try {
                return OffsetDateTime.parse(texto, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                        .toInstant();
            } catch (DateTimeParseException otra) {
                return null;
            }
        }
    }
}
