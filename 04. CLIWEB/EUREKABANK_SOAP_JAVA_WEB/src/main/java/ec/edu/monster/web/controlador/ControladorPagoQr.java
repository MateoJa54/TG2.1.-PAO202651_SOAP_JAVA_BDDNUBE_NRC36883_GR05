package ec.edu.monster.web.controlador;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.modelo.RespuestaComercioQr;
import ec.edu.monster.web.modelo.RespuestaPagoQr;
import ec.edu.monster.web.modelo.SesionUsuario;
import java.math.BigDecimal;

/**
 * Controlador del pago con código QR (mashup de pagos QR).
 *
 * <p>Valida los datos del formulario antes de llamar al servidor: un monto mal
 * escrito o una clave vacía no llegan a moverse dinero. La validación final
 * la vuelve a hacer el servidor; esta sirve para no enviar basura.
 */
public class ControladorPagoQr extends ControladorProtegido {

    /** Código del catálogo para un monto que no es mayor que cero o tiene más de dos decimales. */
    public static final String CODIGO_MONTO_INVALIDO = "MON-001";

    /** Mensaje literal del catálogo para un monto inválido. */
    public static final String MENSAJE_MONTO_INVALIDO =
            "El monto debe ser mayor que cero y con máximo dos decimales";

    /**
     * @param cliente cliente del servicio, obligatorio
     * @param sesion  sesión local del usuario, obligatoria
     */
    public ControladorPagoQr(IClienteEUREKABANK cliente, SesionUsuario sesion) {
        super(cliente, sesion);
    }

    /**
     * Identifica el comercio del código QR antes de confirmar el pago.
     *
     * @param contenidoQr contenido completo del código QR
     * @return el sobre con el comercio, o con el error del catálogo
     */
    public RespuestaComercioQr consultarComercio(String contenidoQr) {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaComercioQr());
        }
        if (contenidoQr == null || contenidoQr.isBlank()) {
            return exigirDato(new RespuestaComercioQr());
        }
        return revisarSesion(cliente.consultarComercioQr(contenidoQr.trim(), obtenerToken()));
    }

    /**
     * Paga un código QR desde una cuenta del cliente.
     *
     * @param contenidoQr       contenido completo del código QR
     * @param cuentaOrigen      cuenta de la que sale el pago
     * @param montoTexto        monto escrito en el formulario
     * @param claveIdempotencia clave del intento de pago, generada por el formulario
     * @return el sobre con el pago y el saldo nuevo, o con el error del catálogo
     */
    public RespuestaPagoQr pagar(String contenidoQr, String cuentaOrigen, String montoTexto,
            String claveIdempotencia) {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaPagoQr());
        }
        if (vacio(contenidoQr) || vacio(cuentaOrigen) || vacio(claveIdempotencia)) {
            return exigirDato(new RespuestaPagoQr());
        }
        BigDecimal monto = montoValido(montoTexto);
        if (monto == null) {
            RespuestaPagoQr invalida = new RespuestaPagoQr();
            invalida.setEstado("ERROR");
            invalida.setCodigo(CODIGO_MONTO_INVALIDO);
            invalida.setMensaje(MENSAJE_MONTO_INVALIDO);
            return invalida;
        }
        return revisarSesion(cliente.pagarConQr(contenidoQr.trim(), cuentaOrigen.trim(), monto,
                claveIdempotencia.trim(), obtenerToken()));
    }

    /**
     * @param texto monto escrito por la persona
     * @return el monto como {@link BigDecimal}, o {@code null} si no es mayor
     *         que cero o tiene más de dos decimales
     */
    static BigDecimal montoValido(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            BigDecimal monto = new BigDecimal(texto.trim());
            if (monto.signum() <= 0 || monto.scale() > 2) {
                return null;
            }
            return monto;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
