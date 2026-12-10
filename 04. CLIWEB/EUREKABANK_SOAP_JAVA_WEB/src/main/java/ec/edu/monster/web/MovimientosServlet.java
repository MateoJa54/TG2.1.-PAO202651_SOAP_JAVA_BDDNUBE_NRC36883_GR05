package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorMovimientos;
import ec.edu.monster.web.modelo.MovimientoDTO;
import ec.edu.monster.web.modelo.RespuestaMovimientos;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import ec.edu.monster.web.util.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet de la consulta de movimientos (CU-04).
 *
 * <p>Toma el token de la sesión, pide los movimientos de la cuenta que llega
 * en la petición y reenvía el resultado a {@code movimientos.jsp}. Los datos
 * llegan a la página como atributos de la petición: el JSP no llama al
 * servidor ni decide nada.
 */
public class MovimientosServlet extends HttpServlet {

    /** Parámetro de la petición con el código de la cuenta. */
    public static final String PARAMETRO_CUENTA = "cuenta";

    /** Atributo de la petición con las filas de la tabla de movimientos. */
    public static final String ATRIBUTO_FILAS = "filas";

    /** Atributo de la petición con la cuenta consultada. */
    public static final String ATRIBUTO_CUENTA = "cuenta";

    /** Atributo de la petición con el mensaje de error. */
    public static final String ATRIBUTO_ERROR = "error";

    /** Página de movimientos. */
    public static final String PAGINA_MOVIMIENTOS = "/movimientos.jsp";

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
     * Muestra los movimientos de la cuenta de la petición.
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
        ControladorMovimientos controlador = new ControladorMovimientos(cliente, sesionUsuario);
        RespuestaMovimientos sobre;
        try {
            sobre = controlador.consultarMovimientos(cuenta);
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
        peticion.setAttribute(ATRIBUTO_FILAS, filas(sobre.getMovimientos()));
        peticion.getRequestDispatcher(PAGINA_MOVIMIENTOS).forward(peticion, respuesta);
    }

    /**
     * Convierte los movimientos en filas de texto para la tabla de la página.
     *
     * @param movimientos movimientos que devolvió el servidor
     * @return las filas, con los importes ya formateados
     */
    private static List<String[]> filas(List<MovimientoDTO> movimientos) {
        List<String[]> filas = new ArrayList<>();
        if (movimientos == null) {
            return filas;
        }
        for (MovimientoDTO movimiento : movimientos) {
            filas.add(new String[] {
                    escapar(Formato.entero(movimiento.getNumero())),
                    escapar(Formato.texto(movimiento.getFecha())),
                    escapar(Formato.texto(movimiento.getTipoCodigo()) + " "
                            + Formato.texto(movimiento.getTipoDescripcion())),
                    escapar(Formato.texto(movimiento.getTipoAccion())),
                    escapar(Formato.monto(movimiento.getImporte()))});
        }
        return filas;
    }

    /**
     * Muestra un error y vuelve a la página de movimientos.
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
        peticion.getRequestDispatcher(PAGINA_MOVIMIENTOS).forward(peticion, respuesta);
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
