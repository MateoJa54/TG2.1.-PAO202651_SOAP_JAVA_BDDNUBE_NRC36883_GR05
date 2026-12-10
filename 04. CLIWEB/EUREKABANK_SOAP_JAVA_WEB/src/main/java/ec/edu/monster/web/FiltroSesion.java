package ec.edu.monster.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtro que deja pasar solo las peticiones que ya tienen sesión iniciada.
 *
 * <p>El token de sesión vive en el atributo {@code token} del
 * {@code HttpSession}. Si no está, la petición se redirige a
 * {@code login.jsp} y no llega a ningún servlet.
 *
 * <p>Quedan fuera del filtro el login y los recursos estáticos (hoja de
 * estilos e imágenes): sin ellos la página de login se quedaría sin estilo y
 * la redirección iría del login al login una y otra vez.
 */
public class FiltroSesion implements Filter {

    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        if (!(peticion instanceof HttpServletRequest) || !(respuesta instanceof HttpServletResponse)) {
            cadena.doFilter(peticion, respuesta);
            return;
        }
        HttpServletRequest solicitud = (HttpServletRequest) peticion;
        HttpServletResponse contestacion = (HttpServletResponse) respuesta;
        if (!SesionWeb.esRutaPublica(camino(solicitud)) && !hayToken(solicitud)) {
            contestacion.sendRedirect(solicitud.getContextPath() + "/" + SesionWeb.PAGINA_LOGIN);
            return;
        }
        cadena.doFilter(peticion, respuesta);
    }

    /**
     * @param solicitud petición que se está filtrando
     * @return la ruta que se pidió, sin el contexto de la aplicación
     */
    private static String camino(HttpServletRequest solicitud) {
        String ruta = solicitud.getRequestURI();
        String contexto = solicitud.getContextPath();
        if (contexto != null && !contexto.isEmpty() && ruta.startsWith(contexto)) {
            ruta = ruta.substring(contexto.length());
        }
        return ruta;
    }

    /**
     * @param solicitud petición que se está filtrando
     * @return {@code true} si la sesión existe y tiene token
     */
    private static boolean hayToken(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        return sesion != null && sesion.getAttribute(SesionWeb.ATRIBUTO_TOKEN) != null;
    }

    @Override
    public void init(FilterConfig configuracion) throws ServletException {
    }

    @Override
    public void destroy() {
    }
}
