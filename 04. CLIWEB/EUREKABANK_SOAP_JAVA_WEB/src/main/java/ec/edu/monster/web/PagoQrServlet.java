package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorPagoQr;
import ec.edu.monster.web.modelo.RespuestaComercioQr;
import ec.edu.monster.web.modelo.RespuestaPagoQr;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import ec.edu.monster.web.util.Formato;
import ec.edu.monster.web.util.Texto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

/**
 * Mashup de pagos QR: identifica el comercio de un código QR y paga desde una
 * cuenta del cliente.
 *
 * <p>Usa POST para todo: el contenido del QR y la cuenta no deben viajar en la
 * URL. La clave de idempotencia se genera al mostrar el formulario y solo se
 * cambia tras un pago exitoso; así, reenviar el mismo formulario no cobra dos
 * veces.
 */
public class PagoQrServlet extends HttpServlet {

    /** Página del pago QR. */
    public static final String PAGINA_PAGO_QR = "/pago-qr.jsp";

    /** Acción del formulario que consulta el comercio. */
    public static final String ACCION_CONSULTAR = "consultar";

    /** Acción del formulario que paga. */
    public static final String ACCION_PAGAR = "pagar";

    /** Mensaje del servidor cuando el pago ya se había registrado con la misma clave. */
    public static final String MENSAJE_PAGO_REPETIDO = "Este pago ya fue registrado anteriormente";

    private static final long serialVersionUID = 1L;

    private IClienteEUREKABANK cliente;

    @Override
    public void init() throws ServletException {
        cliente = ConfiguracionWeb.cliente(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setAttribute("clave", UUID.randomUUID().toString());
        mostrar(peticion, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String contenido = valor(peticion, "contenidoQr");
        String cuenta = valor(peticion, "cuentaOrigen");
        String monto = valor(peticion, "monto");
        String clave = valor(peticion, "clave");
        peticion.setAttribute("contenidoQr", Texto.html(contenido));
        peticion.setAttribute("cuentaOrigen", Texto.html(cuenta));
        peticion.setAttribute("monto", Texto.html(monto));
        peticion.setAttribute("clave", clave.isEmpty() ? UUID.randomUUID().toString() : clave);

        ControladorPagoQr controlador = new ControladorPagoQr(cliente, sesion(peticion));
        try {
            if (ACCION_CONSULTAR.equals(valor(peticion, "accion"))) {
                consultar(peticion, respuesta, controlador, contenido);
                return;
            }
            pagar(peticion, respuesta, controlador, contenido, cuenta, monto, clave);
        } catch (ExcepcionServicio e) {
            peticion.setAttribute("error", Texto.html(Formato.resultado(e.getCodigo(), e.getMessage())));
            mostrar(peticion, respuesta);
        }
    }

    private void consultar(HttpServletRequest peticion, HttpServletResponse respuesta,
            ControladorPagoQr controlador, String contenido) throws ServletException, IOException {
        RespuestaComercioQr sobre = controlador.consultarComercio(contenido);
        if (SesionWeb.esSesionCaducada(sobre.getCodigo())) {
            SesionWeb.caducar(peticion, respuesta, Formato.resultado(sobre.getCodigo(), sobre.getMensaje()));
            return;
        }
        if (!"OK".equals(sobre.getEstado()) || sobre.getComercio() == null) {
            peticion.setAttribute("error", Texto.html(Formato.resultado(sobre.getCodigo(), sobre.getMensaje())));
        } else {
            peticion.setAttribute("comercio", Texto.html(sobre.getComercio().getNombre()));
            peticion.setAttribute("moneda", Texto.html(sobre.getComercio().getMoneda()));
        }
        mostrar(peticion, respuesta);
    }

    private void pagar(HttpServletRequest peticion, HttpServletResponse respuesta,
            ControladorPagoQr controlador, String contenido, String cuenta, String monto, String clave)
            throws ServletException, IOException {
        RespuestaPagoQr sobre = controlador.pagar(contenido, cuenta, monto, clave);
        if (SesionWeb.esSesionCaducada(sobre.getCodigo())) {
            SesionWeb.caducar(peticion, respuesta, Formato.resultado(sobre.getCodigo(), sobre.getMensaje()));
            return;
        }
        if (!"OK".equals(sobre.getEstado()) || sobre.getPago() == null) {
            peticion.setAttribute("error", Texto.html(Formato.resultado(sobre.getCodigo(), sobre.getMensaje())));
            conservarComercio(peticion, controlador, contenido);
            mostrar(peticion, respuesta);
            return;
        }
        boolean repetido = sobre.getSaldoNuevo() == null;
        peticion.setAttribute("exito", repetido ? MENSAJE_PAGO_REPETIDO : "Pago realizado correctamente");
        peticion.setAttribute("referencia", Texto.html(sobre.getPago().getReferencia()));
        peticion.setAttribute("nombreComercio", Texto.html(sobre.getPago().getNombreComercio()));
        peticion.setAttribute("montoPagado", Formato.monto(sobre.getPago().getMonto()));
        peticion.setAttribute("moneda", Texto.html(sobre.getPago().getMoneda()));
        if (!repetido) {
            peticion.setAttribute("saldoNuevo", Formato.monto(sobre.getSaldoNuevo()));
            // Pago nuevo: el siguiente formulario usa otra clave.
            peticion.setAttribute("clave", UUID.randomUUID().toString());
        }
        mostrar(peticion, respuesta);
    }

    private void conservarComercio(HttpServletRequest peticion, ControladorPagoQr controlador,
            String contenido) {
        RespuestaComercioQr sobre = controlador.consultarComercio(contenido);
        if ("OK".equals(sobre.getEstado()) && sobre.getComercio() != null) {
            peticion.setAttribute("comercio", Texto.html(sobre.getComercio().getNombre()));
            peticion.setAttribute("moneda", Texto.html(sobre.getComercio().getMoneda()));
        }
    }

    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.getRequestDispatcher(PAGINA_PAGO_QR).forward(peticion, respuesta);
    }

    private static SesionUsuario sesion(HttpServletRequest peticion) {
        SesionUsuario sesionUsuario = new SesionUsuario();
        sesionUsuario.setToken(SesionWeb.tokenDe(peticion));
        return sesionUsuario;
    }

    private static String valor(HttpServletRequest peticion, String nombre) {
        String valor = peticion.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
