package ec.edu.monster.web.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.web.controlador.ControladorAgencias;
import ec.edu.monster.web.controlador.ControladorConversion;
import ec.edu.monster.web.controlador.ControladorPagoQr;
import ec.edu.monster.web.mashup.conversion.ProveedorTasas;
import ec.edu.monster.web.mashup.conversion.ServicioConversion;
import ec.edu.monster.web.mashup.conversion.TasaCambio;
import ec.edu.monster.web.modelo.RespuestaAgencias;
import ec.edu.monster.web.modelo.RespuestaPagoQr;
import ec.edu.monster.web.modelo.SesionUsuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los tres mashups del cliente web (conversión, pagos QR y agencias)
 * contra el servidor simulado {@link ClienteFalso}.
 */
class MashupTest {

    private ClienteFalso cliente;
    private SesionUsuario sesion;

    @BeforeEach
    void preparar() {
        cliente = new ClienteFalso();
        sesion = new SesionUsuario();
        sesion.setToken(ClienteFalso.TOKEN);
    }

    private static SesionUsuario sinSesion() {
        return new SesionUsuario();
    }

    // ---- Pagos QR --------------------------------------------------------

    @Test
    void pagoSinSesionNoLlegaAlServidor() {
        ControladorPagoQr controlador = new ControladorPagoQr(cliente, sinSesion());
        RespuestaPagoQr respuesta = controlador.pagar("EUREKABANK|PAY|x", "00200002", "10.00", "c1");
        assertEquals("AUTH-003", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    void montosInvalidosNoLlegAnAlServidor() {
        ControladorPagoQr controlador = new ControladorPagoQr(cliente, sesion);
        for (String monto : new String[] {"", "0", "-1", "1.005", "abc"}) {
            RespuestaPagoQr respuesta = controlador.pagar("EUREKABANK|PAY|x", "00200002", monto, "c1");
            assertEquals("MON-001", respuesta.getCodigo(), "monto " + monto);
        }
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    void datosIncompletosNoLlegAnAlServidor() {
        ControladorPagoQr controlador = new ControladorPagoQr(cliente, sesion);
        assertEquals("DAT-001", controlador.pagar("  ", "00200002", "10.00", "c1").getCodigo());
        assertEquals("DAT-001", controlador.pagar("EUREKABANK|PAY|x", "00200002", "10.00", "").getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    void pagoValidoLlevaMontoClaveYTokenAlServidor() {
        ControladorPagoQr controlador = new ControladorPagoQr(cliente, sesion);
        RespuestaPagoQr respuesta = controlador.pagar("  EUREKABANK|PAY|x  ", "00200002", "10.00", "clave-1");
        assertEquals("OK", respuesta.getEstado());
        assertEquals(new BigDecimal("10.00"), cliente.ultimoMontoQr);
        assertEquals("clave-1", cliente.ultimaClaveQr);
        assertEquals(ClienteFalso.TOKEN, cliente.ultimoToken);
        assertTrue(cliente.llamadas.get(0).startsWith("pagarConQr(EUREKABANK|PAY|x,"));
    }

    @Test
    void consultarComercioPasaElContenidoSinEspacios() {
        ControladorPagoQr controlador = new ControladorPagoQr(cliente, sesion);
        var respuesta = controlador.consultarComercio("  EUREKABANK|PAY|x  ");
        assertEquals("OK", respuesta.getEstado());
        assertEquals("Supermercado Los Andes", respuesta.getComercio().getNombre());
        assertTrue(cliente.llamadas.get(0).startsWith("consultarComercioQr(EUREKABANK|PAY|x,"));
    }

    @Test
    void tokenInvalidoDescartaLaSesionLocal() {
        cliente.respuestaPagoQr = ClienteFalso.error(new RespuestaPagoQr(), "AUTH-003",
                "El token de sesión no es válido");
        ControladorPagoQr controlador = new ControladorPagoQr(cliente, sesion);
        controlador.pagar("EUREKABANK|PAY|x", "00200002", "10.00", "c1");
        assertNull(sesion.getToken());
    }

    // ---- Agencias --------------------------------------------------------

    @Test
    void agenciasSinSesionNoLlegAnAlServidor() {
        RespuestaAgencias respuesta = new ControladorAgencias(cliente, sinSesion()).listarAgencias();
        assertEquals("AUTH-003", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    void agenciasConSesionDevuelvenLaUbicacion() {
        RespuestaAgencias respuesta = new ControladorAgencias(cliente, sesion).listarAgencias();
        assertEquals("OK", respuesta.getEstado());
        assertEquals(1, respuesta.getAgencias().size());
        assertEquals(new BigDecimal("-78.4678"), respuesta.getAgencias().get(0).getLongitud());
        assertNotNull(respuesta.getAgencias().get(0).getLatitud());
    }

    // ---- Conversión ------------------------------------------------------

    @Test
    void conversionCalculaElEquivalenteDelSaldoDeLaCuenta() {
        ProveedorTasas tasas = (origen, destino) ->
                new TasaCambio(origen, destino, new BigDecimal("3.75"), LocalDate.of(2026, 12, 7));
        ControladorConversion controlador = new ControladorConversion(cliente, sesion,
                new ServicioConversion(tasas));
        ControladorConversion.Resultado resultado = controlador.convertirSaldo(ClienteFalso.CUENTA, "USD", "PEN");
        assertEquals("OK", resultado.sobre().getEstado());
        // El saldo de la cuenta de prueba es 6800.00.
        assertEquals(new BigDecimal("25500.00"), resultado.conversion().equivalente());
    }

    @Test
    void conversionSinSesionNoLlegaAlServidor() {
        ProveedorTasas tasas = (origen, destino) ->
                new TasaCambio(origen, destino, BigDecimal.ONE, LocalDate.now());
        ControladorConversion controlador = new ControladorConversion(cliente, sinSesion(),
                new ServicioConversion(tasas));
        ControladorConversion.Resultado resultado = controlador.convertirSaldo(ClienteFalso.CUENTA, "USD", "PEN");
        assertEquals("AUTH-003", resultado.sobre().getCodigo());
        assertNull(resultado.conversion());
        assertFalse(cliente.recibioLlamadas());
    }
}
