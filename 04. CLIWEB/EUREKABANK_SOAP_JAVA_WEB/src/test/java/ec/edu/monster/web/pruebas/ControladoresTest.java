package ec.edu.monster.web.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.web.controlador.ControladorAutenticacion;
import ec.edu.monster.web.controlador.ControladorCuentas;
import ec.edu.monster.web.controlador.ControladorCostos;
import ec.edu.monster.web.controlador.ControladorMovimientos;
import ec.edu.monster.web.modelo.RespuestaAutenticacion;
import ec.edu.monster.web.modelo.RespuestaCuentas;
import ec.edu.monster.web.modelo.RespuestaCostos;
import ec.edu.monster.web.modelo.RespuestaMovimiento;
import ec.edu.monster.web.modelo.RespuestaTransferencia;
import ec.edu.monster.web.modelo.SesionUsuario;
import ec.edu.monster.web.util.ExcepcionServicio;
import ec.edu.monster.web.util.HashClave;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los controladores del cliente web.
 */
class ControladoresTest {

    private ClienteFalso cliente;
    private SesionUsuario sesion;

    @BeforeEach
    void preparar() {
        cliente = new ClienteFalso();
        sesion = new SesionUsuario();
        sesion.setToken(ClienteFalso.TOKEN);
    }

    @Test
    @DisplayName("Un usuario vacío devuelve DAT-001 sin llamar al servidor")
    void usuarioVacioDevuelveDat001() {
        ControladorAutenticacion controlador = new ControladorAutenticacion(cliente, sesion);

        RespuestaAutenticacion respuesta = controlador.autenticar("", ClienteFalso.CLAVE);

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("DAT-001", respuesta.getCodigo());
        assertEquals("Los datos de la petición están incompletos o son incorrectos",
                respuesta.getMensaje());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("Una clave vacía devuelve DAT-001 sin llamar al servidor")
    void claveVaciaDevuelveDat001() {
        ControladorAutenticacion controlador = new ControladorAutenticacion(cliente, sesion);

        RespuestaAutenticacion respuesta = controlador.autenticar(ClienteFalso.USUARIO, "");

        assertEquals("DAT-001", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("Un login exitoso guarda la sesión")
    void loginExitosoGuardaLaSesion() {
        ControladorAutenticacion controlador = new ControladorAutenticacion(cliente, sesion);

        RespuestaAutenticacion respuesta = controlador.autenticar(ClienteFalso.USUARIO,
                ClienteFalso.CLAVE);

        assertEquals("OK", respuesta.getEstado());
        assertEquals(ClienteFalso.TOKEN, sesion.getToken());
        assertTrue(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("La clave viaja como hash SHA-256")
    void laClaveViajaHasheada() {
        ControladorAutenticacion controlador = new ControladorAutenticacion(cliente, sesion);

        controlador.autenticar(ClienteFalso.USUARIO, ClienteFalso.CLAVE);

        assertEquals("autenticar(" + ClienteFalso.USUARIO + "," + ClienteFalso.HASH_CLAVE + ")",
                cliente.llamadas.get(0));
    }

    @Test
    @DisplayName("Tras cerrar sesión ya no hay sesión activa")
    void trasCerrarSesionNoHaySesionActiva() {
        ControladorAutenticacion controlador = new ControladorAutenticacion(cliente, sesion);
        controlador.autenticar(ClienteFalso.USUARIO, ClienteFalso.CLAVE);

        controlador.cerrarSesion();

        assertFalse(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Un AUTH-003 del servidor descarta la sesión")
    void auth003DescartaLaSesion() {
        ControladorCuentas controlador = new ControladorCuentas(cliente, sesion);
        cliente.respuestaCuentas = ClienteFalso.error(
                new ec.edu.monster.web.modelo.RespuestaCuentas(), "AUTH-003",
                "El token de sesión no es válido");

        controlador.listarCuentas(ClienteFalso.CEDULA);

        assertFalse(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Un AUTH-004 del servidor descarta la sesión")
    void auth004DescartaLaSesion() {
        ControladorCostos controlador = new ControladorCostos(cliente, sesion);
        cliente.respuestaCostos = ClienteFalso.error(
                new ec.edu.monster.web.modelo.RespuestaCostos(), "AUTH-004",
                "El token de sesión ha expirado, inicie sesión nuevamente");

        controlador.consultarCostos(ClienteFalso.CUENTA);

        assertFalse(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Una cédula vacía devuelve DAT-001 sin llamar al servidor")
    void cedulaVaciaDevuelveDat001() {
        ControladorCuentas controlador = new ControladorCuentas(cliente, sesion);

        RespuestaCuentas respuesta = controlador.listarCuentas("");

        assertEquals("DAT-001", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("Una cuenta vacía en la proyección de costos devuelve DAT-001")
    void cuentaVaciaEnCostosDevuelveDat001() {
        ControladorCostos controlador = new ControladorCostos(cliente, sesion);

        RespuestaCostos respuesta = controlador.consultarCostos("");

        assertEquals("DAT-001", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("Un monto de cero llega al servidor: la regla la decide el servidor")
    void montoCeroLlegaAlServidor() {
        ControladorMovimientos controlador = new ControladorMovimientos(cliente, sesion);

        RespuestaMovimiento respuesta = controlador.depositar(ClienteFalso.CUENTA, BigDecimal.ZERO);

        assertEquals("OK", respuesta.getEstado());
        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("Un monto negativo llega al servidor: la regla la decide el servidor")
    void montoNegativoLlegaAlServidor() {
        ControladorMovimientos controlador = new ControladorMovimientos(cliente, sesion);

        RespuestaMovimiento respuesta = controlador.depositar(ClienteFalso.CUENTA,
                new BigDecimal("-25.00"));

        assertEquals("OK", respuesta.getEstado());
        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("Un monto con tres decimales llega al servidor tal cual")
    void montoConTresDecimalesLlegaAlServidor() {
        ControladorMovimientos controlador = new ControladorMovimientos(cliente, sesion);

        RespuestaMovimiento respuesta = controlador.depositar(ClienteFalso.CUENTA,
                new BigDecimal("10.555"));

        assertEquals("OK", respuesta.getEstado());
        assertEquals(1, cliente.cantidadDeLlamadas());
        assertTrue(cliente.llamadas.get(0).contains("10.555"));
    }

    @Test
    @DisplayName("Una transferencia con la misma cuenta la decide el servidor")
    void transferenciaEntreLaMismaCuentaLaDecideElServidor() {
        cliente.respuestaTransferencia = ClienteFalso.error(
                new RespuestaTransferencia(), "CTA-003",
                "La cuenta origen y la cuenta destino no pueden ser iguales");
        ControladorMovimientos controlador = new ControladorMovimientos(cliente, sesion);

        RespuestaTransferencia respuesta = controlador.transferir(ClienteFalso.CUENTA,
                ClienteFalso.CUENTA, new BigDecimal("10.00"));

        assertEquals("CTA-003", respuesta.getCodigo());
        assertEquals("La cuenta origen y la cuenta destino no pueden ser iguales",
                respuesta.getMensaje());
        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("El hash de Cromero2026 es el del contrato")
    void hashDeCromero2026() {
        assertEquals("891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4",
                HashClave.sha256("Cromero2026"));
    }

    @Test
    @DisplayName("Cuando el cliente falla, el error es SER-001")
    void elFalloDelClienteEsSer001() {
        cliente.servidorApagado = true;
        ControladorCuentas controlador = new ControladorCuentas(cliente, sesion);

        ExcepcionServicio fallo = assertThrows(ExcepcionServicio.class,
                () -> controlador.listarCuentas(ClienteFalso.CEDULA));

        assertEquals("SER-001", fallo.getCodigo());
        assertTrue(fallo.getMessage().startsWith("[SER-001]"));
    }
}
