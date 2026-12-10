package ec.edu.monster.web;

import ec.edu.monster.web.cliente.ClienteWSEUREKABANK;
import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.ServletException;

/**
 * Prepara una sola vez el cliente SOAP de toda la aplicación web.
 *
 * <p>Al arrancar, lee la dirección del servicio y crea el cliente; los
 * servlets lo toman de aquí en lugar de construir uno cada uno. La dirección
 * se toma, en este orden, del parámetro {@code ws.url} de {@code web.xml}, de
 * la propiedad {@code -Dws.url}, de la variable de entorno {@code WS_URL} o,
 * si no hay ninguna, del servidor local.
 */
public class ConfiguracionWeb implements ServletContextListener {

    /** Atributo del contexto donde queda el cliente listo para usar. */
    public static final String ATRIBUTO_CLIENTE = "clienteEureka";

    /** Nombre del parámetro de {@code web.xml} con la dirección del servicio. */
    public static final String PARAMETRO_URL = "ws.url";

    /** Nombre de la variable de entorno con la dirección del servicio. */
    public static final String VARIABLE_URL = "WS_URL";

    /** Nombre del parámetro de {@code web.xml} con la base del servicio de rutas OSRM. */
    public static final String PARAMETRO_OSRM = "osrm.url";

    /** Base pública del servicio de rutas OSRM, usada si {@code web.xml} no la define. */
    public static final String OSRM_POR_DEFECTO = "https://router.project-osrm.org/route/v1/driving/";

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext contexto = evento.getServletContext();
        String url = resolverUrl(contexto.getInitParameter(PARAMETRO_URL));
        try {
            contexto.setAttribute(ATRIBUTO_CLIENTE, new ClienteWSEUREKABANK(url));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /**
     * Elige la dirección del servicio según el orden de prioridad.
     *
     * @param deWebXml valor del parámetro de {@code web.xml}, puede ser nulo
     * @return la dirección del servicio, sin espacios
     */
    public static String resolverUrl(String deWebXml) {
        String url = deWebXml;
        if (url == null || url.isBlank()) {
            url = System.getProperty(PARAMETRO_URL);
        }
        if (url == null || url.isBlank()) {
            url = System.getenv(VARIABLE_URL);
        }
        if (url == null || url.isBlank()) {
            url = ClienteWSEUREKABANK.URL_POR_DEFECTO;
        }
        return url.trim();
    }

    /**
     * @param contexto contexto de la aplicación web
     * @return la base del servicio de rutas OSRM, terminada en {@code /}
     */
    public static String urlOsrm(ServletContext contexto) {
        String url = contexto.getInitParameter(PARAMETRO_OSRM);
        return url == null || url.isBlank() ? OSRM_POR_DEFECTO : url.trim();
    }

    /**
     * Entrega el cliente que se preparó al arrancar la aplicación.
     *
     * @param contexto contexto de la aplicación web
     * @return el cliente SOAP compartido
     * @throws ServletException si la aplicación arrancó sin cliente
     */
    public static IClienteEUREKABANK cliente(ServletContext contexto) throws ServletException {
        Object cliente = contexto.getAttribute(ATRIBUTO_CLIENTE);
        if (!(cliente instanceof IClienteEUREKABANK)) {
            throw new ServletException("El cliente del servicio no está preparado");
        }
        return (IClienteEUREKABANK) cliente;
    }
}
