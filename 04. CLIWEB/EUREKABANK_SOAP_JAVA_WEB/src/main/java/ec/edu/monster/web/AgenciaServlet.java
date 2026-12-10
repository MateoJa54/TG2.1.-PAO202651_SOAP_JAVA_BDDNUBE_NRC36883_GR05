package ec.edu.monster.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Mashup del mapa de agencias: muestra la página con el mapa. Los datos de las
 * agencias los pide la propia página a {@code /agencias/datos}.
 */
public class AgenciaServlet extends HttpServlet {

    /** Página del mapa de agencias. */
    public static final String PAGINA_AGENCIAS = "/agencias.jsp";

    /** Dirección relativa del endpoint JSON que entrega las agencias. */
    public static final String RUTA_DATOS = "/agencias/datos";

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setAttribute("apiUrl", peticion.getContextPath() + RUTA_DATOS);
        peticion.setAttribute("osrmUrl", ConfiguracionWeb.urlOsrm(getServletContext()));
        peticion.getRequestDispatcher(PAGINA_AGENCIAS).forward(peticion, respuesta);
    }
}
