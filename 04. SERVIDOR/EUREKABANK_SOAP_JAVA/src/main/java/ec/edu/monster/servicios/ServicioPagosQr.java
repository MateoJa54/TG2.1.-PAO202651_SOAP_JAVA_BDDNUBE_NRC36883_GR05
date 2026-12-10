package ec.edu.monster.servicios;

import ec.edu.monster.datos.IComercioQrDAO;
import ec.edu.monster.datos.IComercioQrDAO.Registro;
import ec.edu.monster.datos.ICuentaDAO;
import ec.edu.monster.datos.IMonedaDAO;
import ec.edu.monster.datos.IMovimientoDAO;
import ec.edu.monster.datos.IPagoQrDAO;
import ec.edu.monster.datos.ITipoMovimientoDAO;
import ec.edu.monster.datos.UnidadTrabajo;
import ec.edu.monster.modelos.CodigoRespuesta;
import ec.edu.monster.modelos.ComercioQrDTO;
import ec.edu.monster.modelos.CuentaDTO;
import ec.edu.monster.modelos.MovimientoDTO;
import ec.edu.monster.modelos.PagoQrDTO;
import ec.edu.monster.modelos.RespuestaComercioQr;
import ec.edu.monster.modelos.RespuestaPagoQr;
import ec.edu.monster.seguridad.TokenServicio;
import ec.edu.monster.utilidades.Codigos;
import ec.edu.monster.utilidades.FormatoDinero;
import ec.edu.monster.utilidades.Textos;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Servicio de pagos con codigo QR (contrato v2.0, operaciones 11 y 12).
 *
 * <p>Reglas nuevas del contrato v2.0:
 * <ul>
 *   <li>RB-15: el QR contiene {@code EUREKABANK|PAY|<token UUID>}. El token solo
 *       localiza el comercio; no autoriza un pago por si mismo.</li>
 *   <li>RB-16: un pago QR no cobra ITF (RB-08 solo aplica a transferencias) ni
 *       cargo por movimiento (RB-09). Se registra en el libro de movimientos como
 *       una transferencia (tipos 009 y 008) y ademas en {@code pago_qr}.</li>
 *   <li>RB-17: la clave de idempotencia evita cobrar dos veces. Si ya existe, se
 *       devuelve el pago anterior con el codigo 200 y sin mover saldos.</li>
 * </ul>
 *
 * <p>Orden de validacion de {@code pagarConQr}: token, datos, idempotencia,
 * monto, QR, cuenta origen, cuenta receptora, misma cuenta, moneda, saldo y
 * moneda soportada. La idempotencia se consulta antes del monto para que un
 * reenvio devuelva siempre el mismo resultado.
 */
public class ServicioPagosQr {

    /** Prefijo fijo del contenido de un codigo QR de EURECABANK. */
    public static final String PREFIJO_QR = "EUREKABANK|PAY|";

    /** Longitud maxima de la clave de idempotencia (columna de 64 caracteres). */
    static final int LONGITUD_MAXIMA_CLAVE = 64;

    private static final Pattern FORMATO_TOKEN = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$");
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern(Codigos.FORMATO_FECHA);
    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern(Codigos.FORMATO_FECHA_HORA);
    private static final String ESTADO_QR_ACTIVO = "ACTIVO";
    private static final String ESTADO_PAGO_COMPLETADO = "COMPLETADO";
    private static final String TIPO_SALIDA = ServicioMovimientos.TIPO_TRANSFERENCIA_SALIDA;
    private static final String TIPO_ENTRADA = ServicioMovimientos.TIPO_TRANSFERENCIA_INGRESO;

    private final IComercioQrDAO comercioDAO;
    private final ICuentaDAO cuentaDAO;
    private final IPagoQrDAO pagoDAO;
    private final IMovimientoDAO movimientoDAO;
    private final ITipoMovimientoDAO tipoMovimientoDAO;
    private final IMonedaDAO monedaDAO;
    private final UnidadTrabajo unidadTrabajo;
    private final TokenServicio tokenServicio;
    private final Clock reloj;

    /**
     * @param comercioDAO      repositorio de codigos QR
     * @param cuentaDAO        repositorio de cuentas
     * @param pagoDAO          repositorio de pagos QR
     * @param movimientoDAO    repositorio de movimientos
     * @param tipoMovimientoDAO catalogo de tipos de movimiento
     * @param monedaDAO        catalogo de monedas
     * @param unidadTrabajo    transaccion del pago
     * @param tokenServicio    registro de tokens
     * @param reloj            reloj del servicio (las pruebas usan uno fijo)
     */
    public ServicioPagosQr(IComercioQrDAO comercioDAO, ICuentaDAO cuentaDAO, IPagoQrDAO pagoDAO,
            IMovimientoDAO movimientoDAO, ITipoMovimientoDAO tipoMovimientoDAO, IMonedaDAO monedaDAO,
            UnidadTrabajo unidadTrabajo, TokenServicio tokenServicio, Clock reloj) {
        this.comercioDAO = Objects.requireNonNull(comercioDAO, "El repositorio de QR es obligatorio");
        this.cuentaDAO = Objects.requireNonNull(cuentaDAO, "El repositorio de cuentas es obligatorio");
        this.pagoDAO = Objects.requireNonNull(pagoDAO, "El repositorio de pagos es obligatorio");
        this.movimientoDAO = Objects.requireNonNull(movimientoDAO,
                "El repositorio de movimientos es obligatorio");
        this.tipoMovimientoDAO = Objects.requireNonNull(tipoMovimientoDAO,
                "El catalogo de tipos de movimiento es obligatorio");
        this.monedaDAO = Objects.requireNonNull(monedaDAO, "El catalogo de monedas es obligatorio");
        this.unidadTrabajo = Objects.requireNonNull(unidadTrabajo,
                "La unidad de trabajo es obligatoria");
        this.tokenServicio = Objects.requireNonNull(tokenServicio,
                "El registro de tokens es obligatorio");
        this.reloj = Objects.requireNonNull(reloj, "El reloj es obligatorio");
    }

    /**
     * Operacion 11: identifica al comercio de un codigo QR antes de pagar.
     *
     * @param contenidoQr contenido completo leido del QR
     * @param token       token de sesion
     * @return el sobre con el nombre y la moneda del comercio
     */
    public RespuestaComercioQr consultarComercio(String contenidoQr, String token) {
        CodigoRespuesta acceso = tokenServicio.validarToken(token);
        if (acceso != CodigoRespuesta.OK_200) {
            return FabricaRespuestas.comercioQrFallido(acceso);
        }
        if (Textos.estaVacio(contenidoQr)) {
            return FabricaRespuestas.comercioQrFallido(CodigoRespuesta.DAT_001);
        }
        ResultadoQr qr = validarQr(contenidoQr);
        if (qr.error() != null) {
            return FabricaRespuestas.comercioQrFallido(qr.error());
        }
        Registro registro = qr.registro();
        return FabricaRespuestas.comercioQrExitoso(new ComercioQrDTO(registro.token(),
                registro.nombre(), registro.moneda(), registro.estadoQr()));
    }

    /**
     * Operacion 12: paga a un comercio con un codigo QR desde una cuenta del cliente.
     *
     * @param contenidoQr       contenido completo del QR
     * @param cuentaOrigen      cuenta que paga
     * @param monto             importe a pagar
     * @param claveIdempotencia clave generada por el cliente para esta operacion
     * @param token             token de sesion
     * @return el sobre con el pago y el saldo nuevo de la cuenta de origen
     */
    public RespuestaPagoQr pagarConQr(String contenidoQr, String cuentaOrigen, BigDecimal monto,
            String claveIdempotencia, String token) {
        CodigoRespuesta acceso = tokenServicio.validarToken(token);
        if (acceso != CodigoRespuesta.OK_200) {
            return FabricaRespuestas.pagoQrFallido(acceso);
        }
        if (Textos.estaVacio(contenidoQr) || Textos.estaVacio(cuentaOrigen)
                || Textos.estaVacio(claveIdempotencia) || monto == null
                || claveIdempotencia.trim().length() > LONGITUD_MAXIMA_CLAVE) {
            return FabricaRespuestas.pagoQrFallido(CodigoRespuesta.DAT_001);
        }
        String clave = claveIdempotencia.trim();
        Optional<PagoQrDTO> previo = pagoDAO.buscarPorClave(clave);
        if (previo.isPresent()) {
            return FabricaRespuestas.pagoQrRepetido(previo.get());
        }
        if (!FormatoDinero.esMontoValido(monto)) {
            return FabricaRespuestas.pagoQrFallido(CodigoRespuesta.MON_001);
        }
        ResultadoQr qr = validarQr(contenidoQr);
        if (qr.error() != null) {
            return FabricaRespuestas.pagoQrFallido(qr.error());
        }
        Registro comercio = qr.registro();
        String origen = cuentaOrigen.trim();
        if (origen.equals(comercio.cuentaReceptora())) {
            return FabricaRespuestas.pagoQrFallido(CodigoRespuesta.CTA_003);
        }
        Optional<CuentaDTO> datoOrigen = cuentaDAO.buscarPorCodigo(origen);
        if (datoOrigen.isEmpty()) {
            return FabricaRespuestas.pagoQrFallido(CodigoRespuesta.CTA_001);
        }
        if (!ServicioCuentas.ESTADO_ACTIVO.equals(datoOrigen.get().getEstado())) {
            return FabricaRespuestas.pagoQrFallido(CodigoRespuesta.CTA_002);
        }
        if (!datoOrigen.get().getMoneda().equals(comercio.moneda())) {
            return FabricaRespuestas.pagoQrFallido(CodigoRespuesta.CTA_004);
        }
        BigDecimal importe = FormatoDinero.aDosDecimales(monto);
        if (datoOrigen.get().getSaldo().compareTo(importe) < 0) {
            return FabricaRespuestas.pagoQrFallido(CodigoRespuesta.SAL_001);
        }
        if (!monedaDAO.estaSoportada(datoOrigen.get().getMoneda())) {
            return FabricaRespuestas.pagoQrFallido(CodigoRespuesta.MON_002);
        }
        String empleado = empleadoDelToken(token);
        ResultadoPago resultado = unidadTrabajo.ejecutar(
                conexion -> ejecutarPago(conexion, origen, comercio, importe, clave, empleado));
        if (resultado.codigo() != CodigoRespuesta.OK_200) {
            return FabricaRespuestas.pagoQrFallido(resultado.codigo());
        }
        return FabricaRespuestas.pagoQrExitoso(resultado.pago(), resultado.saldoOrigen());
    }

    /**
     * Valida el contenido del QR contra la base de datos (sin transaccion).
     */
    private ResultadoQr validarQr(String contenidoQr) {
        String token = extraerToken(contenidoQr);
        if (token == null) {
            return ResultadoQr.fallido(CodigoRespuesta.QR_001);
        }
        Optional<Registro> registro = comercioDAO.buscarPorToken(token);
        if (registro.isEmpty()) {
            return ResultadoQr.fallido(CodigoRespuesta.QR_001);
        }
        Registro qr = registro.get();
        boolean expirado = qr.expiracion() != null
                && !LocalDateTime.now(reloj).isBefore(qr.expiracion());
        if (!ESTADO_QR_ACTIVO.equals(qr.estadoQr()) || expirado) {
            return ResultadoQr.fallido(CodigoRespuesta.QR_002);
        }
        Optional<CuentaDTO> receptora = cuentaDAO.buscarPorCodigo(qr.cuentaReceptora());
        if (receptora.isEmpty() || !ServicioCuentas.ESTADO_ACTIVO.equals(receptora.get().getEstado())) {
            return ResultadoQr.fallido(CodigoRespuesta.QR_002);
        }
        return ResultadoQr.exitoso(qr);
    }

    /**
     * Extrae el token UUID del contenido del QR. Devuelve {@code null} si el
     * formato no es EUREKABANK|PAY|token.
     */
    static String extraerToken(String contenidoQr) {
        String contenido = contenidoQr.trim();
        if (!contenido.startsWith(PREFIJO_QR)) {
            return null;
        }
        String token = contenido.substring(PREFIJO_QR.length()).toLowerCase(Locale.ROOT);
        return FORMATO_TOKEN.matcher(token).matches() ? token : null;
    }

    /**
     * Transaccion del pago: bloquea las dos cuentas en orden ascendente, registra
     * los dos movimientos, actualiza los saldos y guarda el pago.
     */
    private ResultadoPago ejecutarPago(Connection conexion, String origen, Registro comercio,
            BigDecimal importe, String clave, String empleado) {
        String receptora = comercio.cuentaReceptora();
        String primero = origen.compareTo(receptora) < 0 ? origen : receptora;
        String segundo = primero.equals(origen) ? receptora : origen;
        CuentaDTO bloqueadaPrimero = cuentaDAO.bloquearPorCodigo(conexion, primero)
                .orElseThrow(() -> new IllegalStateException(
                        "La cuenta " + primero + " desaparecio durante el pago"));
        CuentaDTO bloqueadaSegundo = cuentaDAO.bloquearPorCodigo(conexion, segundo)
                .orElseThrow(() -> new IllegalStateException(
                        "La cuenta " + segundo + " desaparecio durante el pago"));
        CuentaDTO bloqueadaOrigen = primero.equals(origen) ? bloqueadaPrimero : bloqueadaSegundo;
        CuentaDTO bloqueadaDestino = primero.equals(origen) ? bloqueadaSegundo : bloqueadaPrimero;
        if (!ServicioCuentas.ESTADO_ACTIVO.equals(bloqueadaOrigen.getEstado())
                || !ServicioCuentas.ESTADO_ACTIVO.equals(bloqueadaDestino.getEstado())) {
            return ResultadoPago.fallido(CodigoRespuesta.CTA_002);
        }
        if (bloqueadaOrigen.getSaldo().compareTo(importe) < 0) {
            return ResultadoPago.fallido(CodigoRespuesta.SAL_001);
        }
        int numeroOrigen = bloqueadaOrigen.getOperacionesRealizadas() + 1;
        int numeroDestino = bloqueadaDestino.getOperacionesRealizadas() + 1;
        BigDecimal saldoOrigen = FormatoDinero.restar(bloqueadaOrigen.getSaldo(), importe);
        BigDecimal saldoDestino = FormatoDinero.sumar(bloqueadaDestino.getSaldo(), importe);
        String referencia = generarReferencia();

        movimientoDAO.insertar(conexion, origen,
                crearMovimiento(numeroOrigen, TIPO_SALIDA, importe, receptora, empleado));
        movimientoDAO.insertar(conexion, receptora,
                crearMovimiento(numeroDestino, TIPO_ENTRADA, importe, origen, empleado));
        cuentaDAO.actualizarSaldoYContador(conexion, origen, saldoOrigen, numeroOrigen);
        cuentaDAO.actualizarSaldoYContador(conexion, receptora, saldoDestino, numeroDestino);

        PagoQrDTO pago = new PagoQrDTO(referencia, origen, receptora, comercio.token(),
                comercio.nombre(), importe, comercio.moneda(), ESTADO_PAGO_COMPLETADO,
                LocalDateTime.now(reloj).format(FORMATO_FECHA_HORA));
        pagoDAO.insertar(conexion, pago, clave);
        return ResultadoPago.exitoso(pago, saldoOrigen);
    }

    private String generarReferencia() {
        String sufijo = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return "PQR-" + LocalDate.now(reloj).format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + sufijo;
    }

    private MovimientoDTO crearMovimiento(int numero, String tipo, BigDecimal importe,
            String referencia, String empleado) {
        ITipoMovimientoDAO.TipoMovimiento tipoMovimiento = tipoMovimientoDAO.buscarPorCodigo(tipo)
                .orElseThrow(() -> new IllegalStateException(
                        "El tipo de movimiento " + tipo + " no existe en el catalogo"));
        return new MovimientoDTO(numero, LocalDate.now(reloj).format(FORMATO_FECHA), tipo,
                tipoMovimiento.descripcion(), tipoMovimiento.accion(),
                FormatoDinero.aDosDecimales(importe), referencia, empleado);
    }

    private String empleadoDelToken(String token) {
        return tokenServicio.obtenerSesion(token)
                .map(TokenServicio.Sesion::getEmpleado)
                .orElseThrow(() -> new IllegalStateException(
                        "El token no tiene una sesion asociada"));
    }

    /** Resultado de validar un QR: o un error del catalogo, o el registro. */
    private record ResultadoQr(CodigoRespuesta error, Registro registro) {

        static ResultadoQr fallido(CodigoRespuesta codigo) {
            return new ResultadoQr(codigo, null);
        }

        static ResultadoQr exitoso(Registro registro) {
            return new ResultadoQr(null, registro);
        }
    }

    /** Resultado de la transaccion del pago. */
    private record ResultadoPago(CodigoRespuesta codigo, PagoQrDTO pago, BigDecimal saldoOrigen) {

        static ResultadoPago fallido(CodigoRespuesta codigo) {
            return new ResultadoPago(codigo, null, null);
        }

        static ResultadoPago exitoso(PagoQrDTO pago, BigDecimal saldoOrigen) {
            return new ResultadoPago(CodigoRespuesta.OK_200, pago, saldoOrigen);
        }
    }
}
