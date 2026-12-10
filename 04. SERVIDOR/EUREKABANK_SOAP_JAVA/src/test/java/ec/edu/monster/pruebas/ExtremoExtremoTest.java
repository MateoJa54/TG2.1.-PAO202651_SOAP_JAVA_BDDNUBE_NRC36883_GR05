package ec.edu.monster.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.controladores.ws.WSEUREKABANKImpl;
import jakarta.xml.ws.Endpoint;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de extremo a extremo del servicio SOAP publicado con Metro, sin
 * depender de Payara.
 *
 * <p>El servicio se publica con {@code Endpoint.publish} (el equivalente
 * estandar del {@code JAXWSServerFactory} del enunciado: el artefacto
 * {@code com.sun.xml.ws:rt}, que si contiene esa clase, no esta disponible en
 * el repositorio Maven local) y se llama por HTTP y SOAP de verdad.
 *
 * <p>Si no esta definida la variable de entorno {@code EUREKABANK_DB_URL} las
 * pruebas se saltan con {@code Assumptions.assumeTrue}.
 */
class ExtremoExtremoTest {

    private static final String HASH_CROMERO =
            "891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4";
    private static final String ORIGEN = "00200002";
    private static final String DESTINO = "00200001";

    private static Endpoint punto;
    private static String url;
    private static SoapCliente cliente;
    private String token;

    @BeforeAll
    static void publicarElServicio() throws IOException, SQLException {
        Assumptions.assumeTrue(Integracion.hayBaseDeDatos(),
                "Se necesita la variable de entorno EUREKABANK_DB_URL para las pruebas de extremo a extremo");
        Integracion.recargarDatosDePrueba();
        int puerto;
        try (ServerSocket hueco = new ServerSocket(0)) {
            puerto = hueco.getLocalPort();
        }
        url = "http://localhost:" + puerto + "/EUREKABANK_SOAP_JAVA/WSEUREKABANK";
        punto = Endpoint.create(new WSEUREKABANKImpl());
        punto.publish(url);
        cliente = new SoapCliente(url);
        esperarAlServidor();
    }

    @AfterAll
    static void apagarElServicio() {
        if (punto != null) {
            punto.stop();
            punto = null;
        }
    }

    @AfterEach
    void restaurarLaBaseDeDatos() throws SQLException {
        if (Integracion.hayBaseDeDatos()) {
            Integracion.recargarDatosDePrueba();
        }
    }

    @BeforeEach
    void autenticar() throws IOException {
        String respuesta = cliente.enviar("autenticar",
                "<usuario>cromero</usuario><clave>" + HASH_CROMERO + "</clave>");
        token = SoapCliente.valor(respuesta, "token");
    }

    // ------------------------------------------------------------------
    // 1) El WSDL se publica
    // ------------------------------------------------------------------

    @Test
    void elWsdlSePublicaConLasNueveOperaciones() throws IOException {
        String wsdl = cliente.descargarWsdl();

        assertNotNull(wsdl);
        assertTrue(wsdl.contains("WSEUREKABANK"));
        for (String operacion : List.of("autenticar", "cerrarSesion", "listarCuentasPorCliente",
                "consultarCuenta", "consultarMovimientos", "realizarDeposito", "realizarRetiro",
                "realizarTransferencia", "consultarCostosMantenimiento")) {
            assertTrue(wsdl.contains("name=\"" + operacion + "\""),
                    "El WSDL no declara la operacion " + operacion);
        }
    }

    @Test
    void elEsquemaXmlSePublicaConLosTiposDelContrato() throws IOException {
        String xsd = cliente.descargarEsquema();

        assertNotNull(xsd);
        for (String tipo : List.of("respuestaBase", "respuestaAutenticacion", "respuestaCuentas",
                "respuestaCuenta", "respuestaMovimientos", "respuestaMovimiento",
                "respuestaTransferencia", "respuestaCostos", "cuentaDTO", "movimientoDTO")) {
            assertTrue(xsd.contains("name=\"" + tipo + "\""),
                    "El esquema no declara el tipo " + tipo);
        }
    }

    // ------------------------------------------------------------------
    // 2) Autenticar
    // ------------------------------------------------------------------

    @Test
    void autenticarConElHashDevuelveElToken() throws IOException {
        String respuesta = cliente.enviar("autenticar",
                "<usuario>cromero</usuario><clave>" + HASH_CROMERO + "</clave>");

        assertEquals("OK", SoapCliente.valor(respuesta, "estado"));
        assertEquals("200", SoapCliente.valor(respuesta, "codigo"));
        assertEquals("Autenticación exitosa", SoapCliente.valor(respuesta, "mensaje"));
        assertNotNull(token);
        assertFalse(token.isBlank(), "El token vino vacio");
    }

    @Test
    void autenticarConClaveIncorrectaDevuelveAuth001() throws IOException {
        String respuesta = cliente.enviar("autenticar",
                "<usuario>cromero</usuario><clave>clave-equivocada</clave>");

        assertEquals("ERROR", SoapCliente.valor(respuesta, "estado"));
        assertEquals("AUTH-001", SoapCliente.valor(respuesta, "codigo"));
        assertEquals("El usuario o la contraseña son incorrectos",
                SoapCliente.valor(respuesta, "mensaje"));
    }

    @Test
    void autenticarDevuelveLosDatosDeLaSesion() throws IOException {
        String respuesta = cliente.enviar("autenticar",
                "<usuario>cromero</usuario><clave>" + HASH_CROMERO + "</clave>");

        assertEquals("0001", SoapCliente.valor(respuesta, "empleado"));
        assertEquals("Carlos Alberto Romero Castillo", SoapCliente.valor(respuesta, "nombreEmpleado"));
        assertTrue(SoapCliente.valor(respuesta, "expiracion")
                .matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}"));
    }

    // ------------------------------------------------------------------
    // 3) Listar cuentas
    // ------------------------------------------------------------------

    @Test
    void listarCuentasPorClienteConUnDniInexistenteDevuelveCli001() throws IOException {
        String respuesta = cliente.enviar("listarCuentasPorCliente",
                "<cedula>99999999</cedula><token>" + token + "</token>");

        assertEquals("ERROR", SoapCliente.valor(respuesta, "estado"));
        assertEquals("CLI-001", SoapCliente.valor(respuesta, "codigo"));
        assertEquals("El cliente solicitado no existe", SoapCliente.valor(respuesta, "mensaje"));
    }

    @Test
    void listarCuentasPorClienteConUnTokenValidoDevuelveLasCuentas() throws IOException {
        String respuesta = cliente.enviar("listarCuentasPorCliente",
                "<cedula>06914897</cedula><token>" + token + "</token>");

        assertEquals("OK", SoapCliente.valor(respuesta, "estado"));
        assertEquals("Cuentas consultadas correctamente", SoapCliente.valor(respuesta, "mensaje"));
        assertEquals("06914897", SoapCliente.valor(respuesta, "cedula"));
        assertTrue(SoapCliente.contiene(respuesta, "cuentas"));
    }

    @Test
    void listarCuentasPorClienteSinTokenDevuelveDat001() throws IOException {
        String respuesta = cliente.enviar("listarCuentasPorCliente",
                "<cedula>06914897</cedula><token></token>");

        assertEquals("ERROR", SoapCliente.valor(respuesta, "estado"));
        assertEquals("DAT-001", SoapCliente.valor(respuesta, "codigo"));
        assertEquals("Los datos de la petición están incompletos o son incorrectos",
                SoapCliente.valor(respuesta, "mensaje"));
    }

    @Test
    void listarCuentasPorClienteConUnTokenInexistenteDevuelveAuth003() throws IOException {
        String respuesta = cliente.enviar("listarCuentasPorCliente",
                "<cedula>06914897</cedula><token>token-que-no-existe</token>");

        assertEquals("AUTH-003", SoapCliente.valor(respuesta, "codigo"));
        assertEquals("El token de sesión no es válido", SoapCliente.valor(respuesta, "mensaje"));
    }

    // ------------------------------------------------------------------
    // 4) Deposito, retiro y transferencia
    // ------------------------------------------------------------------

    @Test
    void realizarDepositoDeCienSubeElSaldo() throws IOException, SQLException {
        BigDecimal saldoInicial = Integracion.saldoDe(ORIGEN);

        String respuesta = cliente.enviar("realizarDeposito",
                "<cuenta>" + ORIGEN + "</cuenta><monto>100.00</monto><token>" + token + "</token>");

        assertEquals("OK", SoapCliente.valor(respuesta, "estado"));
        assertEquals("200", SoapCliente.valor(respuesta, "codigo"));
        assertEquals("Depósito realizado correctamente", SoapCliente.valor(respuesta, "mensaje"));
        assertEquals(saldoInicial.add(new BigDecimal("100.00")).toPlainString(),
                SoapCliente.valor(respuesta, "saldoNuevo"));
        assertEquals(saldoInicial.add(new BigDecimal("100.00")),
                Integracion.saldoDe(ORIGEN));
    }

    @Test
    void realizarRetiroImposibleDevuelveSal001YCambiaNada() throws IOException, SQLException {
        BigDecimal saldoInicial = Integracion.saldoDe(ORIGEN);

        String respuesta = cliente.enviar("realizarRetiro",
                "<cuenta>" + ORIGEN + "</cuenta><monto>999999.00</monto><token>" + token + "</token>");

        assertEquals("ERROR", SoapCliente.valor(respuesta, "estado"));
        assertEquals("SAL-001", SoapCliente.valor(respuesta, "codigo"));
        assertEquals("El saldo de la cuenta es insuficiente para la operación",
                SoapCliente.valor(respuesta, "mensaje"));
        assertEquals(saldoInicial, Integracion.saldoDe(ORIGEN), "El saldo cambio");
    }

    @Test
    void realizarTransferenciaRegistraLosDosMovimientosConReferenciaCruzada()
            throws IOException, SQLException {
        String respuesta = cliente.enviar("realizarTransferencia",
                "<cuentaOrigen>" + ORIGEN + "</cuentaOrigen>"
                + "<cuentaDestino>" + DESTINO + "</cuentaDestino>"
                + "<monto>50.00</monto><token>" + token + "</token>");

        assertEquals("OK", SoapCliente.valor(respuesta, "estado"));
        assertEquals("Transferencia realizada correctamente", SoapCliente.valor(respuesta, "mensaje"));
        assertFalse(SoapCliente.valor(respuesta, "numeroOrigen").isBlank());
        assertFalse(SoapCliente.valor(respuesta, "numeroDestino").isBlank());

        Number salidas = (Number) Integracion.valorUnico(
                "SELECT COUNT(*) FROM movimiento WHERE chr_cuencodigo = ? AND chr_tipocodigo = '009' "
                + "AND chr_cuenreferencia = ?", ORIGEN, DESTINO);
        Number entradas = (Number) Integracion.valorUnico(
                "SELECT COUNT(*) FROM movimiento WHERE chr_cuencodigo = ? AND chr_tipocodigo = '008' "
                + "AND chr_cuenreferencia = ?", DESTINO, ORIGEN);
        assertNotNull(salidas);
        assertNotNull(entradas);
        assertTrue(salidas.intValue() >= 1, "No se creo el movimiento 009 de salida");
        assertTrue(entradas.intValue() >= 1, "No se creo el movimiento 008 de entrada");
    }

    @Test
    void unaTransferenciaEntreMonedasDistintasDevuelveCta004() throws IOException {
        String respuesta = cliente.enviar("realizarTransferencia",
                "<cuentaOrigen>" + ORIGEN + "</cuentaOrigen>"
                + "<cuentaDestino>00200003</cuentaDestino>"
                + "<monto>50.00</monto><token>" + token + "</token>");

        assertEquals("CTA-004", SoapCliente.valor(respuesta, "codigo"));
        assertEquals("La cuenta de destino pertenece a una moneda distinta",
                SoapCliente.valor(respuesta, "mensaje"));
    }

    // ------------------------------------------------------------------
    // 5) Costos de mantenimiento
    // ------------------------------------------------------------------

    @Test
    void consultarCostosMantenimientoDevuelveLosSeisValores() throws IOException {
        String respuesta = cliente.enviar("consultarCostosMantenimiento",
                "<cuenta>" + ORIGEN + "</cuenta><token>" + token + "</token>");

        assertEquals("OK", SoapCliente.valor(respuesta, "estado"));
        assertEquals("Costos de mantenimiento consultados correctamente",
                SoapCliente.valor(respuesta, "mensaje"));
        assertFalse(SoapCliente.valor(respuesta, "saldoActual").isBlank());
        assertFalse(SoapCliente.valor(respuesta, "costoMantenimiento").isBlank());
        assertFalse(SoapCliente.valor(respuesta, "costoMovimiento").isBlank());
        assertFalse(SoapCliente.valor(respuesta, "interesProyectado").isBlank());
        assertFalse(SoapCliente.valor(respuesta, "limiteMantenimiento").isBlank());
        assertFalse(SoapCliente.valor(respuesta, "operacionesSinCosto").isBlank());
    }

    @Test
    void elSaldoYElInteresDeLaProyeccionCoincidenConLaBaseDeDatos() throws IOException,
            SQLException {
        String respuesta = cliente.enviar("consultarCostosMantenimiento",
                "<cuenta>" + ORIGEN + "</cuenta><token>" + token + "</token>");

        BigDecimal saldo = Integracion.saldoDe(ORIGEN);
        assertEquals(saldo.toPlainString(), SoapCliente.valor(respuesta, "saldoActual"));
        assertEquals(saldo.multiply(new BigDecimal("0.70"))
                .divide(new BigDecimal("100"))
                .setScale(2, java.math.RoundingMode.HALF_UP).toPlainString(),
                SoapCliente.valor(respuesta, "interesProyectado"));
        assertEquals("15", SoapCliente.valor(respuesta, "operacionesSinCosto"));
    }

    // ------------------------------------------------------------------
    // 6) Consultas y cierre de sesion
    // ------------------------------------------------------------------

    @Test
    void consultarCuentaDevuelveLosDatosDeLaCuenta() throws IOException {
        String respuesta = cliente.enviar("consultarCuenta",
                "<cuenta>" + ORIGEN + "</cuenta><token>" + token + "</token>");

        assertEquals("OK", SoapCliente.valor(respuesta, "estado"));
        assertEquals("200", SoapCliente.valor(respuesta, "codigo"));
        assertTrue(SoapCliente.valores(respuesta, "codigo").contains(ORIGEN),
                "La respuesta no trae el codigo de la cuenta");
        assertEquals("Soles", SoapCliente.valor(respuesta, "descripcionMoneda"));
        assertTrue(SoapCliente.valores(respuesta, "estado").contains("ACTIVO"),
                "La respuesta no trae el estado de la cuenta");
    }

    @Test
    void consultarMovimientosDevuelveElLibroDeLaCuenta() throws IOException {
        String respuesta = cliente.enviar("consultarMovimientos",
                "<cuenta>" + ORIGEN + "</cuenta><token>" + token + "</token>");

        assertEquals("OK", SoapCliente.valor(respuesta, "estado"));
        assertEquals(ORIGEN, SoapCliente.valor(respuesta, "cuenta"));
        assertTrue(SoapCliente.contiene(respuesta, "movimientos"));
    }

    @Test
    void cerrarSesionInvalidaElToken() throws IOException {
        String respuesta = cliente.enviar("cerrarSesion", "<token>" + token + "</token>");

        assertEquals("OK", SoapCliente.valor(respuesta, "estado"));
        assertEquals("Sesión cerrada correctamente", SoapCliente.valor(respuesta, "mensaje"));

        String despues = cliente.enviar("consultarCuenta",
                "<cuenta>" + ORIGEN + "</cuenta><token>" + token + "</token>");
        assertNotEquals("OK", SoapCliente.valor(despues, "estado"));
        assertEquals("AUTH-003", SoapCliente.valor(despues, "codigo"));
    }

    private static void esperarAlServidor() {
        for (int intento = 0; intento < 40; intento++) {
            try {
                cliente.descargarWsdl();
                return;
            } catch (IOException e) {
                try {
                    Thread.sleep(250);
                } catch (InterruptedException interrumpido) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        throw new IllegalStateException("El servicio no respondio a tiempo");
    }
}
