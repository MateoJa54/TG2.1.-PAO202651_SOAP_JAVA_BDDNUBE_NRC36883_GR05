package ec.edu.monster.web;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.controlador.ControladorConversion;
import ec.edu.monster.web.mashup.conversion.FrankfurterProvider;
import ec.edu.monster.web.mashup.conversion.ServicioConversion;
import ec.edu.monster.web.mashup.conversion.ServicioConversion.Conversion;
import ec.edu.monster.web.mashup.conversion.TasaNoDisponibleException;
import ec.edu.monster.web.modelo.RespuestaCuenta;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import ec.edu.monster.web.util.Formato;
import ec.edu.monster.web.util.Texto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Mashup de conversión monetaria: convierte el saldo de una cuenta del banco
 * con la tasa de Frankfurter. Es informativo y no modifica el saldo.
 */
public class ConversionServlet extends HttpServlet {

    /** Página de conversión. */
    public static final String PAGINA_CONVERSION = "/conversion.jsp";

    /** Monedas que se ofrecen en el formulario. */
    public static final String[] MONEDAS = {"PEN", "USD", "EUR", "GBP", "CHF", "CAD", "MXN", "COP", "BRL"};

    private static final String MENSAJE_TASA = "No se pudo obtener la tasa de cambio. Inténtalo más tarde.";
    private static final long serialVersionUID = 1L;

    private IClienteEUREKABANK cliente;
    private ServicioConversion conversion;

    @Override
    public void init() throws ServletException {
        cliente = ConfiguracionWeb.cliente(getServletContext());
        conversion = new ServicioConversion(new FrankfurterProvider());
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String cuenta = valor(peticion, "cuenta");
        String origen = valorONulo(peticion, "origen", "PEN");
        String destino = valorONulo(peticion, "destino", "USD");
        peticion.setAttribute("cuenta", Texto.html(cuenta));
        peticion.setAttribute("origen", origen);
        peticion.setAttribute("destino", destino);
        peticion.setAttribute("monedas", MONEDAS);
        if (cuenta.isEmpty()) {
            peticion.getRequestDispatcher(PAGINA_CONVERSION).forward(peticion, respuesta);
            return;
        }
        SesionUsuario sesionUsuario = new SesionUsuario();
        sesionUsuario.setToken(SesionWeb.tokenDe(peticion));
        ControladorConversion controlador = new ControladorConversion(cliente, sesionUsuario, conversion);
        try {
            ControladorConversion.Resultado resultado = controlador.convertirSaldo(cuenta, origen, destino);
            RespuestaCuenta sobre = resultado.sobre();
            if (SesionWeb.esSesionCaducada(sobre.getCodigo())) {
                SesionWeb.caducar(peticion, respuesta, Formato.resultado(sobre.getCodigo(), sobre.getMensaje()));
                return;
            }
            if (!"OK".equals(sobre.getEstado()) || resultado.conversion() == null) {
                mostrarError(peticion, respuesta, Formato.resultado(sobre.getCodigo(), sobre.getMensaje()));
                return;
            }
            publicar(peticion, resultado.conversion());
        } catch (ExcepcionServicio e) {
            mostrarError(peticion, respuesta, Formato.resultado(e.getCodigo(), e.getMessage()));
            return;
        } catch (TasaNoDisponibleException e) {
            mostrarError(peticion, respuesta, MENSAJE_TASA);
            return;
        } catch (IllegalArgumentException e) {
            mostrarError(peticion, respuesta, e.getMessage());
            return;
        }
        peticion.getRequestDispatcher(PAGINA_CONVERSION).forward(peticion, respuesta);
    }

    private static void publicar(HttpServletRequest peticion, Conversion resultado) {
        peticion.setAttribute("saldo", Formato.monto(resultado.saldo()));
        peticion.setAttribute("equivalente", Formato.monto(resultado.equivalente()));
        peticion.setAttribute("tasa", resultado.tasa().tasa().toPlainString());
        peticion.setAttribute("fechaTasa", resultado.tasa().fecha().toString());
    }

    private void mostrarError(HttpServletRequest peticion, HttpServletResponse respuesta, String mensaje)
            throws ServletException, IOException {
        peticion.setAttribute("error", Texto.html(mensaje));
        peticion.getRequestDispatcher(PAGINA_CONVERSION).forward(peticion, respuesta);
    }

    private static String valor(HttpServletRequest peticion, String nombre) {
        String valor = peticion.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private static String valorONulo(HttpServletRequest peticion, String nombre, String predeterminado) {
        String valor = valor(peticion, nombre);
        return valor.isEmpty() ? predeterminado : valor.toUpperCase(java.util.Locale.ROOT);
    }
}
