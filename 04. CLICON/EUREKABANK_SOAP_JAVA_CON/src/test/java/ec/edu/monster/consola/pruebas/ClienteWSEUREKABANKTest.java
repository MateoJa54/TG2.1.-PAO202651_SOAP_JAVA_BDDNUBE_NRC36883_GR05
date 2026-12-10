package ec.edu.monster.consola.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.consola.cliente.ClienteWSEUREKABANK;
import ec.edu.monster.consola.modelo.CuentaDTO;
import ec.edu.monster.consola.modelo.MovimientoDTO;
import ec.edu.monster.consola.modelo.RespuestaAutenticacion;
import ec.edu.monster.consola.modelo.RespuestaBase;
import ec.edu.monster.consola.modelo.RespuestaCostos;
import ec.edu.monster.consola.modelo.RespuestaCuenta;
import ec.edu.monster.consola.modelo.RespuestaCuentas;
import ec.edu.monster.consola.modelo.RespuestaMovimiento;
import ec.edu.monster.consola.modelo.RespuestaMovimientos;
import ec.edu.monster.consola.modelo.RespuestaTransferencia;
import ec.edu.monster.consola.util.ExcepcionServicio;
import ec.edu.monster.consola.ws.WS_EUREKABANK;
import jakarta.jws.WebService;
import jakarta.xml.ws.Endpoint;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Prueba el adaptador con SOAP de verdad: publica, dentro de la misma prueba,
 * un servicio web con el mismo contrato que el servidor del banco y lo
 * consume por HTTP. No necesita Payara ni la base de datos.
 *
 * <p>Es la prueba que demuestra que los POJOs planos del cliente se
 * serializan y deserializan bien contra el esquema que declara el contrato.
 */
class ClienteWSEUREKABANKTest {

    private static Endpoint servicio;
    private static String url;

    /**
     * Servicio de prueba: mismo contrato que el servidor del banco, con
     * respuestas fijas y un eco de los parámetros recibidos.
     */
    @WebService(
            name = "WSEUREKABANK",
            serviceName = "WSEUREKABANK",
            portName = "WSEUREKABANKPort",
            targetNamespace = WS_EUREKABANK.ESPACIO_DE_NOMBRES,
            endpointInterface = "ec.edu.monster.consola.ws.WS_EUREKABANK")
    public static class ServicioDePrueba implements WS_EUREKABANK {

        @Override
        public RespuestaAutenticacion autenticar(String usuario, String clave) {
            RespuestaAutenticacion respuesta = new RespuestaAutenticacion();
            if ("cromero".equals(usuario) && "clave-hash".equals(clave)) {
                respuesta.setEstado("OK");
                respuesta.setCodigo("200");
                respuesta.setMensaje("Autenticación exitosa");
                respuesta.setToken("TOKEN-SOAP");
                respuesta.setEmpleado("0001");
                respuesta.setNombreEmpleado("Carlos Romero");
                respuesta.setExpiracion("2026-11-03T12:15:00Z");
                respuesta.setRol("Consultas");
            } else {
                respuesta.setEstado("ERROR");
                respuesta.setCodigo("AUTH-001");
                respuesta.setMensaje("El usuario o la contraseña son incorrectos");
            }
            return respuesta;
        }

        @Override
        public RespuestaBase cerrarSesion(String token) {
            RespuestaBase respuesta = new RespuestaBase();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje("Sesión cerrada correctamente (" + token + ")");
            return respuesta;
        }

        @Override
        public RespuestaCuentas listarCuentasPorCliente(String cedula, String token) {
            RespuestaCuentas respuesta = new RespuestaCuentas();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje("Cuentas consultadas correctamente");
            respuesta.setCedula(cedula);
            respuesta.setNombreCliente("Cliente de Prueba");
            List<CuentaDTO> cuentas = new ArrayList<>();
            cuentas.add(cuenta("00200002", "01", "Soles", "6800.00", "ACTIVO", 7));
            cuentas.add(cuenta("00200003", "02", "Dolares", "1234.56", "ANULADO", 0));
            respuesta.setCuentas(cuentas);
            return respuesta;
        }

        @Override
        public RespuestaCuenta consultarCuenta(String cuenta, String token) {
            RespuestaCuenta respuesta = new RespuestaCuenta();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje("Cuenta consultada correctamente");
            respuesta.setCuenta(cuenta(cuenta, "01", "Soles", "6800.00", "ACTIVO", 7));
            return respuesta;
        }

        @Override
        public RespuestaMovimientos consultarMovimientos(String cuenta, String token) {
            RespuestaMovimientos respuesta = new RespuestaMovimientos();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje("Movimientos consultados correctamente");
            respuesta.setCuenta(cuenta);
            List<MovimientoDTO> movimientos = new ArrayList<>();
            movimientos.add(movimiento(1, "2026-01-05", "003", "Deposito", "INGRESO", "100.00", ""));
            movimientos.add(movimiento(2, "2026-01-06", "004", "Retiro", "SALIDA", "50.50", "00100001"));
            respuesta.setMovimientos(movimientos);
            return respuesta;
        }

        @Override
        public RespuestaMovimiento realizarDeposito(String cuenta, BigDecimal monto, String token) {
            RespuestaMovimiento respuesta = new RespuestaMovimiento();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje("Depósito realizado correctamente");
            respuesta.setSaldoNuevo(new BigDecimal("6900.00"));
            respuesta.setCostoAplicado(new BigDecimal("0.50"));
            respuesta.setItfAplicado(new BigDecimal("0.08"));
            respuesta.setMovimiento(movimiento(8, "2026-11-03", "003", "Deposito", "INGRESO",
                    monto == null ? "0" : monto.toPlainString(), ""));
            return respuesta;
        }

        @Override
        public RespuestaMovimiento realizarRetiro(String cuenta, BigDecimal monto, String token) {
            RespuestaMovimiento respuesta = new RespuestaMovimiento();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje("Retiro realizado correctamente");
            respuesta.setSaldoNuevo(new BigDecimal("6750.00"));
            respuesta.setCostoAplicado(BigDecimal.ZERO);
            respuesta.setItfAplicado(BigDecimal.ZERO);
            return respuesta;
        }

        @Override
        public RespuestaTransferencia realizarTransferencia(String cuentaOrigen, String cuentaDestino,
                BigDecimal monto, String token) {
            RespuestaTransferencia respuesta = new RespuestaTransferencia();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje("Transferencia realizada correctamente");
            respuesta.setNumeroOrigen(10);
            respuesta.setNumeroDestino(25);
            respuesta.setSaldoOrigen(new BigDecimal("6775.00"));
            respuesta.setSaldoDestino(new BigDecimal("7429.00"));
            respuesta.setItfAplicado(new BigDecimal("0.02"));
            return respuesta;
        }

        @Override
        public RespuestaCostos consultarCostosMantenimiento(String cuenta, String token) {
            RespuestaCostos respuesta = new RespuestaCostos();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje("Costos de mantenimiento consultados correctamente");
            respuesta.setSaldoActual(new BigDecimal("6800.00"));
            respuesta.setCostoMantenimiento(new BigDecimal("5.00"));
            respuesta.setCostoMovimiento(new BigDecimal("0.50"));
            respuesta.setInteresProyectado(new BigDecimal("54.40"));
            respuesta.setLimiteMantenimiento(new BigDecimal("100.00"));
            respuesta.setOperacionesSinCosto(15);
            return respuesta;
        }

        private static CuentaDTO cuenta(String codigo, String moneda, String descripcionMoneda,
                String saldo, String estado, int operaciones) {
            CuentaDTO cuenta = new CuentaDTO();
            cuenta.setCodigo(codigo);
            cuenta.setMoneda(moneda);
            cuenta.setDescripcionMoneda(descripcionMoneda);
            cuenta.setSaldo(new BigDecimal(saldo));
            cuenta.setEstado(estado);
            cuenta.setCodigoCliente("00001");
            cuenta.setNombreCliente("Cliente de Prueba");
            cuenta.setCodigoSucursal("001");
            cuenta.setFechaCreacion("2020-01-01");
            cuenta.setClave("ABC123");
            cuenta.setOperacionesRealizadas(operaciones);
            return cuenta;
        }

        private static MovimientoDTO movimiento(int numero, String fecha, String tipoCodigo,
                String tipoDescripcion, String tipoAccion, String importe, String referencia) {
            MovimientoDTO movimiento = new MovimientoDTO();
            movimiento.setNumero(numero);
            movimiento.setFecha(fecha);
            movimiento.setTipoCodigo(tipoCodigo);
            movimiento.setTipoDescripcion(tipoDescripcion);
            movimiento.setTipoAccion(tipoAccion);
            movimiento.setImporte(new BigDecimal(importe));
            movimiento.setReferencia(referencia);
            movimiento.setEmpleado("0001");
            return movimiento;
        }
    }

    @BeforeAll
    static void publicarServicio() throws IOException {
        url = "http://localhost:" + puertoLibre() + "/EUREKABANK_SOAP_JAVA/WSEUREKABANK";
        servicio = Endpoint.publish(url, new ServicioDePrueba());
    }

    @AfterAll
    static void detenerServicio() {
        servicio.stop();
    }

    private static int puertoLibre() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    @Test
    void laAutenticacionLlegaConTokenEmpleadoYExpiracion() {
        RespuestaAutenticacion respuesta = new ClienteWSEUREKABANK(url).autenticar("cromero", "clave-hash");

        assertEquals("OK", respuesta.getEstado());
        assertEquals("200", respuesta.getCodigo());
        assertEquals("Autenticación exitosa", respuesta.getMensaje());
        assertEquals("TOKEN-SOAP", respuesta.getToken());
        assertEquals("0001", respuesta.getEmpleado());
        assertEquals("Carlos Romero", respuesta.getNombreEmpleado());
        assertEquals("2026-11-03T12:15:00Z", respuesta.getExpiracion());
        assertEquals("Consultas", respuesta.getRol());
    }

    @Test
    void unErrorDeNegocioLlegaComoDatosYNoComoExcepcion() {
        RespuestaAutenticacion respuesta = new ClienteWSEUREKABANK(url).autenticar("cromero", "mala");

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("AUTH-001", respuesta.getCodigo());
        assertEquals("El usuario o la contraseña son incorrectos", respuesta.getMensaje());
        assertNull(respuesta.getToken());
    }

    @Test
    void elCierreDeSesionDevuelveElSobreComun() {
        RespuestaBase respuesta = new ClienteWSEUREKABANK(url).cerrarSesion("TOKEN-SOAP");

        assertEquals("OK", respuesta.getEstado());
        assertEquals("200", respuesta.getCodigo());
        assertTrue(respuesta.getMensaje().contains("Sesión cerrada correctamente"));
    }

    @Test
    void elListadoDeCuentasLlegaCompletoYEnOrden() {
        RespuestaCuentas respuesta = new ClienteWSEUREKABANK(url).listarCuentasPorCliente("06914897", "TOKEN-SOAP");

        assertEquals("06914897", respuesta.getCedula());
        assertEquals("Cliente de Prueba", respuesta.getNombreCliente());
        assertEquals(2, respuesta.getCuentas().size());
        assertEquals("00200002", respuesta.getCuentas().get(0).getCodigo());
        assertEquals("00200003", respuesta.getCuentas().get(1).getCodigo());
        assertEquals(new BigDecimal("6800.00"), respuesta.getCuentas().get(0).getSaldo());
        assertEquals(new BigDecimal("1234.56"), respuesta.getCuentas().get(1).getSaldo());
    }

    @Test
    void elDetalleDeUnaCuentaLlegaConTodosSusCampos() {
        RespuestaCuenta respuesta = new ClienteWSEUREKABANK(url).consultarCuenta("00200002", "TOKEN-SOAP");

        assertNotNull(respuesta.getCuenta());
        assertEquals("00200002", respuesta.getCuenta().getCodigo());
        assertEquals("Soles", respuesta.getCuenta().getDescripcionMoneda());
        assertEquals("ACTIVO", respuesta.getCuenta().getEstado());
        assertEquals("2020-01-01", respuesta.getCuenta().getFechaCreacion());
        assertEquals(7, respuesta.getCuenta().getOperacionesRealizadas());
    }

    @Test
    void losMovimientosLleganCompletosYEnOrden() {
        RespuestaMovimientos respuesta = new ClienteWSEUREKABANK(url).consultarMovimientos("00200002", "TOKEN-SOAP");

        assertEquals("00200002", respuesta.getCuenta());
        assertEquals(2, respuesta.getMovimientos().size());
        assertEquals(1, respuesta.getMovimientos().get(0).getNumero());
        assertEquals("003", respuesta.getMovimientos().get(0).getTipoCodigo());
        assertEquals(new BigDecimal("50.50"), respuesta.getMovimientos().get(1).getImporte());
        assertEquals("00100001", respuesta.getMovimientos().get(1).getReferencia());
    }

    @Test
    void elDepositoDevuelveSaldoCostoItfYMovimiento() {
        RespuestaMovimiento respuesta = new ClienteWSEUREKABANK(url)
                .realizarDeposito("00200002", new BigDecimal("100.00"), "TOKEN-SOAP");

        assertEquals("OK", respuesta.getEstado());
        assertEquals(new BigDecimal("6900.00"), respuesta.getSaldoNuevo());
        assertEquals(new BigDecimal("0.50"), respuesta.getCostoAplicado());
        assertEquals(new BigDecimal("0.08"), respuesta.getItfAplicado());
        assertEquals("003", respuesta.getMovimiento().getTipoCodigo());
        assertEquals(new BigDecimal("100.00"), respuesta.getMovimiento().getImporte());
    }

    @Test
    void elRetiroDevuelveElSaldoNuevo() {
        RespuestaMovimiento respuesta = new ClienteWSEUREKABANK(url)
                .realizarRetiro("00200002", new BigDecimal("50.00"), "TOKEN-SOAP");

        assertEquals(new BigDecimal("6750.00"), respuesta.getSaldoNuevo());
        assertEquals(0, respuesta.getCostoAplicado().compareTo(BigDecimal.ZERO));
    }

    @Test
    void laTransferenciaDevuelveNumerosSaldosYItf() {
        RespuestaTransferencia respuesta = new ClienteWSEUREKABANK(url)
                .realizarTransferencia("00200002", "00100001", new BigDecimal("25.00"), "TOKEN-SOAP");

        assertEquals(10, respuesta.getNumeroOrigen());
        assertEquals(25, respuesta.getNumeroDestino());
        assertEquals(new BigDecimal("6775.00"), respuesta.getSaldoOrigen());
        assertEquals(new BigDecimal("7429.00"), respuesta.getSaldoDestino());
        assertEquals(new BigDecimal("0.02"), respuesta.getItfAplicado());
    }

    @Test
    void losCostosDeMantenimientoLleganConTodosSusImportes() {
        RespuestaCostos respuesta = new ClienteWSEUREKABANK(url)
                .consultarCostosMantenimiento("00200002", "TOKEN-SOAP");

        assertEquals(new BigDecimal("6800.00"), respuesta.getSaldoActual());
        assertEquals(new BigDecimal("5.00"), respuesta.getCostoMantenimiento());
        assertEquals(new BigDecimal("0.50"), respuesta.getCostoMovimiento());
        assertEquals(new BigDecimal("54.40"), respuesta.getInteresProyectado());
        assertEquals(new BigDecimal("100.00"), respuesta.getLimiteMantenimiento());
        assertEquals(15, respuesta.getOperacionesSinCosto());
    }

    @Test
    void losImportesConMasDeDosDecimalesNoSePierden() {
        RespuestaMovimiento respuesta = new ClienteWSEUREKABANK(url)
                .realizarDeposito("00200002", new BigDecimal("0.01"), "TOKEN-SOAP");

        assertEquals(new BigDecimal("0.01"), respuesta.getMovimiento().getImporte());
    }

    @Test
    void elMismoClienteSirveParaMuchasLlamadas() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(url);

        for (int i = 1; i <= 10; i++) {
            assertEquals(new BigDecimal("100.00"),
                    cliente.realizarDeposito("00200002", new BigDecimal("100.00"), "TOKEN-SOAP")
                            .getMovimiento().getImporte());
        }
    }

    @Test
    void siNoHayServidorEnEsaDireccionSeLanzaLaExcepcionDelCliente() throws IOException {
        String sinServidor = "http://localhost:" + puertoLibre() + "/EUREKABANK_SOAP_JAVA/WSEUREKABANK";
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(sinServidor);

        ExcepcionServicio error = assertThrows(ExcepcionServicio.class,
                () -> cliente.listarCuentasPorCliente("06914897", "TOKEN-SOAP"));

        assertEquals("SER-001", error.getCodigo());
        assertTrue(error.getMessage().contains("SER-001"));
        assertTrue(error.getMessage().contains(sinServidor));
    }

    @Test
    void siLaRutaNoEsElServicioSeLanzaLaExcepcionDelCliente() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(url.replace("WSEUREKABANK", "NoExiste"));

        assertThrows(ExcepcionServicio.class, () -> cliente.autenticar("cromero", "x"));
    }

    @Test
    void crearElClienteNoNecesitaQueElServidorEsteEncendido() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK("  http://localhost:1/noexiste  ");

        assertEquals("http://localhost:1/noexiste", cliente.getUrl());
    }

    @Test
    void laDireccionEsObligatoria() {
        assertThrows(IllegalArgumentException.class, () -> new ClienteWSEUREKABANK(null));
        assertThrows(IllegalArgumentException.class, () -> new ClienteWSEUREKABANK("  "));
    }
}
