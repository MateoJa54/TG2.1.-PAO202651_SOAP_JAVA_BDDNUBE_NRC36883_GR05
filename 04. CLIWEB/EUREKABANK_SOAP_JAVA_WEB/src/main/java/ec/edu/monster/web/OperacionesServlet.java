package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorMovimientos;
import ec.edu.monster.web.modelo.RespuestaBase;
import ec.edu.monster.web.modelo.RespuestaMovimiento;
import ec.edu.monster.web.modelo.RespuestaTransferencia;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import ec.edu.monster.web.util.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * Servlet de las operaciones de la cuenta (CU-05 a CU-07): depósito, retiro y
 * transferencia.
 *
 * <p>Recibe la operación, la cuenta, la cuenta de destino y el monto, llama
 * al controlador de movimientos y reenvía el resultado a
 * {@code operacion.jsp}.
 *
 * <p>El cliente no reimplementa las reglas del banco: solo revisa que la
 * operación exista y que el monto sea un número. El rango del monto y la
 * cuenta de destino los decide el servidor.
 */
public class OperacionesServlet extends HttpServlet {

    /** Parámetro de la petición con la operación: deposito, retiro o transferencia. */
    public static final String PARAMETRO_OPERACION = "operacion";

    /** Parámetro de la petición con el código de la cuenta. */
    public static final String PARAMETRO_CUENTA = "cuenta";

    /** Parámetro de la petición con el código de la cuenta de destino. */
    public static final String PARAMETRO_CUENTA_DESTINO = "cuentaDestino";

    /** Parámetro de la petición con el monto de la operación. */
    public static final String PARAMETRO_MONTO = "monto";

    /** Operación de depósito. */
    public static final String OPERACION_DEPOSITO = "deposito";

    /** Operación de retiro. */
    public static final String OPERACION_RETIRO = "retiro";

    /** Operación de transferencia. */
    public static final String OPERACION_TRANSFERENCIA = "transferencia";

    /** Atributo de la petición con el mensaje literal del servidor. */
    public static final String ATRIBUTO_RESULTADO = "resultado";

    /** Atributo de la petición con el mensaje de error. */
    public static final String ATRIBUTO_ERROR = "error";

    /** Atributo de la petición con el saldo después de la operación. */
    public static final String ATRIBUTO_SALDO = "saldo";

    /** Atributo de la petición con la cuenta usada. */
    public static final String ATRIBUTO_CUENTA = "cuenta";

    /** Atributo de la petición con la cuenta de destino usada. */
    public static final String ATRIBUTO_CUENTA_DESTINO = "cuentaDestino";

    /** Atributo de la petición con el monto usado. */
    public static final String ATRIBUTO_MONTO = "monto";

    /** Código del catálogo para un monto que no es un número. */
    public static final String CODIGO_MONTO = "MON-001";

    /** Mensaje literal del catálogo para un monto que no cumple las reglas. */
    public static final String MENSAJE_MONTO =
            "El monto debe ser mayor que cero y con máximo dos decimales";

    /** Código del catálogo para una petición con datos incompletos. */
    public static final String CODIGO_DATOS = "DAT-001";

    /** Mensaje literal del catálogo para una petición con datos incompletos. */
    public static final String MENSAJE_DATOS =
            "Los datos de la petición están incompletos o son incorrectos";

    /** Página de operaciones. */
    public static final String PAGINA_OPERACION = "/operacion.jsp";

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
     * Muestra el formulario al entrar desde el menú.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @throws ServletException si falla el reenvío
     * @throws IOException      si falla la escritura
     */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.getRequestDispatcher(PAGINA_OPERACION).forward(peticion, respuesta);
    }

    /**
     * Ejecuta la operación pedida y reenvía el resultado a la página.
     *
     * @param peticion  petición del navegador
     * @param respuesta respuesta del contenedor
     * @throws ServletException si falla el reenvío
     * @throws IOException      si falla la escritura
     */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String operacion = texto(peticion.getParameter(PARAMETRO_OPERACION));
        String cuenta = texto(peticion.getParameter(PARAMETRO_CUENTA));
        String destino = texto(peticion.getParameter(PARAMETRO_CUENTA_DESTINO));
        String textoMonto = texto(peticion.getParameter(PARAMETRO_MONTO));
        peticion.setAttribute(ATRIBUTO_CUENTA, escapar(cuenta));
        peticion.setAttribute(ATRIBUTO_CUENTA_DESTINO, escapar(destino));
        peticion.setAttribute(ATRIBUTO_MONTO, escapar(textoMonto));

        if (!OPERACION_DEPOSITO.equals(operacion) && !OPERACION_RETIRO.equals(operacion)
                && !OPERACION_TRANSFERENCIA.equals(operacion)) {
            mostrarError(peticion, respuesta, CODIGO_DATOS, MENSAJE_DATOS);
            return;
        }
        BigDecimal monto = interpretarMonto(textoMonto);
        if (monto == null) {
            mostrarError(peticion, respuesta, CODIGO_MONTO, MENSAJE_MONTO);
            return;
        }
        SesionUsuario sesionUsuario = new SesionUsuario();
        sesionUsuario.setToken(SesionWeb.tokenDe(peticion));
        ControladorMovimientos controlador = new ControladorMovimientos(cliente, sesionUsuario);
        try {
            RespuestaBase sobre = ejecutar(controlador, operacion, cuenta, destino, monto);
            if (SesionWeb.esSesionCaducada(sobre.getCodigo())) {
                SesionWeb.caducar(peticion, respuesta,
                        Formato.resultado(sobre.getCodigo(), sobre.getMensaje()));
                return;
            }
            if (!"OK".equals(sobre.getEstado())) {
                mostrarError(peticion, respuesta, sobre.getCodigo(), sobre.getMensaje());
                return;
            }
            peticion.setAttribute(ATRIBUTO_RESULTADO, escapar(sobre.getMensaje()));
            peticion.setAttribute(ATRIBUTO_SALDO, escapar(saldo(sobre)));
        } catch (ExcepcionServicio e) {
            mostrarError(peticion, respuesta, e.getCodigo(), e.getMessage());
            return;
        }
        peticion.getRequestDispatcher(PAGINA_OPERACION).forward(peticion, respuesta);
    }

    /**
     * Llama al método del controlador que corresponde a la operación.
     *
     * @param controlador controlador de movimientos
     * @param operacion   operación pedida
     * @param cuenta      código de la cuenta
     * @param destino     código de la cuenta de destino
     * @param monto       importe de la operación
     * @return la respuesta del servidor
     */
    private static RespuestaBase ejecutar(ControladorMovimientos controlador, String operacion,
            String cuenta, String destino, BigDecimal monto) {
        if (OPERACION_TRANSFERENCIA.equals(operacion)) {
            return controlador.transferir(cuenta, destino, monto);
        }
        if (OPERACION_RETIRO.equals(operacion)) {
            return controlador.retirar(cuenta, monto);
        }
        return controlador.depositar(cuenta, monto);
    }

    /**
     * Arma el saldo que quedó después de la operación.
     *
     * @param sobre respuesta del servidor
     * @return el saldo, con dos decimales
     */
    private static String saldo(RespuestaBase sobre) {
        if (sobre instanceof RespuestaTransferencia) {
            RespuestaTransferencia transferencia = (RespuestaTransferencia) sobre;
            return "Saldo origen: " + Formato.monto(transferencia.getSaldoOrigen())
                    + ". Saldo destino: " + Formato.monto(transferencia.getSaldoDestino());
        }
        RespuestaMovimiento movimiento = (RespuestaMovimiento) sobre;
        return "Saldo nuevo: " + Formato.monto(movimiento.getSaldoNuevo());
    }

    /**
     * Muestra un error y vuelve a la página de operaciones.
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
        peticion.getRequestDispatcher(PAGINA_OPERACION).forward(peticion, respuesta);
    }

    /**
     * Convierte el texto de la petición en un número. El cliente no revisa el
     * rango: eso lo decide el servidor.
     *
     * @param texto texto de la petición
     * @return el número, o {@code null} si el texto no es un número
     */
    public static BigDecimal interpretarMonto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * @param valor texto de la petición
     * @return el texto limpio, o vacío
     */
    private static String texto(String valor) {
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
