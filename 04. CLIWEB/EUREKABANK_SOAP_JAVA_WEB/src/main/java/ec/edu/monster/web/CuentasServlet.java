package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorCuentas;
import ec.edu.monster.web.modelo.CuentaDTO;
import ec.edu.monster.web.modelo.RespuestaCuentas;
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
 * Servlet del listado de cuentas (CU-03).
 *
 * <p>Toma el token de la sesión, pide las cuentas del cliente con la cédula
 * que llega en la petición y reenvía el resultado a {@code cuentas.jsp}. Los
 * datos llegan a la página como atributos de la petición: el JSP no llama al
 * servidor ni decide nada.
 */
public class CuentasServlet extends HttpServlet {

    /** Parámetro de la petición con la cédula del cliente. */
    public static final String PARAMETRO_CEDULA = "cedula";

    /** Atributo de la petición con las filas de la tabla de cuentas. */
    public static final String ATRIBUTO_FILAS = "filas";

    /** Atributo de la petición con la cédula consultada. */
    public static final String ATRIBUTO_CEDULA = "cedula";

    /** Atributo de la petición con el nombre del cliente. */
    public static final String ATRIBUTO_CLIENTE = "nombreCliente";

    /** Atributo de la petición con el mensaje de error. */
    public static final String ATRIBUTO_ERROR = "error";

    /** Página de cuentas. */
    public static final String PAGINA_CUENTAS = "/cuentas.jsp";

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
     * Muestra las cuentas del cliente con la cédula de la petición.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @throws ServletException si falla el reenvío
     * @throws IOException      si falla la escritura
     */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String cedula = valor(peticion, PARAMETRO_CEDULA);
        peticion.setAttribute(ATRIBUTO_CEDULA, escapar(cedula));
        SesionUsuario sesionUsuario = new SesionUsuario();
        sesionUsuario.setToken(SesionWeb.tokenDe(peticion));
        ControladorCuentas controlador = new ControladorCuentas(cliente, sesionUsuario);
        RespuestaCuentas sobre;
        try {
            sobre = controlador.listarCuentas(cedula);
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
        peticion.setAttribute(ATRIBUTO_CLIENTE, escapar(Formato.texto(sobre.getNombreCliente())));
        peticion.setAttribute(ATRIBUTO_FILAS, filas(sobre.getCuentas()));
        peticion.getRequestDispatcher(PAGINA_CUENTAS).forward(peticion, respuesta);
    }

    /**
     * Convierte las cuentas en filas de texto para la tabla de la página.
     *
     * @param cuentas cuentas que devolvió el servidor
     * @return las filas, con los importes ya formateados
     */
    private static List<String[]> filas(List<CuentaDTO> cuentas) {
        List<String[]> filas = new ArrayList<>();
        if (cuentas == null) {
            return filas;
        }
        for (CuentaDTO cuenta : cuentas) {
            filas.add(new String[] {
                    escapar(Formato.texto(cuenta.getCodigo())),
                    escapar(Formato.texto(cuenta.getDescripcionMoneda())),
                    escapar(Formato.monto(cuenta.getSaldo())),
                    escapar(Formato.texto(cuenta.getEstado()))});
        }
        return filas;
    }

    /**
     * Muestra un error y vuelve a la página de cuentas.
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
        peticion.getRequestDispatcher(PAGINA_CUENTAS).forward(peticion, respuesta);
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
