package ec.edu.monster.escritorio.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.escritorio.controlador.ControladorCuentas;
import ec.edu.monster.escritorio.controlador.ControladorCostos;
import ec.edu.monster.escritorio.controlador.ControladorMovimientos;
import ec.edu.monster.escritorio.controlador.ControladorProtegido;
import ec.edu.monster.escritorio.modelo.RespuestaBase;
import ec.edu.monster.escritorio.modelo.RespuestaCuentas;
import ec.edu.monster.escritorio.modelo.RespuestaCostos;
import ec.edu.monster.escritorio.modelo.RespuestaMovimiento;
import ec.edu.monster.escritorio.modelo.RespuestaTransferencia;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del comportamiento común de los controladores con sesión.
 */
class ControladorProtegidoTest {

    /** Subclase mínima para poder probar los métodos protegidos. */
    private static final class ControladorDePrueba extends ControladorProtegido {

        private ControladorDePrueba(ClienteFalso cliente, SesionUsuario sesion) {
            super(cliente, sesion);
        }

        private RespuestaBase revisar(RespuestaBase respuesta) {
            return revisarSesion(respuesta);
        }

        private RespuestaCuentas exigir(RespuestaCuentas respuesta) {
            return exigirSesion(respuesta);
        }
    }

    private ClienteFalso cliente;
    private SesionUsuario sesion;
    private ControladorDePrueba controlador;

    @BeforeEach
    void preparar() {
        cliente = new ClienteFalso();
        sesion = new SesionUsuario();
        controlador = new ControladorDePrueba(cliente, sesion);
    }

    @Test
    @DisplayName("Sin token no hay sesión activa")
    void sinTokenNoHaySesionActiva() {
        assertFalse(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Con token hay sesión activa")
    void conTokenHaySesionActiva() {
        sesion.setToken(ClienteFalso.TOKEN);

        assertTrue(controlador.haySesionActiva());
        assertEquals(ClienteFalso.TOKEN, controlador.obtenerToken());
    }

    @Test
    @DisplayName("Un token que el servidor no reconoce se descarta")
    void tokenInvalidoSeDetecta() {
        sesion.setToken(ClienteFalso.TOKEN);
        RespuestaBase respuesta = new RespuestaBase();
        respuesta.setCodigo("AUTH-003");

        controlador.revisar(respuesta);

        assertNull(sesion.getToken());
        assertFalse(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Un token expirado se descarta")
    void tokenExpiradoSeDetecta() {
        sesion.setToken(ClienteFalso.TOKEN);
        RespuestaBase respuesta = new RespuestaBase();
        respuesta.setCodigo("AUTH-004");

        controlador.revisar(respuesta);

        assertNull(sesion.getToken());
        assertFalse(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Un error de negocio no descarta la sesión")
    void errorDeNegocioNoDescartaLaSesion() {
        sesion.setToken(ClienteFalso.TOKEN);
        RespuestaBase respuesta = new RespuestaBase();
        respuesta.setCodigo("CTA-001");

        controlador.revisar(respuesta);

        assertEquals(ClienteFalso.TOKEN, sesion.getToken());
        assertTrue(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Una sesión con expiración pasada no está vigente")
    void expiracionPasadaNoEstaVigente() {
        sesion.setToken(ClienteFalso.TOKEN);
        sesion.setExpiracion(ClienteFalso.EXPIRACION_PASADA);

        assertFalse(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Una sesión con expiración futura está vigente")
    void expiracionFuturaEstaVigente() {
        sesion.setToken(ClienteFalso.TOKEN);
        sesion.setExpiracion(ClienteFalso.EXPIRACION_FUTURA);

        assertTrue(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Una expiración que no se puede leer no rompe el cliente")
    void expiracionInvalidaNoRompe() {
        sesion.setToken(ClienteFalso.TOKEN);
        sesion.setExpiracion("no es una fecha");

        assertTrue(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("Sin sesión, la respuesta lleva el código de token inválido")
    void sinSesionLaRespuestaLlevaAuth003() {
        RespuestaCuentas respuesta = controlador.exigir(new RespuestaCuentas());

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("AUTH-003", respuesta.getCodigo());
        assertEquals("El token de sesión no es válido", respuesta.getMensaje());
    }

    @Test
    @DisplayName("Las dependencias son obligatorias")
    void lasDependenciasSonObligatorias() {
        assertThrows(NullPointerException.class, () -> new ControladorDePrueba(null, sesion));
        assertThrows(NullPointerException.class, () -> new ControladorDePrueba(cliente, null));
    }

    @Test
    @DisplayName("Un AUTH-003 del servidor descarta la sesión del controlador")
    void auth003DelServidorDescartaLaSesion() {
        sesion.setToken(ClienteFalso.TOKEN);
        ControladorCuentas cuentas = new ControladorCuentas(cliente, sesion);
        cliente.respuestaCuentas = ClienteFalso.error(new RespuestaCuentas(), "AUTH-003",
                "El token de sesión no es válido");

        cuentas.listarCuentas(ClienteFalso.CEDULA);

        assertNull(sesion.getToken());
        assertFalse(cuentas.haySesionActiva());
    }

    @Test
    @DisplayName("Un AUTH-004 del servidor descarta la sesión del controlador")
    void auth004DelServidorDescartaLaSesion() {
        sesion.setToken(ClienteFalso.TOKEN);
        ControladorCostos costos = new ControladorCostos(cliente, sesion);
        cliente.respuestaCostos = ClienteFalso.error(new RespuestaCostos(), "AUTH-004",
                "El token de sesión ha expirado, inicie sesión novamente");

        costos.consultarCostos(ClienteFalso.CUENTA);

        assertNull(sesion.getToken());
        assertFalse(costos.haySesionActiva());
    }

    @Test
    @DisplayName("Un error de negocio en un movimiento conserva la sesión")
    void errorDeNegocioEnMovimientosConservaLaSesion() {
        sesion.setToken(ClienteFalso.TOKEN);
        ControladorMovimientos movimientos = new ControladorMovimientos(cliente, sesion);
        cliente.respuestaMovimiento = ClienteFalso.error(new RespuestaMovimiento(), "CTA-002",
                "La cuenta no se encuentra en estado ACTIVO");

        RespuestaMovimiento respuesta = movimientos.depositar(ClienteFalso.CUENTA,
                new BigDecimal("10.00"));

        assertEquals("CTA-002", respuesta.getCodigo());
        assertEquals(ClienteFalso.TOKEN, sesion.getToken());
    }

    @Test
    @DisplayName("Un error de negocio en una transferencia conserva la sesión")
    void errorDeNegocioEnTransferenciaConservaLaSesion() {
        sesion.setToken(ClienteFalso.TOKEN);
        ControladorMovimientos movimientos = new ControladorMovimientos(cliente, sesion);
        cliente.respuestaTransferencia = ClienteFalso.error(new RespuestaTransferencia(), "CTA-004",
                "La cuenta de destino pertenece a una moneda distinta");

        RespuestaTransferencia respuesta = movimientos.transferir(ClienteFalso.CUENTA,
                ClienteFalso.CUENTA_DESTINO, new BigDecimal("10.00"));

        assertEquals("CTA-004", respuesta.getCodigo());
        assertEquals(ClienteFalso.TOKEN, sesion.getToken());
    }
}
