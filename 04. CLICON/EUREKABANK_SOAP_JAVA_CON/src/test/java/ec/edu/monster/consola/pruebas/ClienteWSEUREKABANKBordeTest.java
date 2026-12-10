package ec.edu.monster.consola.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import ec.edu.monster.consola.cliente.ClienteWSEUREKABANK;
import ec.edu.monster.consola.modelo.RespuestaAutenticacion;
import ec.edu.monster.consola.modelo.RespuestaCuentas;
import ec.edu.monster.consola.util.ExcepcionServicio;
import ec.edu.monster.consola.ws.WS_EUREKABANK;
import jakarta.jws.WebService;
import jakarta.xml.ws.Endpoint;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Casos borde del adaptador SOAP: direcciones mal escritas, servidores que
 * contestan mal y respuestas que no son un sobre del banco.
 */
class ClienteWSEUREKABANKBordeTest {

    private static Endpoint servicio;
    private static HttpServer servidorHttp;
    private static String url;
    private static String urlHttp;

    /** Servicio de prueba que devuelve lo que recibe, o falla según el usuario. */
    @WebService(
            name = "WSEUREKABANK",
            serviceName = "WSEUREKABANK",
            portName = "WSEUREKABANKPort",
            targetNamespace = WS_EUREKABANK.ESPACIO_DE_NOMBRES,
            endpointInterface = "ec.edu.monster.consola.ws.WS_EUREKABANK")
    public static class ServicioEco implements WS_EUREKABANK {

        @Override
        public RespuestaAutenticacion autenticar(String usuario, String clave) {
            if ("excepcion".equals(usuario)) {
                throw new IllegalStateException("fallo no controlado en el servidor");
            }
            RespuestaAutenticacion respuesta = new RespuestaAutenticacion();
            if ("vacia".equals(usuario)) {
                return respuesta;
            }
            if ("nula".equals(usuario)) {
                return null;
            }
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(usuario == null ? "<nulo>" : usuario);
            respuesta.setToken(clave == null ? "<nulo>" : clave);
            return respuesta;
        }

        @Override
        public ec.edu.monster.consola.modelo.RespuestaBase cerrarSesion(String token) {
            ec.edu.monster.consola.modelo.RespuestaBase respuesta =
                    new ec.edu.monster.consola.modelo.RespuestaBase();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(token == null ? "<nulo>" : token);
            return respuesta;
        }

        @Override
        public RespuestaCuentas listarCuentasPorCliente(String cedula, String token) {
            RespuestaCuentas respuesta = new RespuestaCuentas();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(token == null ? "<nulo>" : token);
            List<ec.edu.monster.consola.modelo.CuentaDTO> cuentas = new ArrayList<>();
            for (int i = 0; i < 300; i++) {
                ec.edu.monster.consola.modelo.CuentaDTO cuenta =
                        new ec.edu.monster.consola.modelo.CuentaDTO();
                cuenta.setCodigo("CUENTA-" + i);
                cuenta.setMoneda("01");
                cuenta.setDescripcionMoneda("Soles");
                cuenta.setSaldo(new java.math.BigDecimal("10.00"));
                cuenta.setEstado("ACTIVO");
                cuenta.setCodigoCliente("00001");
                cuenta.setNombreCliente("Cliente de Prueba");
                cuenta.setCodigoSucursal("001");
                cuenta.setFechaCreacion("2020-01-01");
                cuenta.setClave("ABC123");
                cuenta.setOperacionesRealizadas(i);
                cuentas.add(cuenta);
            }
            respuesta.setCuentas(cuentas);
            return respuesta;
        }

        @Override
        public ec.edu.monster.consola.modelo.RespuestaCuenta consultarCuenta(String cuenta, String token) {
            ec.edu.monster.consola.modelo.RespuestaCuenta respuesta =
                    new ec.edu.monster.consola.modelo.RespuestaCuenta();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(cuenta);
            return respuesta;
        }

        @Override
        public ec.edu.monster.consola.modelo.RespuestaMovimientos consultarMovimientos(
                String cuenta, String token) {
            ec.edu.monster.consola.modelo.RespuestaMovimientos respuesta =
                    new ec.edu.monster.consola.modelo.RespuestaMovimientos();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(cuenta);
            return respuesta;
        }

        @Override
        public ec.edu.monster.consola.modelo.RespuestaMovimiento realizarDeposito(
                String cuenta, java.math.BigDecimal monto, String token) {
            ec.edu.monster.consola.modelo.RespuestaMovimiento respuesta =
                    new ec.edu.monster.consola.modelo.RespuestaMovimiento();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(cuenta);
            respuesta.setSaldoNuevo(monto);
            return respuesta;
        }

        @Override
        public ec.edu.monster.consola.modelo.RespuestaMovimiento realizarRetiro(
                String cuenta, java.math.BigDecimal monto, String token) {
            ec.edu.monster.consola.modelo.RespuestaMovimiento respuesta =
                    new ec.edu.monster.consola.modelo.RespuestaMovimiento();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(cuenta);
            respuesta.setSaldoNuevo(monto);
            return respuesta;
        }

        @Override
        public ec.edu.monster.consola.modelo.RespuestaTransferencia realizarTransferencia(
                String cuentaOrigen, String cuentaDestino, java.math.BigDecimal monto, String token) {
            ec.edu.monster.consola.modelo.RespuestaTransferencia respuesta =
                    new ec.edu.monster.consola.modelo.RespuestaTransferencia();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(cuentaOrigen + ">" + cuentaDestino);
            respuesta.setNumeroOrigen(1);
            respuesta.setNumeroDestino(2);
            respuesta.setSaldoOrigen(monto);
            respuesta.setSaldoDestino(monto);
            respuesta.setItfAplicado(new java.math.BigDecimal("0.02"));
            return respuesta;
        }

        @Override
        public ec.edu.monster.consola.modelo.RespuestaCostos consultarCostosMantenimiento(
                String cuenta, String token) {
            ec.edu.monster.consola.modelo.RespuestaCostos respuesta =
                    new ec.edu.monster.consola.modelo.RespuestaCostos();
            respuesta.setEstado("OK");
            respuesta.setCodigo("200");
            respuesta.setMensaje(cuenta);
            return respuesta;
        }
    }

    @BeforeAll
    static void publicar() throws IOException {
        url = "http://localhost:" + puertoLibre() + "/EUREKABANK_SOAP_JAVA/WSEUREKABANK";
        servicio = Endpoint.publish(url, new ServicioEco());

        // Un servidor web cualquiera, que NO es el banco.
        servidorHttp = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        responder("/html", 200, "text/html", "<html><body>Hola</body></html>");
        responder("/vacio", 200, "text/xml", "");
        responder("/error500", 500, "text/plain", "Internal Server Error");
        responder("/noexiste", 404, "text/html", "<h1>404</h1>");
        responder("/xmlroto", 200, "text/xml", "<soap:Envelope><sin-cerrar>");
        responder("/otroxml", 200, "text/xml", "<?xml version=\"1.0\"?><otra><cosa/></otra>");
        servidorHttp.createContext("/lento", intercambio -> {
            try {
                Thread.sleep(3_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            intercambio.sendResponseHeaders(200, -1);
            intercambio.close();
        });
        servidorHttp.setExecutor(Executors.newCachedThreadPool());
        servidorHttp.start();
        urlHttp = "http://localhost:" + servidorHttp.getAddress().getPort();
    }

    private static void responder(String ruta, int estado, String tipo, String cuerpo) {
        servidorHttp.createContext(ruta, intercambio -> {
            byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
            intercambio.getRequestBody().readAllBytes();
            intercambio.getResponseHeaders().set("Content-Type", tipo + "; charset=utf-8");
            intercambio.sendResponseHeaders(estado, bytes.length == 0 ? -1 : bytes.length);
            if (bytes.length > 0) {
                intercambio.getResponseBody().write(bytes);
            }
            intercambio.close();
        });
    }

    @AfterAll
    static void detener() {
        servicio.stop();
        servidorHttp.stop(0);
    }

    private static int puertoLibre() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    // ---------- respuestas que no son un sobre del banco ----------

    @Test
    void unaRespuestaSinEstadoNiCodigoNoSeAceptaComoValida() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(url);

        assertThrows(ExcepcionServicio.class, () -> cliente.autenticar("vacia", "p"));
    }

    @Test
    void unaRespuestaNulaNoSeAceptaComoValida() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(url);

        assertThrows(ExcepcionServicio.class, () -> cliente.autenticar("nula", "p"));
    }

    @Test
    void siElServidorLanzaUnaExcepcionElClienteRecibeLaSuya() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(url);

        ExcepcionServicio error = assertThrows(ExcepcionServicio.class,
                () -> cliente.autenticar("excepcion", "p"));

        assertNotNull(error.getCause());
        assertEquals("SER-001", error.getCodigo());
        assertTrue(error.getMessage().contains(url));
    }

    @Test
    void despuesDeUnFalloElMismoClienteSigueSirviendo() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(url);
        assertThrows(ExcepcionServicio.class, () -> cliente.autenticar("excepcion", "p"));

        assertEquals("monster", cliente.autenticar("monster", "p").getMensaje());
    }

    // ---------- direcciones mal escritas ----------

    @ParameterizedTest
    @ValueSource(strings = {
        "esto no es una url", "ftp://localhost/servicio", "http://", "localhost:8080/EUREKABANK_SOAP_JAVA",
        "//localhost:8080/ws", "http:///sin-equipo", "C:/carpeta/servicio", "http://local host/ws"})
    void unaDireccionMalEscritaSeRechazaAlCrearElCliente(String direccion) {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> new ClienteWSEUREKABANK(direccion));

        assertTrue(error.getMessage().contains(direccion));
    }

    @Test
    void seAceptanDireccionesHttpsYConDireccionIp() {
        assertEquals("https://banco.monster.edu.ec/ws",
                new ClienteWSEUREKABANK("https://banco.monster.edu.ec/ws").getUrl());
        assertEquals("http://192.168.1.50:8080/ws",
                new ClienteWSEUREKABANK("http://192.168.1.50:8080/ws").getUrl());
    }

    // ---------- servidores que contestan mal ----------

    @ParameterizedTest
    @ValueSource(strings = {"/html", "/vacio", "/error500", "/noexiste", "/xmlroto", "/otroxml", "/ruta-sin-registrar"})
    void siLaDireccionEsDeOtroServidorWebSeLanzaLaExcepcionDelCliente(String ruta) {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(urlHttp + ruta);

        assertThrows(ExcepcionServicio.class, () -> cliente.listarCuentasPorCliente("06914897", "t"));
    }

    @Test
    void siElServidorTardaDemasiadoElClienteNoSeQuedaColgado() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(urlHttp + "/lento", 1_000, 300);

        assertTimeout(Duration.ofSeconds(5),
                () -> assertThrows(ExcepcionServicio.class,
                        () -> cliente.listarCuentasPorCliente("06914897", "t")));
    }

    @Test
    void unEquipoQueNoExisteFallaConLaExcepcionDelClienteAlLlamar() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(
                "http://equipo-que-no-existe.invalid:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK",
                1_000, 1_000);

        assertThrows(ExcepcionServicio.class, () -> cliente.listarCuentasPorCliente("06914897", "t"));
    }

    // ---------- textos y listas difíciles ----------

    @ParameterizedTest
    @ValueSource(strings = {
        "a & b", "<script>alert(1)</script>", "]]>", "comilla\"doble", "comilla'simple", "50% + 1",
        "ñandú áéíóú ÑÁÉÍÓÚ ü", "°C → °F", "日本語", "emoji 😀", "linea1\nlinea2", "tab\tulado",
        "<![CDATA[x]]>", "&amp;", "' OR '1'='1", "a\\b/c", "{json: true}"})
    void losCaracteresEspecialesLleganIntactosEnLosDosSentidos(String texto) {
        RespuestaAutenticacion respuesta = new ClienteWSEUREKABANK(url).autenticar(texto, texto);

        assertEquals(texto, respuesta.getMensaje());
        assertEquals(texto, respuesta.getToken());
    }

    @Test
    void unParametroNuloLlegaNuloAlServidor() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(url);

        assertEquals("<nulo>", cliente.autenticar(null, null).getMensaje());
        assertEquals("<nulo>", cliente.cerrarSesion(null).getMensaje());
    }

    @Test
    void unaListaGrandeLlegaCompletaYEnOrden() {
        List<ec.edu.monster.consola.modelo.CuentaDTO> cuentas = new ClienteWSEUREKABANK(url)
                .listarCuentasPorCliente("06914897", "t").getCuentas();

        assertEquals(300, cuentas.size());
        assertEquals("CUENTA-0", cuentas.get(0).getCodigo());
        assertEquals("CUENTA-299", cuentas.get(299).getCodigo());
    }

    @Test
    void unTextoMuyLargoViajaCompleto() {
        String largo = "x".repeat(50_000);

        assertEquals(largo, new ClienteWSEUREKABANK(url).autenticar(largo, "p").getMensaje());
    }

    @Test
    void variosClientesALaVezRecibenCadaUnoSuRespuesta() throws Exception {
        int hilos = 4;
        ExecutorService ejecutor = Executors.newFixedThreadPool(hilos);
        try {
            List<Future<Boolean>> tareas = new ArrayList<>();
            for (int h = 0; h < hilos; h++) {
                int numero = h;
                Future<Boolean> tarea = ejecutor.submit(() -> {
                    ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(url);
                    boolean correcto = true;
                    for (int i = 0; i < 5; i++) {
                        RespuestaCuentas respuesta =
                                cliente.listarCuentasPorCliente("06914897", "t");
                        correcto &= respuesta.getCuentas().size() == 300;
                        correcto &= "t".equals(respuesta.getMensaje());
                    }
                    return correcto;
                });
                tareas.add(tarea);
            }
            for (Future<Boolean> tarea : tareas) {
                assertTrue(tarea.get(60, TimeUnit.SECONDS));
            }
        } finally {
            ejecutor.shutdownNow();
        }
    }
}
