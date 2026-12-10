package ec.edu.monster.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Reglas comunes de la sesión del cliente web.
 *
 * <p>Todos los servlets usan estos métodos, para que el token, la caducidad y
 * el cierre de sesión se comporten igual en todas las páginas.
 */
public final class SesionWeb {

    /** Atributo de la sesión donde vive el token del servidor. */
    public static final String ATRIBUTO_TOKEN = "token";

    /** Atributo de la sesión con el nombre del empleado autenticado. */
    public static final String ATRIBUTO_EMPLEADO = "nombreEmpleado";

    /** Atributo donde se deja el mensaje que verá la persona en el login. */
    public static final String ATRIBUTO_ERROR = "error";

    /** Página de login. */
    public static final String PAGINA_LOGIN = "login.jsp";

    /** Código del catálogo para un token que el servidor no reconoce. */
    public static final String CODIGO_TOKEN_INVALIDO = "AUTH-003";

    /** Código del catálogo para un token que ya expiró. */
    public static final String CODIGO_TOKEN_EXPIRADO = "AUTH-004";

    private SesionWeb() {
    }

    /**
     * Indica si el código de una respuesta significa que la sesión ya no
     * sirve.
     *
     * @param codigo código de la respuesta del servidor
     * @return {@code true} si la sesión caducó
     */
    public static boolean esSesionCaducada(String codigo) {
        return CODIGO_TOKEN_INVALIDO.equals(codigo) || CODIGO_TOKEN_EXPIRADO.equals(codigo);
    }

    /**
     * Indica si una ruta se puede pedir sin sesión: el login y los recursos
     * estáticos.
     *
     * @param camino ruta que se pidió, sin el contexto de la aplicación
     * @return {@code true} si la ruta no necesita sesión
     */
    public static boolean esRutaPublica(String camino) {
        if (camino == null || camino.isBlank()) {
            return false;
        }
        return ("/" + PAGINA_LOGIN).equals(camino)
                || "/login".equals(camino)
                || camino.startsWith("/css/")
                || camino.startsWith("/img/");
    }

    /**
     * Invalida la sesión y manda al login con el mensaje del servidor.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @param mensaje   mensaje del servidor, tal como llegó
     * @throws IOException si falla la redirección
     */
    public static void caducar(HttpServletRequest peticion, HttpServletResponse respuesta,
            String mensaje) throws IOException {
        HttpSession sesion = peticion.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        peticion.getSession(true).setAttribute(ATRIBUTO_ERROR, mensaje);
        respuesta.sendRedirect(peticion.getContextPath() + "/" + PAGINA_LOGIN);
    }

    /**
     * @param peticion petición del navegador
     * @return el token guardado en la sesión, o vacío
     */
    public static String tokenDe(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        if (sesion == null) {
            return "";
        }
        Object token = sesion.getAttribute(ATRIBUTO_TOKEN);
        return token == null ? "" : token.toString();
    }
}
