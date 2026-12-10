package ec.edu.monster.web.pruebas;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.modelo.AgenciaDTO;
import ec.edu.monster.web.modelo.ComercioQrDTO;
import ec.edu.monster.web.modelo.CuentaDTO;
import ec.edu.monster.web.modelo.MovimientoDTO;
import ec.edu.monster.web.modelo.PagoQrDTO;
import ec.edu.monster.web.modelo.RespuestaAgencias;
import ec.edu.monster.web.modelo.RespuestaAutenticacion;
import ec.edu.monster.web.modelo.RespuestaBase;
import ec.edu.monster.web.modelo.RespuestaComercioQr;
import ec.edu.monster.web.modelo.RespuestaCostos;
import ec.edu.monster.web.modelo.RespuestaPagoQr;
import ec.edu.monster.web.modelo.RespuestaCuenta;
import ec.edu.monster.web.modelo.RespuestaCuentas;
import ec.edu.monster.web.modelo.RespuestaMovimiento;
import ec.edu.monster.web.modelo.RespuestaMovimientos;
import ec.edu.monster.web.modelo.RespuestaTransferencia;
import ec.edu.monster.web.util.ExcepcionServicio;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Servidor simulado para probar los controladores sin red.
 *
 * <p>Cada operación devuelve la respuesta que se le haya configurado, así que
 * la prueba decide qué contesta el servidor. También puede apagarse: en ese
 * caso toda llamada falla como si el servidor no existiera.
 *
 * <p>Además guarda las llamadas que llegan, para comprobar que una
 * validación del cliente no llegó a preguntarle nada al servidor.
 */
class ClienteFalso implements IClienteEUREKABANK {

    /** Usuario válido de la semilla del contrato. */
    static final String USUARIO = "cromero";

    /** Contraseña en claro del usuario de la semilla del contrato. */
    static final String CLAVE = "Cromero2026";

    /** Hash SHA-256 de la contraseña, que es lo que recibe el servidor. */
    static final String HASH_CLAVE =
            "891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4";

    /** Token que entrega el servidor cuando la autenticación es correcta. */
    static final String TOKEN = "TOKEN-1";

    /** Expiración futura que devuelve el servidor al autenticar. */
    static final String EXPIRACION_FUTURA = "2099-12-31T23:59:59";

    /** Expiración pasada que devuelve el servidor al autenticar. */
    static final String EXPIRACION_PASADA = "2001-01-01T00:00:00";

    /** Cédula de un cliente que sí existe en la base de datos. */
    static final String CEDULA = "06914897";

    /** Código de la cuenta del cliente anterior. */
    static final String CUENTA = "00200002";

    /** Código de otra cuenta, para las transferencias. */
    static final String CUENTA_DESTINO = "00200003";

    /** Llamadas que llegaron al cliente, en orden. */
    final List<String> llamadas = new ArrayList<>();

    /** Monto de la última operación de dinero que llegó al cliente. */
    BigDecimal ultimoMonto;

    /** Token de la última operación de dinero que llegó al cliente. */
    String ultimoToken;

    /** Respuesta de {@code autenticar}. */
    RespuestaAutenticacion respuestaAutenticacion = autenticacionExitosa();

    /** Respuesta de {@code cerrarSesion}. */
    RespuestaBase respuestaCerrarSesion = exito(new RespuestaBase(), "200", "Sesión cerrada correctamente");

    /** Respuesta de {@code listarCuentasPorCliente}. */
    RespuestaCuentas respuestaCuentas = exitoCuentas();

    /** Respuesta de {@code consultarCuenta}. */
    RespuestaCuenta respuestaCuenta = exitoCuenta();

    /** Respuesta de {@code consultarMovimientos}. */
    RespuestaMovimientos respuestaMovimientos = exitoMovimientos();

    /** Respuesta de {@code realizarDeposito} y de {@code realizarRetiro}. */
    RespuestaMovimiento respuestaMovimiento = exitoMovimiento();

    /** Respuesta de {@code realizarTransferencia}. */
    RespuestaTransferencia respuestaTransferencia = exitoTransferencia();

    /** Respuesta de {@code consultarCostosMantenimiento}. */
    RespuestaCostos respuestaCostos = exitoCostos();

    /** Cuando está apagado, toda llamada falla como si el servidor no existiera. */
    boolean servidorApagado;

    @Override
    public RespuestaAutenticacion autenticar(String usuario, String clave) {
        registrar("autenticar(" + usuario + "," + clave + ")");
        return respuestaAutenticacion;
    }

    @Override
    public RespuestaBase cerrarSesion(String token) {
        registrar("cerrarSesion(" + token + ")");
        return respuestaCerrarSesion;
    }

    @Override
    public RespuestaCuentas listarCuentasPorCliente(String cedula, String token) {
        registrar("listarCuentasPorCliente(" + cedula + "," + token + ")");
        return respuestaCuentas;
    }

    @Override
    public RespuestaCuenta consultarCuenta(String cuenta, String token) {
        registrar("consultarCuenta(" + cuenta + "," + token + ")");
        return respuestaCuenta;
    }

    @Override
    public RespuestaMovimientos consultarMovimientos(String cuenta, String token) {
        registrar("consultarMovimientos(" + cuenta + "," + token + ")");
        return respuestaMovimientos;
    }

    @Override
    public RespuestaMovimiento realizarDeposito(String cuenta, BigDecimal monto, String token) {
        registrar("realizarDeposito(" + cuenta + "," + monto + "," + token + ")");
        ultimoMonto = monto;
        ultimoToken = token;
        return respuestaMovimiento;
    }

    @Override
    public RespuestaMovimiento realizarRetiro(String cuenta, BigDecimal monto, String token) {
        registrar("realizarRetiro(" + cuenta + "," + monto + "," + token + ")");
        ultimoMonto = monto;
        ultimoToken = token;
        return respuestaMovimiento;
    }

    @Override
    public RespuestaTransferencia realizarTransferencia(String cuentaOrigen, String cuentaDestino,
            BigDecimal monto, String token) {
        registrar("realizarTransferencia(" + cuentaOrigen + "," + cuentaDestino + "," + monto + ","
                + token + ")");
        ultimoMonto = monto;
        ultimoToken = token;
        return respuestaTransferencia;
    }

    @Override
    public RespuestaCostos consultarCostosMantenimiento(String cuenta, String token) {
        registrar("consultarCostosMantenimiento(" + cuenta + "," + token + ")");
        return respuestaCostos;
    }

    /** Respuesta de {@code listarAgencias}. */
    RespuestaAgencias respuestaAgencias = exitoAgencias();

    /** Respuesta de {@code consultarComercioQr}. */
    RespuestaComercioQr respuestaComercioQr = exitoComercioQr();

    /** Respuesta de {@code pagarConQr}. */
    RespuestaPagoQr respuestaPagoQr = exitoPagoQr();

    /** Monto de la última llamada a {@code pagarConQr}. */
    BigDecimal ultimoMontoQr;

    /** Clave de idempotencia de la última llamada a {@code pagarConQr}. */
    String ultimaClaveQr;

    @Override
    public RespuestaCuentas listarCuentas(String token) {
        registrar("listarCuentas(" + token + ")");
        return new RespuestaCuentas();
    }

    @Override
    public RespuestaAgencias listarAgencias(String token) {
        registrar("listarAgencias(" + token + ")");
        return respuestaAgencias;
    }

    @Override
    public RespuestaComercioQr consultarComercioQr(String contenidoQr, String token) {
        registrar("consultarComercioQr(" + contenidoQr + "," + token + ")");
        return respuestaComercioQr;
    }

    @Override
    public RespuestaPagoQr pagarConQr(String contenidoQr, String cuentaOrigen, BigDecimal monto,
            String claveIdempotencia, String token) {
        registrar("pagarConQr(" + contenidoQr + "," + cuentaOrigen + "," + monto + ","
                + claveIdempotencia + "," + token + ")");
        ultimoMontoQr = monto;
        ultimaClaveQr = claveIdempotencia;
        ultimoToken = token;
        return respuestaPagoQr;
    }

    private static RespuestaAgencias exitoAgencias() {
        RespuestaAgencias respuesta = new RespuestaAgencias();
        exito(respuesta, "200", "Agencias consultadas correctamente");
        AgenciaDTO agencia = new AgenciaDTO();
        agencia.setCodigo("001");
        agencia.setNombre("Sucursal Centro");
        agencia.setCiudad("Quito");
        agencia.setDireccion("Av. Amazonas 100");
        agencia.setLatitud(new BigDecimal("-0.1807"));
        agencia.setLongitud(new BigDecimal("-78.4678"));
        respuesta.setAgencias(List.of(agencia));
        return respuesta;
    }

    private static RespuestaComercioQr exitoComercioQr() {
        RespuestaComercioQr respuesta = new RespuestaComercioQr();
        exito(respuesta, "200", "Comercio identificado correctamente");
        ComercioQrDTO comercio = new ComercioQrDTO();
        comercio.setToken(QR_TOKEN);
        comercio.setNombre("Supermercado Los Andes");
        comercio.setMoneda("USD");
        comercio.setEstado("ACTIVO");
        respuesta.setComercio(comercio);
        return respuesta;
    }

    private static RespuestaPagoQr exitoPagoQr() {
        RespuestaPagoQr respuesta = new RespuestaPagoQr();
        exito(respuesta, "200", "Pago realizado correctamente");
        PagoQrDTO pago = new PagoQrDTO();
        pago.setReferencia("PQR-20261207-ABCDEF12");
        pago.setNombreComercio("Supermercado Los Andes");
        pago.setMonto(new BigDecimal("10.00"));
        pago.setMoneda("USD");
        pago.setEstado("COMPLETADO");
        respuesta.setPago(pago);
        respuesta.setSaldoNuevo(new BigDecimal("6790.00"));
        return respuesta;
    }

    /** Token del código QR de prueba que devuelve el servidor simulado. */
    static final String QR_TOKEN = "11111111-2222-3333-4444-555555555555";

    /**
     * @return {@code true} si el cliente recibió alguna llamada
     */
    boolean recibioLlamadas() {
        return !llamadas.isEmpty();
    }

    /**
     * @return la cantidad de llamadas que recibió el cliente
     */
    int cantidadDeLlamadas() {
        return llamadas.size();
    }

    private void registrar(String llamada) {
        if (servidorApagado) {
            throw new ExcepcionServicio("No se pudo comunicar con el servidor en http://falso", null);
        }
        llamadas.add(llamada);
    }

    /**
     * Prepara una respuesta de error del catálogo.
     *
     * @param <R>     tipo de respuesta
     * @param respuesta sobre a preparar
     * @param codigo   código del catálogo
     * @param mensaje  mensaje literal del catálogo
     * @return el mismo sobre, con estado de error
     */
    static <R extends RespuestaBase> R error(R respuesta, String codigo, String mensaje) {
        respuesta.setEstado("ERROR");
        respuesta.setCodigo(codigo);
        respuesta.setMensaje(mensaje);
        return respuesta;
    }

    /**
     * Prepara una respuesta de éxito.
     *
     * @param <R>     tipo de respuesta
     * @param respuesta sobre a preparar
     * @param codigo   código del catálogo
     * @param mensaje  mensaje literal del catálogo
     * @return el mismo sobre, con estado de éxito
     */
    static <R extends RespuestaBase> R exito(R respuesta, String codigo, String mensaje) {
        respuesta.setEstado("OK");
        respuesta.setCodigo(codigo);
        respuesta.setMensaje(mensaje);
        return respuesta;
    }

    private static RespuestaAutenticacion autenticacionExitosa() {
        RespuestaAutenticacion respuesta = new RespuestaAutenticacion();
        exito(respuesta, "200", "Autenticación exitosa");
        respuesta.setToken(TOKEN);
        respuesta.setEmpleado("0001");
        respuesta.setNombreEmpleado("Carlos Romero");
        respuesta.setExpiracion(EXPIRACION_FUTURA);
        respuesta.setRol("Consultas");
        return respuesta;
    }

    private static RespuestaCuentas exitoCuentas() {
        RespuestaCuentas respuesta = new RespuestaCuentas();
        exito(respuesta, "200", "Cuentas consultadas correctamente");
        respuesta.setCedula(CEDULA);
        respuesta.setNombreCliente("Cliente de Prueba");
        respuesta.setCuentas(List.of(cuenta(CUENTA, "6800.00")));
        return respuesta;
    }

    private static RespuestaCuenta exitoCuenta() {
        RespuestaCuenta respuesta = new RespuestaCuenta();
        exito(respuesta, "200", "Cuenta consultada correctamente");
        respuesta.setCuenta(cuenta(CUENTA, "6800.00"));
        return respuesta;
    }

    private static RespuestaMovimientos exitoMovimientos() {
        RespuestaMovimientos respuesta = new RespuestaMovimientos();
        exito(respuesta, "200", "Movimientos consultados correctamente");
        respuesta.setCuenta(CUENTA);
        respuesta.setMovimientos(List.of(movimiento()));
        return respuesta;
    }

    private static RespuestaMovimiento exitoMovimiento() {
        RespuestaMovimiento respuesta = new RespuestaMovimiento();
        exito(respuesta, "200", "Depósito realizado correctamente");
        respuesta.setSaldoNuevo(new BigDecimal("6900.00"));
        respuesta.setCostoAplicado(BigDecimal.ZERO);
        respuesta.setItfAplicado(BigDecimal.ZERO);
        respuesta.setMovimiento(movimiento());
        return respuesta;
    }

    private static RespuestaTransferencia exitoTransferencia() {
        RespuestaTransferencia respuesta = new RespuestaTransferencia();
        exito(respuesta, "200", "Transferencia realizada correctamente");
        respuesta.setNumeroOrigen(8);
        respuesta.setNumeroDestino(9);
        respuesta.setSaldoOrigen(new BigDecimal("6775.00"));
        respuesta.setSaldoDestino(new BigDecimal("7429.00"));
        respuesta.setItfAplicado(new BigDecimal("0.02"));
        return respuesta;
    }

    private static RespuestaCostos exitoCostos() {
        RespuestaCostos respuesta = new RespuestaCostos();
        exito(respuesta, "200", "Costos de mantenimiento consultados correctamente");
        respuesta.setSaldoActual(new BigDecimal("6800.00"));
        respuesta.setCostoMantenimiento(new BigDecimal("5.00"));
        respuesta.setCostoMovimiento(new BigDecimal("0.50"));
        respuesta.setInteresProyectado(new BigDecimal("54.40"));
        respuesta.setLimiteMantenimiento(new BigDecimal("100.00"));
        respuesta.setOperacionesSinCosto(15);
        return respuesta;
    }

    private static CuentaDTO cuenta(String codigo, String saldo) {
        CuentaDTO cuenta = new CuentaDTO();
        cuenta.setCodigo(codigo);
        cuenta.setMoneda("01");
        cuenta.setDescripcionMoneda("Soles");
        cuenta.setSaldo(new BigDecimal(saldo));
        cuenta.setEstado("ACTIVO");
        cuenta.setCodigoCliente("00001");
        cuenta.setNombreCliente("Cliente de Prueba");
        cuenta.setCodigoSucursal("001");
        cuenta.setFechaCreacion("2020-01-01");
        cuenta.setClave("ABC123");
        cuenta.setOperacionesRealizadas(7);
        return cuenta;
    }

    private static MovimientoDTO movimiento() {
        MovimientoDTO movimiento = new MovimientoDTO();
        movimiento.setNumero(1);
        movimiento.setFecha("2026-01-05");
        movimiento.setTipoCodigo("001");
        movimiento.setTipoDescripcion("Apertura de Cuenta");
        movimiento.setTipoAccion("INGRESO");
        movimiento.setImporte(new BigDecimal("1000.00"));
        movimiento.setReferencia("");
        movimiento.setEmpleado("0001");
        return movimiento;
    }
}
