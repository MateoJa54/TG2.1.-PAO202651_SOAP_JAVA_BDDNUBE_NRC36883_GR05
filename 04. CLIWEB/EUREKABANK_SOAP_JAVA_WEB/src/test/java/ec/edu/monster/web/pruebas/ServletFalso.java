package ec.edu.monster.web.pruebas;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * Peticiones, respuestas y sesiones falsas para probar los servlets.
 *
 * <p>Se fabrican con {@link Proxy}: el contenedor no está en la prueba, así
 * que se arma un doble de cada interfaz de Jakarta Servlet que devuelve solo
 * lo que la prueba necesita.
 */
final class ServletFalso {

    /** Petición falsa. */
    private final HttpServletRequest peticion;

    /** Respuesta falsa. */
    private final HttpServletResponse respuesta;

    /** Sesión falsa. */
    private final HttpSession sesion;

    /** Parámetros que llegan en la petición. */
    private final Map<String, String> parametros = new HashMap<>();

    /** Atributos que se guardan en la petición. */
    private final Map<String, Object> atributos = new HashMap<>();

    /** Atributos que se guardan en la sesión. */
    private final Map<String, Object> atributosSesion = new HashMap<>();

    /** Verbo HTTP que devuelve la petición falsa. */
    private String verbo = "GET";

    /** Ruta que devuelve la petición falsa. */
    private String ruta = "/prueba";

    /** Ruta a la que se redirigió, si hubo redirección. */
    private String redireccion;

    /** Ruta a la que se reenvió, si hubo reenvío. */
    private String reenvio;

    /** Si la cadena de filtros llegó a ejecutarse. */
    private boolean cadenaEjecutada;

    /** Si la sesión llegó a invalidarse. */
    private boolean sesionInvalidada;

    private ServletFalso() {
        sesion = (HttpSession) Proxy.newProxyInstance(HttpSession.class.getClassLoader(),
                new Class<?>[] {HttpSession.class}, (proxy, metodo, argumentos) -> {
                    switch (metodo.getName()) {
                    case "getAttribute":
                        return atributosSesion.get(argumentos[0]);
                    case "setAttribute":
                        atributosSesion.put((String) argumentos[0], argumentos[1]);
                        return null;
                    case "removeAttribute":
                        atributosSesion.remove(argumentos[0]);
                        return null;
                    case "getAttributeNames":
                        return atributosSesion.keySet().toArray(new String[0]);
                    case "getId":
                        return "SESION-1";
                    case "invalidate":
                        sesionInvalidada = true;
                        atributosSesion.clear();
                        return null;
                    default:
                        return valorPorDefecto(metodo);
                    }
                });

        peticion = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class}, (proxy, metodo, argumentos) -> {
                    switch (metodo.getName()) {
                    case "getParameter":
                        return parametros.get(argumentos[0]);
                    case "getParameterMap":
                        return parametros;
                    case "getParameterNames":
                        return parametros.keySet().toArray(new String[0]);
                    case "getSession":
                        return sesion;
                    case "getAttribute":
                        return atributos.get(argumentos[0]);
                    case "setAttribute":
                        atributos.put((String) argumentos[0], argumentos[1]);
                        return null;
                    case "removeAttribute":
                        atributos.remove(argumentos[0]);
                        return null;
                    case "getAttributeNames":
                        return atributos.keySet().toArray(new String[0]);
                    case "getContextPath":
                        return "";
                    case "getRequestURI":
                        return ruta;
                    case "getRequestDispatcher":
                        return despachador((String) argumentos[0]);
                    case "getServletPath":
                        return "";
                    case "getQueryString":
                        return "";
                    case "getMethod":
                        return verbo;
                    default:
                        return valorPorDefecto(metodo);
                    }
                });

        respuesta = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[] {HttpServletResponse.class}, (proxy, metodo, argumentos) -> {
                    switch (metodo.getName()) {
                    case "sendRedirect":
                        redireccion = (String) argumentos[0];
                        return null;
                    case "setStatus":
                        return null;
                    case "getStatus":
                        return 200;
                    default:
                        return valorPorDefecto(metodo);
                    }
                });
    }

    /**
     * @return una petición, una respuesta y una sesión falsas
     */
    static ServletFalso crear() {
        return new ServletFalso();
    }

    /**
     * @param nombre nombre del parámetro
     * @param valor  valor del parámetro
     * @return esta misma pieza, para encadenar
     */
    ServletFalso conParametro(String nombre, String valor) {
        parametros.put(nombre, valor);
        return this;
    }

    /**
     * @param metodo verbo HTTP de la petición, por ejemplo GET o POST
     * @return esta misma pieza, para encadenar
     */
    ServletFalso conMetodo(String metodo) {
        verbo = metodo;
        return this;
    }

    /**
     * @param ruta ruta que se pide, por ejemplo /css/app.css
     * @return esta misma pieza, para encadenar
     */
    ServletFalso conRuta(String ruta) {
        this.ruta = ruta;
        return this;
    }

    /**
     * @param token token que se guarda en la sesión
     * @return esta misma pieza, para encadenar
     */
    ServletFalso conTokenEnLaSesion(String token) {
        atributosSesion.put("token", token);
        return this;
    }

    /**
     * @return la petición falsa
     */
    HttpServletRequest peticion() {
        return peticion;
    }

    /**
     * @return la respuesta falsa
     */
    HttpServletResponse respuesta() {
        return respuesta;
    }

    /**
     * @return la sesión falsa
     */
    HttpSession sesion() {
        return sesion;
    }

    /**
     * @param nombre nombre del atributo
     * @return el atributo que quedó en la petición
     */
    Object atributoDePeticion(String nombre) {
        return atributos.get(nombre);
    }

    /**
     * @param nombre nombre del atributo
     * @return el atributo que quedó en la sesión
     */
    Object atributoDeSesion(String nombre) {
        return atributosSesion.get(nombre);
    }

    /**
     * @return la ruta a la que se redirigió, o vacío
     */
    String redireccion() {
        return redireccion;
    }

    /**
     * @return la ruta a la que se reenvió, o vacío
     */
    String reenvio() {
        return reenvio;
    }

    /**
     * @return {@code true} si la cadena de filtros se ejecutó
     */
    boolean cadenaEjecutada() {
        return cadenaEjecutada;
    }

    /**
     * @return {@code true} si la sesión se invalidó
     */
    boolean sesionInvalidada() {
        return sesionInvalidada;
    }

    /**
     * Marca que la cadena de filtros se ejecutó.
     */
    void ejecutarCadena() {
        cadenaEjecutada = true;
    }

    /**
     * @param ruta ruta del reenvío
     * @return el despachador que reenvía a esa ruta
     */
    private jakarta.servlet.RequestDispatcher despachador(String ruta) {
        reenvio = ruta;
        return (jakarta.servlet.RequestDispatcher) Proxy.newProxyInstance(
                jakarta.servlet.RequestDispatcher.class.getClassLoader(),
                new Class<?>[] {jakarta.servlet.RequestDispatcher.class},
                (proxy, metodo, argumentos) -> null);
    }

    /**
     * @param metodo método que se invocó
     * @return el valor que corresponde a un método sin implementación
     */
    private static Object valorPorDefecto(Method metodo) {
        Class<?> tipo = metodo.getReturnType();
        if (tipo == boolean.class) {
            return Boolean.FALSE;
        }
        if (tipo == int.class) {
            return Integer.valueOf(0);
        }
        if (tipo == long.class) {
            return Long.valueOf(0L);
        }
        return null;
    }
}
