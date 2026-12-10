package ec.edu.monster.web.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.web.CuentasServlet;
import ec.edu.monster.web.CostosServlet;
import ec.edu.monster.web.FiltroSesion;
import ec.edu.monster.web.LoginServlet;
import ec.edu.monster.web.LogoutServlet;
import ec.edu.monster.web.MovimientosServlet;
import ec.edu.monster.web.OperacionesServlet;
import ec.edu.monster.web.modelo.RespuestaAutenticacion;
import ec.edu.monster.web.modelo.RespuestaCuentas;
import ec.edu.monster.web.util.ExcepcionServicio;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los servlets del cliente web, sin red y sin contenedor.
 */
class ServletsTest {

    private ClienteFalso cliente;

    @BeforeEach
    void preparar() {
        cliente = new ClienteFalso();
    }

    @Test
    @DisplayName("Una operación desconocida devuelve DAT-001 y no llama al servidor")
    void operacionDesconocidaDevuelveDat001() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conParametro("operacion", "xyz")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "10.00");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertFalse(cliente.recibioLlamadas());
        assertEquals("[DAT-001] Los datos de la petición están incompletos o son incorrectos",
                falso.atributoDePeticion("error"));
    }

    @Test
    @DisplayName("Una operación vacía devuelve DAT-001 y no llama al servidor")
    void operacionVaciaDevuelveDat001() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "10.00");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertFalse(cliente.recibioLlamadas());
        assertEquals("[DAT-001] Los datos de la petición están incompletos o son incorrectos",
                falso.atributoDePeticion("error"));
    }

    @Test
    @DisplayName("Un monto que no es número muestra MON-001 y no llama al servidor")
    void montoNoNumericoMuestraMon001() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conParametro("operacion", "deposito")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "abc");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertFalse(cliente.recibioLlamadas());
        assertEquals("[MON-001] El monto debe ser mayor que cero y con máximo dos decimales",
                falso.atributoDePeticion("error"));
    }

    @Test
    @DisplayName("Un monto vacío muestra MON-001 y no llama al servidor")
    void montoVacioMuestraMon001() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conParametro("operacion", "deposito")
                .conParametro("cuenta", ClienteFalso.CUENTA);
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertFalse(cliente.recibioLlamadas());
        assertEquals("[MON-001] El monto debe ser mayor que cero y con máximo dos decimales",
                falso.atributoDePeticion("error"));
    }

    @Test
    @DisplayName("Un monto de cero llega al servidor tal cual")
    void montoCeroLlegaAlServidor() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("operacion", "deposito")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "0");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertTrue(cliente.llamadas.get(0).contains("0"));
    }

    @Test
    @DisplayName("Un monto negativo llega al servidor tal cual")
    void montoNegativoLlegaAlServidor() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("operacion", "deposito")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "-5");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertTrue(cliente.llamadas.get(0).contains("-5"));
    }

    @Test
    @DisplayName("Un monto con tres decimales llega al servidor tal cual")
    void montoConTresDecimalesLlegaAlServidor() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("operacion", "deposito")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "10.555");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertTrue(cliente.llamadas.get(0).contains("10.555"));
    }

    @Test
    @DisplayName("El éxito muestra el mensaje literal del servidor")
    void exitoMuestraElMensajeDelServidor() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("operacion", "deposito")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "10.50");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals("Depósito realizado correctamente", falso.atributoDePeticion("resultado"));
        assertNotNull(falso.atributoDePeticion("saldo"));
    }

    @Test
    @DisplayName("Un error del servidor se muestra con su código y su mensaje")
    void errorDelServidorSeMuestraConSuCodigo() throws Exception {
        cliente.respuestaMovimiento = ClienteFalso.error(
                new ec.edu.monster.web.modelo.RespuestaMovimiento(), "SAL-001",
                "El saldo de la cuenta es insuficiente para la operación");
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("operacion", "deposito")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "10.50");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals("[SAL-001] El saldo de la cuenta es insuficiente para la operación",
                falso.atributoDePeticion("error"));
    }

    @Test
    @DisplayName("Credenciales correctas guardan el token y redirigen a cuentas")
    void loginCorrectoGuardaElTokenYRedirige() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conParametro("usuario", ClienteFalso.USUARIO)
                .conParametro("clave", ClienteFalso.CLAVE);
        LoginServlet servlet = servletConCliente(new LoginServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals(ClienteFalso.TOKEN, falso.atributoDeSesion("token"));
        assertEquals("/cuentas", falso.redireccion());
    }

    @Test
    @DisplayName("Credenciales incorrectas vuelven a login.jsp con el mensaje")
    void loginIncorrectoVuelveAlLogin() throws Exception {
        cliente.respuestaAutenticacion = ClienteFalso.error(new RespuestaAutenticacion(), "AUTH-001",
                "El usuario o la contraseña son incorrectos");
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conParametro("usuario", ClienteFalso.USUARIO)
                .conParametro("clave", "incorrecta");
        LoginServlet servlet = servletConCliente(new LoginServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals("/login.jsp", falso.reenvio());
        assertEquals("[AUTH-001] El usuario o la contraseña son incorrectos",
                falso.atributoDePeticion("error"));
        assertNull(falso.atributoDeSesion("token"));
    }

    @Test
    @DisplayName("Si el servidor responde bien pero sin token, no se entra")
    void sinTokenNoSeEntra() throws Exception {
        cliente.respuestaAutenticacion = ClienteFalso.exito(new RespuestaAutenticacion(), "200",
                "Autenticación exitosa");
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conParametro("usuario", ClienteFalso.USUARIO)
                .conParametro("clave", ClienteFalso.CLAVE);
        LoginServlet servlet = servletConCliente(new LoginServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertNull(falso.atributoDeSesion("token"));
        assertEquals("[AUTH-001] El usuario o la contraseña son incorrectos",
                falso.atributoDePeticion("error"));
    }

    @Test
    @DisplayName("El login invalida la sesión anterior antes de abrir la nueva")
    void loginInvalidaLaSesionAnterior() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conTokenEnLaSesion("TOKEN-VIEJO")
                .conParametro("usuario", ClienteFalso.USUARIO)
                .conParametro("clave", ClienteFalso.CLAVE);
        LoginServlet servlet = servletConCliente(new LoginServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertTrue(falso.sesionInvalidada());
        assertEquals(ClienteFalso.TOKEN, falso.atributoDeSesion("token"));
    }

    @Test
    @DisplayName("Un AUTH-003 en cuentas invalida la sesión y redirige al login")
    void auth003InvalidaLaSesion() throws Exception {
        cliente.respuestaCuentas = ClienteFalso.error(new RespuestaCuentas(), "AUTH-003",
                "El token de sesión no es válido");
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("GET")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("cedula", ClienteFalso.CEDULA);
        CuentasServlet servlet = servletConCliente(new CuentasServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertTrue(falso.sesionInvalidada());
        assertEquals("/login.jsp", falso.redireccion());
    }

    @Test
    @DisplayName("Un AUTH-004 en operaciones invalida la sesión y redirige al login")
    void auth004InvalidaLaSesion() throws Exception {
        cliente.respuestaMovimiento = ClienteFalso.error(
                new ec.edu.monster.web.modelo.RespuestaMovimiento(), "AUTH-004",
                "El token de sesión ha expirado, inicie sesión nuevamente");
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("POST")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("operacion", "deposito")
                .conParametro("cuenta", ClienteFalso.CUENTA)
                .conParametro("monto", "10.00");
        OperacionesServlet servlet = servletConCliente(new OperacionesServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertTrue(falso.sesionInvalidada());
        assertEquals("/login.jsp", falso.redireccion());
    }

    @Test
    @DisplayName("Sin token, el filtro redirige a login.jsp y no llama a la cadena")
    void filtroSinTokenRedirige() throws Exception {
        ServletFalso falso = ServletFalso.crear().conRuta("/cuentas");
        FiltroSesion filtro = new FiltroSesion();

        filtro.doFilter(falso.peticion(), falso.respuesta(), cadena(falso));

        assertEquals("/login.jsp", falso.redireccion());
        assertFalse(falso.cadenaEjecutada());
    }

    @Test
    @DisplayName("Con token, el filtro deja pasar la petición")
    void filtroConTokenDejaPasar() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conRuta("/cuentas")
                .conTokenEnLaSesion(ClienteFalso.TOKEN);
        FiltroSesion filtro = new FiltroSesion();

        filtro.doFilter(falso.peticion(), falso.respuesta(), cadena(falso));

        assertNull(falso.redireccion());
        assertTrue(falso.cadenaEjecutada());
    }

    @Test
    @DisplayName("El filtro deja pasar la hoja de estilos sin token")
    void filtroDejaPasarLosRecursos() throws Exception {
        ServletFalso falso = ServletFalso.crear().conRuta("/css/app.css");
        FiltroSesion filtro = new FiltroSesion();

        filtro.doFilter(falso.peticion(), falso.respuesta(), cadena(falso));

        assertNull(falso.redireccion());
        assertTrue(falso.cadenaEjecutada());
    }

    @Test
    @DisplayName("El filtro deja pasar las imágenes sin token")
    void filtroDejaPasarLasImagenes() throws Exception {
        ServletFalso falso = ServletFalso.crear().conRuta("/img/Monster.png");
        FiltroSesion filtro = new FiltroSesion();

        filtro.doFilter(falso.peticion(), falso.respuesta(), cadena(falso));

        assertNull(falso.redireccion());
        assertTrue(falso.cadenaEjecutada());
    }

    @Test
    @DisplayName("El logout invalida la sesión y vuelve al login")
    void logoutInvalidaLaSesion() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("GET")
                .conTokenEnLaSesion(ClienteFalso.TOKEN);
        LogoutServlet servlet = servletConCliente(new LogoutServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertTrue(falso.sesionInvalidada());
        assertEquals("/login.jsp", falso.redireccion());
        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("Costos con cuenta vacía muestra DAT-001 sin llamar al servidor")
    void costosConCuentaVacia() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("GET")
                .conTokenEnLaSesion(ClienteFalso.TOKEN);
        CostosServlet servlet = servletConCliente(new CostosServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertFalse(cliente.recibioLlamadas());
        assertEquals("[DAT-001] Los datos de la petición están incompletos o son incorrectos",
                falso.atributoDePeticion("error"));
    }

    @Test
    @DisplayName("Costos con una cuenta válida deja los importes en la petición")
    void costosConCuentaValida() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("GET")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("cuenta", ClienteFalso.CUENTA);
        CostosServlet servlet = servletConCliente(new CostosServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertEquals("6800.00", falso.atributoDePeticion("saldo"));
        assertEquals("5.00", falso.atributoDePeticion("costoMantenimiento"));
        assertEquals("0.50", falso.atributoDePeticion("costoMovimiento"));
        assertEquals("54.40", falso.atributoDePeticion("interesProyectado"));
        assertEquals("100.00", falso.atributoDePeticion("limiteMantenimiento"));
        assertEquals("15", falso.atributoDePeticion("operacionesSinCosto"));
    }

    @Test
    @DisplayName("Cédula vacía en cuentas muestra DAT-001 sin llamar al servidor")
    void cedulaVaciaEnCuentas() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("GET")
                .conTokenEnLaSesion(ClienteFalso.TOKEN);
        CuentasServlet servlet = servletConCliente(new CuentasServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertFalse(cliente.recibioLlamadas());
        assertEquals("[DAT-001] Los datos de la petición están incompletos o son incorrectos",
                falso.atributoDePeticion("error"));
    }

    @Test
    @DisplayName("Una cédula correcta deja las filas de las cuentas en la petición")
    void cedulaCorrectaDejaLasFilas() throws Exception {
        ServletFalso falso = ServletFalso.crear()
                .conMetodo("GET")
                .conTokenEnLaSesion(ClienteFalso.TOKEN)
                .conParametro("cedula", ClienteFalso.CEDULA);
        CuentasServlet servlet = servletConCliente(new CuentasServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        assertEquals(1, cliente.cantidadDeLlamadas());
        assertNotNull(falso.atributoDePeticion("filas"));
    }

    @Test
    @DisplayName("El fallo del servicio no enseña la dirección interna")
    void elFalloDelServicioNoEnseñaLaDireccion() {
        ExcepcionServicio excepcion = new ExcepcionServicio(
                "No se pudo comunicar con el servidor en http://localhost:8080", null);

        assertFalse(excepcion.getMessage().contains("http"));
        assertFalse(excepcion.getMessage().contains("localhost"));
        assertEquals("[SER-001] El servicio no está disponible en este momento",
                excepcion.getMessage());
        assertEquals("No se pudo comunicar con el servidor en http://localhost:8080",
                excepcion.getDetalle());
    }

    @Test
    @DisplayName("El monto que llega al servidor conserva su valor exacto")
    void elMontoLlegaSinCambiar() {
        assertEquals(new BigDecimal("10.555"), OperacionesServlet.interpretarMonto("10.555"));
        assertEquals(new BigDecimal("-5"), OperacionesServlet.interpretarMonto("-5"));
        assertEquals(new BigDecimal("0"), OperacionesServlet.interpretarMonto("0"));
        assertNull(OperacionesServlet.interpretarMonto("abc"));
        assertNull(OperacionesServlet.interpretarMonto(""));
    }

    /**
     * @param servlet servlet al que se le pone el cliente falso
     * @param cliente cliente falso
     * @return el mismo servlet, ya preparado
     *
     * @throws Exception si no se puede preparar el servlet
     */
    private static <T> T servletConCliente(T servlet, ClienteFalso cliente) throws Exception {
        Field campo = servlet.getClass().getDeclaredField("cliente");
        campo.setAccessible(true);
        campo.set(servlet, cliente);
        return servlet;
    }

    /**
     * @param falso pieza con la que se arma la cadena
     * @return una cadena de filtros que anota si se ejecutó
     */
    private static FilterChain cadena(ServletFalso falso) {
        return (FilterChain) Proxy.newProxyInstance(FilterChain.class.getClassLoader(),
                new Class<?>[] {FilterChain.class},
                (proxy, metodo, argumentos) -> {
                    falso.ejecutarCadena();
                    return null;
                });
    }

    @Test
    @DisplayName("Cada fila de movimientos tiene las cinco columnas de la tabla")
    void filasDeMovimientosTienenCincoColumnas() throws Exception {
        ServletFalso falso = ServletFalso.crear().conMetodo("GET")
                .conTokenEnLaSesion("TOKEN-PRUEBA").conParametro("cuenta", ClienteFalso.CUENTA);
        MovimientosServlet servlet = servletConCliente(new MovimientosServlet(), cliente);

        servlet.service(falso.peticion(), falso.respuesta());

        @SuppressWarnings("unchecked")
        List<String[]> filas = (List<String[]>) falso.atributoDePeticion("filas");
        assertFalse(filas.isEmpty());
        for (String[] fila : filas) {
            assertEquals(5, fila.length);
        }
    }
}
