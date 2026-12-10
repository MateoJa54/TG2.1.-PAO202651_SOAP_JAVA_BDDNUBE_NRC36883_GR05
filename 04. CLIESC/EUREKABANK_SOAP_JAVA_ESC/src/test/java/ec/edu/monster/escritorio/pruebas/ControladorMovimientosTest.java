package ec.edu.monster.escritorio.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.escritorio.controlador.ControladorMovimientos;
import ec.edu.monster.escritorio.modelo.RespuestaMovimiento;
import ec.edu.monster.escritorio.modelo.RespuestaTransferencia;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las operaciones de la cuenta (CU-05 a CU-07).
 */
class ControladorMovimientosTest {

    private ClienteFalso cliente;
    private SesionUsuario sesion;
    private ControladorMovimientos controlador;

    @BeforeEach
    void preparar() {
        cliente = new ClienteFalso();
        sesion = new SesionUsuario();
        sesion.setToken(ClienteFalso.TOKEN);
        controlador = new ControladorMovimientos(cliente, sesion);
    }

    @Test
    @DisplayName("Un monto de cero llega al servidor tal cual: la regla la decide el servidor")
    void montoCeroLlegaAlServidor() {
        controlador.depositar(ClienteFalso.CUENTA, BigDecimal.ZERO);

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertEquals(0, BigDecimal.ZERO.compareTo(cliente.ultimoMonto));
    }

    @Test
    @DisplayName("Un monto negativo llega al servidor sin cambios")
    void montoNegativoLlegaAlServidor() {
        controlador.depositar(ClienteFalso.CUENTA, new BigDecimal("-25.00"));

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertEquals(new BigDecimal("-25.00"), cliente.ultimoMonto);
    }

    @Test
    @DisplayName("Un monto con tres decimales no se redondea: llega con su escala para que el servidor lo rechace")
    void montoConTresDecimalesLlegaSinRedondear() {
        controlador.depositar(ClienteFalso.CUENTA, new BigDecimal("10.555"));

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertEquals(new BigDecimal("10.555"), cliente.ultimoMonto);
        assertEquals(3, cliente.ultimoMonto.scale());
    }

    @Test
    @DisplayName("Un retiro con monto cero llega al servidor")
    void retiroConMontoCeroLlegaAlServidor() {
        controlador.retirar(ClienteFalso.CUENTA, BigDecimal.ZERO);

        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("Una transferencia con monto de tres decimales llega al servidor sin redondear")
    void transferenciaConMontoInvalidoLlegaAlServidor() {
        controlador.transferir(ClienteFalso.CUENTA, ClienteFalso.CUENTA_DESTINO,
                new BigDecimal("10.555"));

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertEquals(new BigDecimal("10.555"), cliente.ultimoMonto);
    }

    @Test
    @DisplayName("Un monto con un decimal se envía con su escala original")
    void montoConUnDecimalSeEnviaSinCambiarlo() {
        controlador.depositar(ClienteFalso.CUENTA, new BigDecimal("10.5"));

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertEquals(new BigDecimal("10.5"), cliente.ultimoMonto);
    }

    @Test
    @DisplayName("Un depósito válido llega al servidor con el token de la sesión")
    void depositoValidoLlegaAlServidor() {
        RespuestaMovimiento respuesta = controlador.depositar(ClienteFalso.CUENTA,
                new BigDecimal("10.50"));

        assertEquals("OK", respuesta.getEstado());
        assertEquals(1, cliente.cantidadDeLlamadas());
        assertEquals(ClienteFalso.TOKEN, cliente.ultimoToken);
    }

    @Test
    @DisplayName("Una transferencia con la misma cuenta en origen y destino también llega al servidor")
    void transferenciaEntreLaMismaCuentaLlegaAlServidor() {
        controlador.transferir(ClienteFalso.CUENTA, ClienteFalso.CUENTA, new BigDecimal("10.00"));

        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("Una cuenta vacía devuelve DAT-001 sin llamar al servidor")
    void cuentaVaciaDevuelveDat001() {
        RespuestaMovimiento respuesta = controlador.depositar("", new BigDecimal("10.00"));

        assertEquals("DAT-001", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }
}
