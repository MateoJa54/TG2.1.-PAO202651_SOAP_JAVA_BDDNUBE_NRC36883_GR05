package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorCostos;
import ec.edu.monster.web.modelo.RespuestaCostos;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import ec.edu.monster.web.util.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet de la proyección de costos de mantenimiento (CU-08).
 *
 * <p>Toma el token de la sesión, pide la proyección de la cuenta que llega en
 * la petición y reenvía el resultado a {@code costos.jsp}.
 */
public class CostosServlet extends HttpServlet {

    /** Parámetro de la petición con el código de la cuenta. */
    public static final String PARAMETRO_CUENTA = "cuenta";

    /** Atributo de la petición con la cuenta consultada. */
    public static final String ATRIBUTO_CUENTA = "cuenta";

    /** Atributo de la petición con el saldo actual. */
    public static final String ATRIBUTO_SALDO = "saldo";

    /** Atributo de la petición con el costo de mantenimiento. */
    public static final String ATRIBUTO_MANTENIMIENTO = "costoMantenimiento";

    /** Atributo de la petición con el costo por movimiento. */
    public static final String ATRIBUTO_MOVIMIENTO = "costoMovimiento";

    /** Atributo de la petición con el interés proyectado. */
    public static final String ATRIBUTO_INTERES = "interesProyectado";

    /** Atributo de la petición con el límite de mantenimiento. */
    public static final String ATRIBUTO_LIMITE = "limiteMantenimiento";

    /** Atributo de la petición con las operaciones sin costo. */
    public static final String ATRIBUTO_OPERACIONES = "operacionesSinCosto";

    /** Atributo de la petición con el mensaje de error. */
    public static final String ATRIBUTO_ERROR = "error";

    /** Página de costos. */
    public static final String PAGINA_COSTOS = "/costos.jsp";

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
     * Muestra la proyección de costos de la cuenta de la petición.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @throws ServletException si falla el reenvío
     * @throws IOException      si falla la escritura
     */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String cuenta = valor(peticion, PARAMETRO_CUENTA);
        peticion.setAttribute(ATRIBUTO_CUENTA, escapar(cuenta));
        SesionUsuario sesionUsuario = new SesionUsuario();
        sesionUsuario.setToken(SesionWeb.tokenDe(peticion));
        ControladorCostos controlador = new ControladorCostos(cliente, sesionUsuario);
        RespuestaCostos sobre;
        try {
            sobre = controlador.consultarCostos(cuenta);
        } catch (ExcepcionServicio e) {
            mostrarError(peticion, respuesta, e.getCodigo(), e.getMessage());
            return;
        }
        if (SesionWeb.esSesionCaducada(sobre.getCodigo())) {
            SesionWeb.caducar(peticion, respuesta,
                    Formato.resultado(sobre.getCodigo(), sobre.getMensaje()));
            return;
        }
        if (!"OK".equals(sobre.getEstado())) {
            mostrarError(peticion, respuesta, sobre.getCodigo(), sobre.getMensaje());
            return;
        }
        peticion.setAttribute(ATRIBUTO_SALDO, escapar(Formato.monto(sobre.getSaldoActual())));
        peticion.setAttribute(ATRIBUTO_MANTENIMIENTO,
                escapar(Formato.monto(sobre.getCostoMantenimiento())));
        peticion.setAttribute(ATRIBUTO_MOVIMIENTO, escapar(Formato.monto(sobre.getCostoMovimiento())));
        peticion.setAttribute(ATRIBUTO_INTERES, escapar(Formato.monto(sobre.getInteresProyectado())));
        peticion.setAttribute(ATRIBUTO_LIMITE,
                escapar(Formato.monto(sobre.getLimiteMantenimiento())));
        peticion.setAttribute(ATRIBUTO_OPERACIONES,
                escapar(Formato.entero(sobre.getOperacionesSinCosto())));
        peticion.getRequestDispatcher(PAGINA_COSTOS).forward(peticion, respuesta);
    }

    /**
     * Muestra un error y vuelve a la página de costos.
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
        peticion.setAttribute(ATRIBUTO_ERROR, escapar(Formato.resultado(codigo, mensaje)));
        peticion.getRequestDispatcher(PAGINA_COSTOS).forward(peticion, respuesta);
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
