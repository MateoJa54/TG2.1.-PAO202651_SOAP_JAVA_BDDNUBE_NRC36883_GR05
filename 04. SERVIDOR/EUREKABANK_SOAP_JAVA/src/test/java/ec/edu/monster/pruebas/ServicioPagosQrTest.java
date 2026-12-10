package ec.edu.monster.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.datos.IComercioQrDAO;
import ec.edu.monster.datos.ICuentaDAO;
import ec.edu.monster.datos.IPagoQrDAO;
import ec.edu.monster.modelos.CodigoRespuesta;
import ec.edu.monster.modelos.CuentaDTO;
import ec.edu.monster.modelos.PagoQrDTO;
import ec.edu.monster.modelos.RespuestaComercioQr;
import ec.edu.monster.modelos.RespuestaPagoQr;
import ec.edu.monster.seguridad.TokenServicio;
import ec.edu.monster.servicios.ServicioPagosQr;
import ec.edu.monster.utilidades.Codigos;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del pago con codigo QR (contrato v2.0, operaciones 11 y 12) con dobles
 * en lugar de la base de datos. Cubren las reglas RB-15, RB-16 y RB-17.
 */
class ServicioPagosQrTest {

    private static final Instant INICIO = Instant.parse("2026-12-07T15:00:00Z");
    private static final String TOKEN_QR = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";
    private static final String QR_VALIDO = ServicioPagosQr.PREFIJO_QR + TOKEN_QR;
    private static final String ORIGEN = "00000001";
    private static final String RECEPTORA = "00000002";

    private ServicioPagosQr servicio;
    private CuentaDAOFalsa cuentas;
    private ComercioQrDAOFalso comercios;
    private PagoQrDAOFalso pagos;
    private Dobles.MovimientoDAOFalso movimientos;
    private String token;

    @BeforeEach
    void preparar() {
        cuentas = new CuentaDAOFalsa()
                .con(cuenta(ORIGEN, "01", "ACTIVO", "2500.00", 7))
                .con(cuenta(RECEPTORA, "01", "ACTIVO", "1000.00", 3))
                .con(cuenta("00000003", "02", "ACTIVO", "300.00", 1));
        comercios = new ComercioQrDAOFalso()
                .con(new IComercioQrDAO.Registro(TOKEN_QR, "Supermercado Los Andes",
                        "ACTIVO", null, RECEPTORA, "01"));
        pagos = new PagoQrDAOFalso();
        movimientos = new Dobles.MovimientoDAOFalso();
        TokenServicio tokenServicio = new TokenServicio(Duration.ofMinutes(30),
                Clock.fixed(INICIO, ZoneOffset.UTC));
        token = tokenServicio.generarToken("0001");
        servicio = new ServicioPagosQr(comercios, cuentas, pagos, movimientos,
                new Dobles.TipoMovimientoDAOFalso(),
                new Dobles.MonedaDAOFalso().conMoneda("01", "Dolares", true),
                new Dobles.UnidadTrabajoFalsa(), tokenServicio,
                Clock.fixed(INICIO, ZoneOffset.UTC));
    }

    @Test
    void consultarComercioDevuelveNombreYMonedaDelQrValido() {
        RespuestaComercioQr respuesta = servicio.consultarComercio(QR_VALIDO, token);
        assertEquals("OK", respuesta.getEstado());
        assertEquals(Codigos.MENSAJE_COMERCIO_QR_OK, respuesta.getMensaje());
        assertEquals("Supermercado Los Andes", respuesta.getComercio().getNombre());
        assertEquals("01", respuesta.getComercio().getMoneda());
    }

    @Test
    void qrConFormatoIncorrectoOTokenInexistenteDaQr001() {
        assertEquals("QR-001", servicio.consultarComercio("OTRO|PAY|" + TOKEN_QR, token).getCodigo());
        assertEquals("QR-001", servicio.consultarComercio(ServicioPagosQr.PREFIJO_QR + "no-es-uuid",
                token).getCodigo());
        assertEquals("QR-001", servicio.consultarComercio(
                ServicioPagosQr.PREFIJO_QR + "11111111-2222-3333-4444-555555555555", token).getCodigo());
    }

    @Test
    void qrInactivoOExpiradoDaQr002() {
        comercios.con(new IComercioQrDAO.Registro("5b0c6f3e-2d4a-4c1b-9e8f-7a6b5c4d3e21",
                "Inactivo", "INACTIVO", null, RECEPTORA, "01"));
        comercios.con(new IComercioQrDAO.Registro("9e8d7c6b-5a4f-4e3d-8c2b-1a0f9e8d7c6b",
                "Expirado", "ACTIVO", LocalDateTime.of(2026, 12, 1, 0, 0), RECEPTORA, "01"));
        assertEquals("QR-002", servicio.consultarComercio(
                ServicioPagosQr.PREFIJO_QR + "5b0c6f3e-2d4a-4c1b-9e8f-7a6b5c4d3e21", token).getCodigo());
        assertEquals("QR-002", servicio.consultarComercio(
                ServicioPagosQr.PREFIJO_QR + "9e8d7c6b-5a4f-4e3d-8c2b-1a0f9e8d7c6b", token).getCodigo());
    }

    @Test
    void sinTokenValidoDevuelveAuth003() {
        assertEquals("AUTH-003", servicio.consultarComercio(QR_VALIDO, "token-falso").getCodigo());
    }

    @Test
    void pagoCorrectoDebitaAlClienteYAcreditaAlComercio() {
        RespuestaPagoQr respuesta = servicio.pagarConQr(QR_VALIDO, ORIGEN,
                new BigDecimal("45.50"), "clave-1", token);
        assertEquals("OK", respuesta.getEstado());
        assertEquals(Codigos.MENSAJE_PAGO_QR_OK, respuesta.getMensaje());
        assertEquals(new BigDecimal("2454.50"), respuesta.getSaldoNuevo());
        assertEquals(new BigDecimal("1045.50"), cuentas.saldo(RECEPTORA));
        assertEquals(2, movimientos.getMovimientos().size());
        assertEquals("009", movimientos.getMovimientos().get(0).getTipoCodigo());
        assertEquals("008", movimientos.getMovimientos().get(1).getTipoCodigo());
        PagoQrDTO pago = respuesta.getPago();
        assertTrue(pago.getReferencia().startsWith("PQR-20261207-"), pago.getReferencia());
        assertEquals("COMPLETADO", pago.getEstado());
        assertEquals("Supermercado Los Andes", pago.getNombreComercio());
        assertEquals(1, pagos.insertados.size());
    }

    @Test
    void mismaClaveDeIdempotenciaNoCobraDosVeces() {
        servicio.pagarConQr(QR_VALIDO, ORIGEN, new BigDecimal("45.50"), "clave-doble", token);
        RespuestaPagoQr repetido = servicio.pagarConQr(QR_VALIDO, ORIGEN,
                new BigDecimal("45.50"), "clave-doble", token);
        assertEquals("OK", repetido.getEstado());
        assertEquals(Codigos.MENSAJE_PAGO_QR_REPETIDO, repetido.getMensaje());
        assertNull(repetido.getSaldoNuevo());
        assertEquals(new BigDecimal("1045.50"), cuentas.saldo(RECEPTORA));
        assertEquals(2, movimientos.getMovimientos().size());
        assertEquals(1, pagos.insertados.size());
    }

    @Test
    void montoInvalidoOSinSaldoSeRechazan() {
        assertEquals("MON-001", servicio.pagarConQr(QR_VALIDO, ORIGEN, BigDecimal.ZERO, "c1", token)
                .getCodigo());
        assertEquals("MON-001", servicio.pagarConQr(QR_VALIDO, ORIGEN, new BigDecimal("-10"), "c2", token)
                .getCodigo());
        assertEquals("SAL-001", servicio.pagarConQr(QR_VALIDO, ORIGEN, new BigDecimal("99999"), "c3", token)
                .getCodigo());
        assertEquals(new BigDecimal("2500.00"), cuentas.saldo(ORIGEN));
    }

    @Test
    void cuentaInexistenteInactivaOMonedaDistintaSeRechazan() {
        cuentas.con(cuenta("00000004", "01", "ANULADO", "500.00", 2));
        assertEquals("CTA-001", servicio.pagarConQr(QR_VALIDO, "99999999", new BigDecimal("1"),
                "c4", token).getCodigo());
        assertEquals("CTA-002", servicio.pagarConQr(QR_VALIDO, "00000004", new BigDecimal("1"),
                "c5", token).getCodigo());
        assertEquals("CTA-004", servicio.pagarConQr(QR_VALIDO, "00000003", new BigDecimal("1"),
                "c6", token).getCodigo());
        assertEquals("CTA-003", servicio.pagarConQr(QR_VALIDO, RECEPTORA, new BigDecimal("1"),
                "c7", token).getCodigo());
    }

    @Test
    void claveVaciaOFaltanDatosDaDat001() {
        assertEquals("DAT-001", servicio.pagarConQr(QR_VALIDO, ORIGEN, new BigDecimal("1"), " ", token)
                .getCodigo());
        assertEquals("DAT-001", servicio.pagarConQr(QR_VALIDO, ORIGEN, null, "c8", token).getCodigo());
        assertEquals("DAT-001", servicio.pagarConQr(QR_VALIDO, ORIGEN, new BigDecimal("1"),
                "c".repeat(65), token).getCodigo());
    }

    @Test
    void errorEnLaTransaccionSePropagaParaQueLaFachadaDevuelvaErr001() {
        TokenServicio tokens = new TokenServicio(Duration.ofMinutes(30),
                Clock.fixed(INICIO, ZoneOffset.UTC));
        String tokenDeSesion = tokens.generarToken("0001");
        ServicioPagosQr conFallo = new ServicioPagosQr(comercios, cuentas, pagos, movimientos,
                new Dobles.TipoMovimientoDAOFalso(),
                new Dobles.MonedaDAOFalso().conMoneda("01", "Dolares", true),
                new Dobles.UnidadTrabajoQueFalla(), tokens, Clock.fixed(INICIO, ZoneOffset.UTC));
        assertThrows(IllegalStateException.class, () -> conFallo.pagarConQr(QR_VALIDO, ORIGEN,
                new BigDecimal("1"), "c9", tokenDeSesion));
        assertEquals(0, pagos.insertados.size());
    }

    private static CuentaDTO cuenta(String codigo, String moneda, String estado, String saldo,
            int operaciones) {
        return new CuentaDTO(codigo, moneda, "Dolares", new BigDecimal(saldo), estado,
                "00001", "Juan Perez", "001", "2026-01-01", "123456", operaciones);
    }

    /** Doble de cuentas que guarda los saldos actualizados. */
    static final class CuentaDAOFalsa implements ICuentaDAO {

        @Override
        public java.util.List<CuentaDTO> listarTodas() {
            return java.util.List.copyOf(datos.values());
        }

        private final Map<String, CuentaDTO> datos = new HashMap<>();

        CuentaDAOFalsa con(CuentaDTO cuenta) {
            datos.put(cuenta.getCodigo(), cuenta);
            return this;
        }

        BigDecimal saldo(String codigo) {
            return datos.get(codigo).getSaldo();
        }

        @Override
        public List<CuentaDTO> listarPorCliente(String codigoCliente) {
            return new ArrayList<>(datos.values());
        }

        @Override
        public Optional<CuentaDTO> buscarPorCodigo(String codigo) {
            return Optional.ofNullable(datos.get(codigo));
        }

        @Override
        public Optional<CuentaDTO> bloquearPorCodigo(Connection conexion, String codigo) {
            return buscarPorCodigo(codigo);
        }

        @Override
        public void actualizarSaldoYContador(Connection conexion, String codigo,
                BigDecimal saldo, int contador) {
            CuentaDTO actual = datos.get(codigo);
            datos.put(codigo, cuenta(codigo, actual.getMoneda(), actual.getEstado(),
                    saldo.toPlainString(), contador));
        }
    }

    /** Doble del repositorio de codigos QR. */
    static final class ComercioQrDAOFalso implements IComercioQrDAO {

        private final Map<String, Registro> datos = new HashMap<>();

        ComercioQrDAOFalso con(Registro registro) {
            datos.put(registro.token(), registro);
            return this;
        }

        @Override
        public Optional<Registro> buscarPorToken(String token) {
            return Optional.ofNullable(datos.get(token));
        }
    }

    /** Doble del repositorio de pagos. */
    static final class PagoQrDAOFalso implements IPagoQrDAO {

        final List<PagoQrDTO> insertados = new ArrayList<>();
        private final Map<String, PagoQrDTO> porClave = new HashMap<>();

        @Override
        public Optional<PagoQrDTO> buscarPorClave(String claveIdempotencia) {
            return Optional.ofNullable(porClave.get(claveIdempotencia));
        }

        @Override
        public void insertar(Connection conexion, PagoQrDTO pago, String claveIdempotencia) {
            insertados.add(pago);
            porClave.put(claveIdempotencia, pago);
        }
    }
}
