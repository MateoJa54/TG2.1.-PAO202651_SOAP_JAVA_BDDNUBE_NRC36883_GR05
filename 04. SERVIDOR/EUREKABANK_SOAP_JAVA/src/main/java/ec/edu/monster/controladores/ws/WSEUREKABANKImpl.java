package ec.edu.monster.controladores.ws;

import ec.edu.monster.datos.ClienteDAO;
import ec.edu.monster.datos.CostoDAO;
import ec.edu.monster.datos.CuentaDAO;
import ec.edu.monster.datos.LogSessionDAO;
import ec.edu.monster.datos.MonedaDAO;
import ec.edu.monster.datos.MovimientoDAO;
import ec.edu.monster.datos.ParametroDAO;
import ec.edu.monster.datos.ProveedorConexion;
import ec.edu.monster.datos.TipoMovimientoDAO;
import ec.edu.monster.datos.UsuarioDAO;
import ec.edu.monster.datos.UnidadTrabajoJdbc;
import ec.edu.monster.modelos.CodigoRespuesta;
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
import ec.edu.monster.servicios.FabricaRespuestas;
import ec.edu.monster.servicios.ServicioCostos;
import ec.edu.monster.servicios.ServicioAgencias;
import ec.edu.monster.servicios.ServicioPagosQr;
import ec.edu.monster.datos.AgenciaDAO;
import ec.edu.monster.datos.ComercioQrDAO;
import ec.edu.monster.datos.PagoQrDAO;
import ec.edu.monster.modelos.RespuestaAgencias;
import ec.edu.monster.modelos.RespuestaComercioQr;
import ec.edu.monster.modelos.RespuestaPagoQr;
import ec.edu.monster.servicios.ServicioCuentas;
import ec.edu.monster.servicios.ServicioMovimientos;
import jakarta.jws.WebService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Fachada del servicio web SOAP {@code WSEUREKABANK}.
 *
 * <p>Solo delega: no decide nada y no contiene reglas de negocio. La logica
 * vive en {@code servicios} y el acceso a datos en {@code datos}.
 *
 * <p>El servidor nunca lanza una excepcion al cliente por una regla de
 * negocio: cualquier fallo inesperado se convierte en un sobre con
 * {@code estado=ERROR} y el codigo {@code ERR-001}, con su mensaje literal.
 */
@WebService(
        name = "WSEUREKABANK",
        serviceName = "WSEUREKABANK",
        portName = "WSEUREKABANKPort",
        targetNamespace = "http://ws.monster.edu.ec/",
        endpointInterface = "ec.edu.monster.controladores.ws.WSEUREKABANK")
public class WSEUREKABANKImpl implements WSEUREKABANK {

    private static final Logger LOGGER = Logger.getLogger(WSEUREKABANKImpl.class.getName());

    /** Variable de entorno con la vigencia del token de sesion, en minutos. */
    public static final String VARIABLE_MINUTOS_TOKEN = "EUREKABANK_TOKEN_MINUTOS";

    /** Propiedad del sistema con la vigencia del token de sesion, en minutos. */
    public static final String PROPIEDAD_MINUTOS_TOKEN = "eurekabank.token.minutos";

    /** Vigencia por defecto del token de sesion, en minutos. */
    public static final int MINUTOS_TOKEN_POR_DEFECTO = 30;

    private final TokenServicio tokenServicio;
    private final ServicioAutenticacion autenticacion;
    private final ServicioCuentas cuentas;
    private final ServicioMovimientos movimientos;
    private final ServicioCostos costos;
    private ServicioAgencias agencias;
    private ServicioPagosQr pagosQr;

    /**
     * Constructor que ensambla el servicio con la configuracion del entorno.
     * Lo usa el contenedor de servlets.
     */
    public WSEUREKABANKImpl() {
        TokenServicio tokens = new TokenServicio(vigenciaToken(), Clock.systemUTC());
        ProveedorConexion proveedor = new ProveedorConexion();
        ClienteDAO clienteDAO = new ClienteDAO(proveedor);
        CuentaDAO cuentaDAO = new CuentaDAO(proveedor);
        MovimientoDAO movimientoDAO = new MovimientoDAO(proveedor);
        UsuarioDAO usuarioDAO = new UsuarioDAO(proveedor);
        ParametroDAO parametroDAO = new ParametroDAO(proveedor);
        TipoMovimientoDAO tipoMovimientoDAO = new TipoMovimientoDAO(proveedor);
        MonedaDAO monedaDAO = new MonedaDAO(proveedor);
        CostoDAO costoDAO = new CostoDAO(proveedor);
        LogSessionDAO logSessionDAO = new LogSessionDAO(proveedor);
        UnidadTrabajoJdbc unidadTrabajo = new UnidadTrabajoJdbc(proveedor);

        this.tokenServicio = tokens;
        this.autenticacion = new ServicioAutenticacion(usuarioDAO, logSessionDAO, tokens);
        this.cuentas = new ServicioCuentas(clienteDAO, cuentaDAO, tokens);
        this.movimientos = new ServicioMovimientos(cuentaDAO, movimientoDAO, tipoMovimientoDAO,
                parametroDAO, costoDAO, monedaDAO, unidadTrabajo, tokens);
        this.costos = new ServicioCostos(cuentaDAO, costoDAO, monedaDAO, parametroDAO, tokens);
        AgenciaDAO agenciaDAO = new AgenciaDAO(proveedor);
        ComercioQrDAO comercioQrDAO = new ComercioQrDAO(proveedor);
        PagoQrDAO pagoQrDAO = new PagoQrDAO(proveedor);
        this.agencias = new ServicioAgencias(agenciaDAO, tokens);
        this.pagosQr = new ServicioPagosQr(comercioQrDAO, cuentaDAO, pagoQrDAO, movimientoDAO,
                tipoMovimientoDAO, monedaDAO, unidadTrabajo, tokens, Clock.systemDefaultZone());
    }

    /**
     * Constructor con las dependencias explicitas, usado por las pruebas.
     *
     * @param tokenServicio registro de tokens
     * @param autenticacion servicio de autenticacion
     * @param cuentas       servicio de consulta de cuentas
     * @param movimientos   servicio de movimientos
     * @param costos        servicio de proyeccion de costos
     */
    public WSEUREKABANKImpl(TokenServicio tokenServicio, ServicioAutenticacion autenticacion,
            ServicioCuentas cuentas, ServicioMovimientos movimientos, ServicioCostos costos) {
        this.tokenServicio = Objects.requireNonNull(tokenServicio, "El registro de tokens es obligatorio");
        this.autenticacion = Objects.requireNonNull(autenticacion,
                "El servicio de autenticacion es obligatorio");
        this.cuentas = Objects.requireNonNull(cuentas, "El servicio de cuentas es obligatorio");
        this.movimientos = Objects.requireNonNull(movimientos,
                "El servicio de movimientos es obligatorio");
        this.costos = Objects.requireNonNull(costos, "El servicio de costos es obligatorio");
    }

    @Override
    public RespuestaAutenticacion autenticar(String usuario, String clave) {
        return ejecutarSeguro(() -> autenticacion.autenticar(usuario, clave),
                () -> FabricaRespuestas.autenticacionFallida(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaBase cerrarSesion(String token) {
        return ejecutarSeguro(() -> autenticacion.cerrarSesion(token),
                () -> FabricaRespuestas.cierreSesionFallido(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaCuentas listarCuentas(String token) {
        return ejecutarSeguro(() -> cuentas.listarCuentas(token),
                () -> FabricaRespuestas.cuentasFallidas(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaCuentas listarCuentasPorCliente(String cedula, String token) {
        return ejecutarSeguro(() -> cuentas.listarCuentasPorCliente(cedula, token),
                () -> FabricaRespuestas.cuentasFallidas(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaCuenta consultarCuenta(String cuenta, String token) {
        return ejecutarSeguro(() -> cuentas.consultarCuenta(cuenta, token),
                () -> FabricaRespuestas.cuentaFallida(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaMovimientos consultarMovimientos(String cuenta, String token) {
        return ejecutarSeguro(() -> movimientos.consultarMovimientos(cuenta, token),
                () -> FabricaRespuestas.movimientosFallidos(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaMovimiento realizarDeposito(String cuenta, BigDecimal monto, String token) {
        return ejecutarSeguro(() -> movimientos.realizarDeposito(cuenta, monto, token),
                () -> FabricaRespuestas.movimientoFallido(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaMovimiento realizarRetiro(String cuenta, BigDecimal monto, String token) {
        return ejecutarSeguro(() -> movimientos.realizarRetiro(cuenta, monto, token),
                () -> FabricaRespuestas.movimientoFallido(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaTransferencia realizarTransferencia(String cuentaOrigen, String cuentaDestino,
            BigDecimal monto, String token) {
        return ejecutarSeguro(
                () -> movimientos.realizarTransferencia(cuentaOrigen, cuentaDestino, monto, token),
                () -> FabricaRespuestas.transferenciaFallida(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaCostos consultarCostosMantenimiento(String cuenta, String token) {
        return ejecutarSeguro(() -> costos.consultarCostosMantenimiento(cuenta, token),
                () -> FabricaRespuestas.costosFallidos(CodigoRespuesta.ERR_001));
    }

    /**
     * Constructor con los servicios del mashup (contrato v2.0) inyectados, usado por las pruebas.
     *
     * @param tokenServicio registro de tokens
     * @param autenticacion servicio de autenticacion
     * @param cuentas       servicio de consulta de cuentas
     * @param movimientos   servicio de movimientos
     * @param costos        servicio de costos
     * @param agencias      servicio de agencias
     * @param pagosQr       servicio de pagos con codigo QR
     */
    public WSEUREKABANKImpl(TokenServicio tokenServicio, ServicioAutenticacion autenticacion,
            ServicioCuentas cuentas, ServicioMovimientos movimientos, ServicioCostos costos,
            ServicioAgencias agencias, ServicioPagosQr pagosQr) {
        this(tokenServicio, autenticacion, cuentas, movimientos, costos);
        this.agencias = Objects.requireNonNull(agencias, "El servicio de agencias es obligatorio");
        this.pagosQr = Objects.requireNonNull(pagosQr, "El servicio de pagos QR es obligatorio");
    }

    @Override
    public RespuestaAgencias listarAgencias(String token) {
        return ejecutarSeguro(() -> agencias.listarAgencias(token),
                () -> FabricaRespuestas.agenciasFallidas(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaComercioQr consultarComercioQr(String contenidoQr, String token) {
        return ejecutarSeguro(() -> pagosQr.consultarComercio(contenidoQr, token),
                () -> FabricaRespuestas.comercioQrFallido(CodigoRespuesta.ERR_001));
    }

    @Override
    public RespuestaPagoQr pagarConQr(String contenidoQr, String cuentaOrigen, BigDecimal monto,
            String claveIdempotencia, String token) {
        return ejecutarSeguro(() -> pagosQr.pagarConQr(contenidoQr, cuentaOrigen, monto,
                claveIdempotencia, token),
                () -> FabricaRespuestas.pagoQrFallido(CodigoRespuesta.ERR_001));
    }

    /**
     * @return el registro de tokens que usa el servicio
     */
    public TokenServicio getTokenServicio() {
        return tokenServicio;
    }

    private <R> R ejecutarSeguro(Supplier<R> operacion, Supplier<R> alFallar) {
        try {
            return operacion.get();
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Error inesperado al procesar la peticion", e);
            return alFallar.get();
        }
    }

    private static Duration vigenciaToken() {
        String valor = System.getenv(VARIABLE_MINUTOS_TOKEN);
        if (valor == null || valor.isBlank()) {
            valor = System.getProperty(PROPIEDAD_MINUTOS_TOKEN);
        }
        if (valor == null || valor.isBlank()) {
            return Duration.ofMinutes(MINUTOS_TOKEN_POR_DEFECTO);
        }
        try {
            return Duration.ofMinutes(Long.parseLong(valor.trim()));
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING,
                    "El valor de " + VARIABLE_MINUTOS_TOKEN + " no es un numero: se usa el defecto");
            return Duration.ofMinutes(MINUTOS_TOKEN_POR_DEFECTO);
        }
    }
}
