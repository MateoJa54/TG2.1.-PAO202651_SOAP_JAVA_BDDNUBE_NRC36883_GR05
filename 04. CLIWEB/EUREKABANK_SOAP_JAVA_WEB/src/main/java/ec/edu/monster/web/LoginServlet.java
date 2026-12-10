package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorAutenticacion;
import ec.edu.monster.web.modelo.RespuestaAutenticacion;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import ec.edu.monster.web.util.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet del inicio de sesión (CU-01).
 *
 * <p>Recibe el usuario y la clave, llama al controlador de autenticación y,
 * si el servidor la acepta, guarda el token en la sesión del navegador y
 * manda al menú. Si el servidor la rechaza, vuelve al login con el mensaje
 * tal como llegó: el código y el texto, con el formato
 * {@code [CODIGO] mensaje}.
 *
 * <p>Antes de abrir la sesión nueva se invalida la anterior, para que una
 * persona no herede la sesión de otra.
 */
public class LoginServlet extends HttpServlet {

    /** Parámetro del formulario con el usuario. */
    public static final String PARAMETRO_USUARIO = "usuario";

    /** Parámetro del formulario con la clave. */
    public static final String PARAMETRO_CLAVE = "clave";

    /** Código del catálogo para credenciales que el servidor no acepta. */
    public static final String CODIGO_CREDENCIALES = "AUTH-001";

    /** Mensaje literal del catálogo para credenciales que el servidor no acepta. */
    public static final String MENSAJE_CREDENCIALES =
            "El usuario o la contraseña son incorrectos";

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
     * Muestra la pantalla de inicio de sesión.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @throws ServletException si falla el reenvío
     * @throws IOException      si falla la escritura
     */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.getRequestDispatcher("/" + SesionWeb.PAGINA_LOGIN).forward(peticion, respuesta);
    }

    /**
     * Autentica al empleado y guarda el token en la sesión.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @throws ServletException si falla el reenvío
     * @throws IOException      si falla la escritura
     */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String usuario = valor(peticion, PARAMETRO_USUARIO);
        String clave = valor(peticion, PARAMETRO_CLAVE);
        ControladorAutenticacion controlador =
                new ControladorAutenticacion(cliente, new SesionUsuario());
        RespuestaAutenticacion sobre;
        try {
            sobre = controlador.autenticar(usuario, clave);
        } catch (ExcepcionServicio e) {
            mostrarError(peticion, respuesta, e.getCodigo(), e.getMessage());
            return;
        }
        if ("OK".equals(sobre.getEstado()) && sobre.getToken() != null
                && !sobre.getToken().isBlank()) {
            HttpSession sesion = nuevaSesion(peticion);
            sesion.setAttribute(SesionWeb.ATRIBUTO_TOKEN, sobre.getToken());
            sesion.setAttribute(SesionWeb.ATRIBUTO_EMPLEADO, Formato.texto(sobre.getNombreEmpleado()));
            respuesta.sendRedirect(peticion.getContextPath() + "/cuentas");
            return;
        }
        if ("OK".equals(sobre.getEstado())) {
            mostrarError(peticion, respuesta, CODIGO_CREDENCIALES, MENSAJE_CREDENCIALES);
            return;
        }
        mostrarError(peticion, respuesta, sobre.getCodigo(), sobre.getMensaje());
    }

    /**
     * Invalida la sesión anterior, si la hay, y abre una nueva.
     *
     * @param peticion petición del navegador
     * @return la sesión nueva
     */
    private static HttpSession nuevaSesion(HttpServletRequest peticion) {
        HttpSession anterior = peticion.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        return peticion.getSession(true);
    }

    /**
     * Vuelve al login dejando el mensaje de error en la petición.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @param codigo    código del catálogo
     * @param mensaje   mensaje literal del catálogo
     * @throws ServletException si falla el reenvío
     * @throws IOException      si falla la escritura
     */
    private void mostrarError(HttpServletRequest peticion, HttpServletResponse respuesta,
            String codigo, String mensaje) throws ServletException, IOException {
        peticion.setAttribute(SesionWeb.ATRIBUTO_ERROR,
                escapar(Formato.resultado(codigo, mensaje)));
        peticion.getRequestDispatcher("/" + SesionWeb.PAGINA_LOGIN).forward(peticion, respuesta);
    }

    /**
     * @param peticion petición del navegador
     * @param nombre   nombre del parámetro
     * @return el valor del parámetro, o vacío
     */
    private static String valor(HttpServletRequest peticion, String nombre) {
        String valor = peticion.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    /**
     * Escapa los caracteres del texto para que la página los muestre tal
     * cual y no los interprete como HTML.
     *
     * @param texto texto a escapar
     * @return el texto escapado
     */
    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
