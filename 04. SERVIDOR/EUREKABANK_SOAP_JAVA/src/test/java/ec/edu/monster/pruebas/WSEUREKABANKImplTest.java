package ec.edu.monster.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.controladores.ws.WSEUREKABANKImpl;
import ec.edu.monster.modelos.CuentaDTO;
import ec.edu.monster.modelos.RespuestaAutenticacion;
import ec.edu.monster.modelos.RespuestaBase;
import ec.edu.monster.modelos.RespuestaCostos;
import ec.edu.monster.modelos.RespuestaCuenta;
import ec.edu.monster.modelos.RespuestaCuentas;
import ec.edu.monster.modelos.RespuestaMovimiento;
import ec.edu.monster.modelos.RespuestaMovimientos;
import ec.edu.monster.modelos.RespuestaTransferencia;
import ec.edu.monster.seguridad.ServicioAutenticacion;
import ec.edu.monster.seguridad.TokenServicio;
import ec.edu.monster.servicios.ServicioCostos;
import ec.edu.monster.servicios.ServicioCuentas;
import ec.edu.monster.servicios.ServicioMovimientos;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la fachada del servicio web.
 *
 * <p>La fachada solo delega: cada operacion devuelve siempre el sobre del
 * contrato y un fallo inesperado se convierte en {@code ERR-001}, nunca en una
 * excepcion SOAP.
 */
class WSEUREKABANKImplTest {

    private static final Instant INICIO = Instant.parse("2026-11-03T10:00:00Z");
    private static final String HASH_CROMERO =
            "891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4";

    private Dobles.UsuarioDAOFalso usuarioDAO;
    private Dobles.LogSessionDAOFalso logSessionDAO;
    private Dobles.ClienteDAOFalso clienteDAO;
    private Dobles.CuentaDAOFalso cuentaDAO;
    private Dobles.MovimientoDAOFalso movimientoDAO;
    private TokenServicio tokenServicio;
    private WSEUREKABANKImpl fachada;

    @BeforeEach
    void preparar() {
        usuarioDAO = new Dobles.UsuarioDAOFalso()
                .conUsuario("cromero", "0001", HASH_CROMERO, "ACTIVO",
                        "Carlos Alberto Romero Castillo", "Procesos");
        logSessionDAO = new Dobles.LogSessionDAOFalso();
        clienteDAO = new Dobles.ClienteDAOFalso()
                .conCliente("06914897", "00001", "Eric Gustavo Coronel Castillo");
        cuentaDAO = new Dobles.CuentaDAOFalso()
                .conCuenta(new CuentaDTO("00200002", "01", "Soles", new BigDecimal("6800.00"),
                        "ACTIVO", "00001", "Eric Gustavo Coronel Castillo", "002",
                        "2008-01-09", "123456", 7))
                .conCuenta(new CuentaDTO("00200001", "01", "Soles", new BigDecimal("7000.00"),
                        "ACTIVO", "00008", "Rosa Lizet Flores Chafloque", "002",
                        "2008-01-05", "123456", 20));
        movimientoDAO = new Dobles.MovimientoDAOFalso();
        tokenServicio = new TokenServicio(Duration.ofMinutes(30),
                Clock.fixed(INICIO, ZoneOffset.UTC));
        fachada = construir(new Dobles.UnidadTrabajoFalsa());
    }

    @Test
    void autenticarDevuelveElSobreDeExito() {
        RespuestaAutenticacion respuesta = fachada.autenticar("cromero", "Cromero2026");

        assertEquals("OK", respuesta.getEstado());
        assertEquals("200", respuesta.getCodigo());
        assertNotNull(respuesta.getToken());
    }

    @Test
    void autenticarConClaveIncorrectaDevuelveAuth001() {
        RespuestaAutenticacion respuesta = fachada.autenticar("cromero", "mala");

        assertEquals("AUTH-001", respuesta.getCodigo());
    }

    @Test
    void cerrarSesionDevuelveElSobreDeExito() {
        RespuestaAutenticacion autenticacion = fachada.autenticar("cromero", "Cromero2026");

        RespuestaBase respuesta = fachada.cerrarSesion(autenticacion.getToken());

        assertEquals("OK", respuesta.getEstado());
        assertEquals("Sesión cerrada correctamente", respuesta.getMensaje());
    }

    @Test
    void listarCuentasPorClienteDevuelveElSobreDeExito() {
        String token = tokenServicio.generarToken("0001");

        RespuestaCuentas respuesta = fachada.listarCuentasPorCliente("06914897", token);

        assertEquals("OK", respuesta.getEstado());
        assertEquals("Cuentas consultadas correctamente", respuesta.getMensaje());
    }

    @Test
    void consultarCuentaDevuelveElSobreDeExito() {
        String token = tokenServicio.generarToken("0001");

        RespuestaCuenta respuesta = fachada.consultarCuenta("00200002", token);

        assertEquals("OK", respuesta.getEstado());
        assertEquals("Cuenta consultada correctamente", respuesta.getMensaje());
    }

    @Test
    void consultarMovimientosDevuelveElSobreDeExito() {
        String token = tokenServicio.generarToken("0001");

        RespuestaMovimientos respuesta = fachada.consultarMovimientos("00200002", token);

        assertEquals("OK", respuesta.getEstado());
        assertEquals("Movimientos consultados correctamente", respuesta.getMensaje());
    }

    @Test
    void realizarDepositoDevuelveElSobreDeExito() {
        String token = tokenServicio.generarToken("0001");

        RespuestaMovimiento respuesta =
                fachada.realizarDeposito("00200002", new BigDecimal("100.00"), token);

        assertEquals("OK", respuesta.getEstado());
        assertEquals("Depósito realizado correctamente", respuesta.getMensaje());
    }

    @Test
    void realizarRetiroDevuelveElSobreDeExito() {
        String token = tokenServicio.generarToken("0001");

        RespuestaMovimiento respuesta =
                fachada.realizarRetiro("00200002", new BigDecimal("100.00"), token);

        assertEquals("OK", respuesta.getEstado());
    }

    @Test
    void realizarTransferenciaDevuelveElSobreDeExito() {
        cuentaDAO.conCuenta(new CuentaDTO("00200001", "01", "Soles", new BigDecimal("7000.00"),
                "ACTIVO", "00008", "Rosa Lizet Flores Chafloque", "002",
                "2008-01-05", "123456", 20));
        String token = tokenServicio.generarToken("0001");

        RespuestaTransferencia respuesta =
                fachada.realizarTransferencia("00200002", "00200001", new BigDecimal("50.00"), token);

        assertEquals("OK", respuesta.getEstado());
        assertEquals("Transferencia realizada correctamente", respuesta.getMensaje());
    }

    @Test
    void consultarCostosMantenimientoDevuelveElSobreDeExito() {
        String token = tokenServicio.generarToken("0001");

        RespuestaCostos respuesta = fachada.consultarCostosMantenimiento("00200002", token);

        assertEquals("OK", respuesta.getEstado());
        assertEquals("Costos de mantenimiento consultados correctamente", respuesta.getMensaje());
    }

    @Test
    void unFalloInternoEnElDepositoDevuelveErr001() {
        WSEUREKABANKImpl conFallo = construir(new Dobles.UnidadTrabajoQueFalla());
        String token = tokenServicio.generarToken("0001");

        RespuestaMovimiento respuesta =
                conFallo.realizarDeposito("00200002", new BigDecimal("100.00"), token);

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("ERR-001", respuesta.getCodigo());
        assertEquals("Ocurrió un error interno, intente nuevamente", respuesta.getMensaje());
    }

    @Test
    void unFalloInternoEnElRetiroDevuelveErr001() {
        WSEUREKABANKImpl conFallo = construir(new Dobles.UnidadTrabajoQueFalla());
        String token = tokenServicio.generarToken("0001");

        RespuestaMovimiento respuesta =
                conFallo.realizarRetiro("00200002", new BigDecimal("100.00"), token);

        assertEquals("ERR-001", respuesta.getCodigo());
    }

    @Test
    void unFalloInternoEnLaTransferenciaDevuelveErr001() {
        WSEUREKABANKImpl conFallo = construir(new Dobles.UnidadTrabajoQueFalla());
        String token = tokenServicio.generarToken("0001");

        RespuestaTransferencia respuesta =
                conFallo.realizarTransferencia("00200002", "00200001", new BigDecimal("50.00"), token);

        assertEquals("ERR-001", respuesta.getCodigo());
    }

    @Test
    void elDepositoConFalloNoDejaMovimientos() {
        WSEUREKABANKImpl conFallo = construir(new Dobles.UnidadTrabajoQueFalla());
        String token = tokenServicio.generarToken("0001");

        conFallo.realizarDeposito("00200002", new BigDecimal("100.00"), token);

        assertTrue(movimientoDAO.getMovimientos().isEmpty());
    }

    @Test
    void laFachadaExponeElRegistroDeTokens() {
        assertNotNull(fachada.getTokenServicio());
    }

    @Test
    void todasLasOperacionesDevuelvenSiempreElSobre() {
        String token = tokenServicio.generarToken("0001");

        assertNotNull(fachada.autenticar("cromero", "Cromero2026").getEstado());
        assertNotNull(fachada.cerrarSesion(token).getEstado());
        assertNotNull(fachada.listarCuentasPorCliente("06914897", token).getEstado());
        assertNotNull(fachada.consultarCuenta("00200002", token).getEstado());
        assertNotNull(fachada.consultarMovimientos("00200002", token).getEstado());
        assertNotNull(fachada.realizarDeposito("00200002", new BigDecimal("1.00"), token).getEstado());
        assertNotNull(fachada.realizarRetiro("00200002", new BigDecimal("1.00"), token).getEstado());
        assertNotNull(fachada.realizarTransferencia("00200002", "00200002",
                new BigDecimal("1.00"), token).getEstado());
        assertNotNull(fachada.consultarCostosMantenimiento("00200002", token).getEstado());
    }

    private WSEUREKABANKImpl construir(ec.edu.monster.datos.UnidadTrabajo unidadTrabajo) {
        ServicioAutenticacion autenticacion =
                new ServicioAutenticacion(usuarioDAO, logSessionDAO, tokenServicio);
        ServicioCuentas cuentas = new ServicioCuentas(clienteDAO, cuentaDAO, tokenServicio);
        ServicioMovimientos movimientos = new ServicioMovimientos(cuentaDAO, movimientoDAO,
                new Dobles.TipoMovimientoDAOFalso(),
                new Dobles.ParametroDAOFalso()
                        .conValor("001", new BigDecimal("0.08"))
                        .conValor("002", new BigDecimal("15")),
                new Dobles.CostoDAOFalso()
                        .conMantenimiento("01", new BigDecimal("3500.00"), new BigDecimal("7.00"))
                        .conCostoMovimiento("01", new BigDecimal("2.00"))
                        .conInteres("01", new BigDecimal("0.70")),
                new Dobles.MonedaDAOFalso().conMoneda("01", "Soles", true),
                unidadTrabajo, tokenServicio);
        ServicioCostos costos = new ServicioCostos(cuentaDAO,
                new Dobles.CostoDAOFalso()
                        .conMantenimiento("01", new BigDecimal("3500.00"), new BigDecimal("7.00"))
                        .conCostoMovimiento("01", new BigDecimal("2.00"))
                        .conInteres("01", new BigDecimal("0.70")),
                new Dobles.MonedaDAOFalso().conMoneda("01", "Soles", true),
                new Dobles.ParametroDAOFalso().conValor("002", new BigDecimal("15")),
                tokenServicio);
        return new WSEUREKABANKImpl(tokenServicio, autenticacion, cuentas, movimientos, costos);
    }
}
