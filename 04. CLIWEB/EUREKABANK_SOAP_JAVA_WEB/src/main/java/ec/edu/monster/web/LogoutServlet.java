package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorAutenticacion;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet del cierre de sesión (CU-01).
 *
 * <p>Avisa al servidor que la sesión termina, invalida la sesión del
 * navegador y manda al login.
 */
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private IClienteEUREKABANK cliente;

    /**
     * Prepara el cliente del servicio al arrancar el servlet.
     *
     * @throws ServletException si la aplicación arrancó sin cliente del servicio
     */
    @Override
    public void init() throws ServletException {
        cliente = ConfiguracionWeb.cliente(getServletContext());
    }

    /**
     * Cierra la sesión en el servidor, invalida la del navegador y vuelve al
     * login.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @throws ServletException si falla la redirección
     * @throws IOException      si falla la escritura
     */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        HttpSession sesion = peticion.getSession(false);
        if (sesion != null) {
            SesionUsuario sesionUsuario = new SesionUsuario();
            sesionUsuario.setToken(SesionWeb.tokenDe(peticion));
            ControladorAutenticacion controlador =
                    new ControladorAutenticacion(cliente, sesionUsuario);
            try {
                controlador.cerrarSesion();
            } catch (ExcepcionServicio e) {
                // La sesión local se cierra igual: el servidor ya no la tiene.
                java.util.logging.Logger.getLogger(LogoutServlet.class.getName())
                        .warning("No se pudo cerrar la sesión en el servidor: " + e.getDetalle());
            }
            sesion.invalidate();
        }
        respuesta.sendRedirect(peticion.getContextPath() + "/" + SesionWeb.PAGINA_LOGIN);
    }
}
