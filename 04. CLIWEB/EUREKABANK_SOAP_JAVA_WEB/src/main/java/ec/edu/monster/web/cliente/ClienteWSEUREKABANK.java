package ec.edu.monster.web.cliente;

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
import ec.edu.monster.web.ws.WS_EUREKABANK;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import javax.xml.namespace.QName;

/**
 * Adaptador SOAP: implementa {@link IClienteEUREKABANK} llamando al servicio
 * web con JAX-WS. Es la única clase del cliente que sabe que existe SOAP.
 *
 * <p>No descarga el WSDL del servidor: usa la copia del contrato congelado
 * guardada en el proyecto ({@code src/main/resources/wsdl}) y solo cambia la
 * dirección a la que se envían los mensajes. Así el cliente arranca aunque el
 * servidor esté apagado y el error aparece, de forma controlada, en la
 * primera llamada.
 */
public class ClienteWSEUREKABANK implements IClienteEUREKABANK {

    /** Dirección del servicio publicado en el servidor local. */
    public static final String URL_POR_DEFECTO =
            "http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK";

    private static final QName SERVICIO =
            new QName(WS_EUREKABANK.ESPACIO_DE_NOMBRES, "WSEUREKABANK");
    private static final String WSDL_LOCAL = "/wsdl/WSEUREKABANK.wsdl";
    private static final QName PUERTO =
            new QName(WS_EUREKABANK.ESPACIO_DE_NOMBRES, "WSEUREKABANKPort");

    // Sin estos límites, un servidor que no contesta dejaría la interfaz colgada.
    private static final int ESPERA_CONEXION_MS = 5_000;
    private static final int ESPERA_RESPUESTA_MS = 30_000;

    private final String url;
    private final WS_EUREKABANK puerto;

    /**
     * @param url dirección del servicio, sin {@code ?wsdl}
     */
    public ClienteWSEUREKABANK(String url) {
        this(url, ESPERA_CONEXION_MS, ESPERA_RESPUESTA_MS);
    }

    /**
     * @param url               dirección del servicio, sin {@code ?wsdl}
     * @param esperaConexionMs  tiempo máximo para conectar, en milisegundos
     * @param esperaRespuestaMs tiempo máximo para recibir la respuesta, en milisegundos
     */
    public ClienteWSEUREKABANK(String url, int esperaConexionMs, int esperaRespuestaMs) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("La dirección del servicio es obligatoria");
        }
        this.url = url.trim();
        exigirDireccionHttp(this.url);
        URL contrato = Objects.requireNonNull(
                ClienteWSEUREKABANK.class.getResource(WSDL_LOCAL), "Falta el contrato " + WSDL_LOCAL);
        this.puerto = Service.create(contrato, SERVICIO).getPort(PUERTO, WS_EUREKABANK.class);

        Map<String, Object> contexto = ((BindingProvider) puerto).getRequestContext();
        contexto.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, this.url);
        contexto.put("com.sun.xml.ws.connect.timeout", esperaConexionMs);
        contexto.put("com.sun.xml.ws.request.timeout", esperaRespuestaMs);
    }

    /** Rechaza al arrancar una dirección mal escrita, en lugar de fallar en la primera llamada. */
    private static void exigirDireccionHttp(String direccion) {
        try {
            URI uri = new URI(direccion);
            boolean esHttp = "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme());
            if (!esHttp || uri.getHost() == null) {
                throw new IllegalArgumentException("La dirección del servicio no es válida: " + direccion);
            }
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("La dirección del servicio no es válida: " + direccion, e);
        }
    }

    /**
     * @return la dirección del servicio a la que se envían los mensajes
     */
    public String getUrl() {
        return url;
    }

    @Override
    public RespuestaAutenticacion autenticar(String usuario, String clave) {
        return llamar(() -> puerto.autenticar(usuario, clave));
    }

    @Override
    public RespuestaBase cerrarSesion(String token) {
        return llamar(() -> puerto.cerrarSesion(token));
    }

    @Override
    public RespuestaCuentas listarCuentasPorCliente(String cedula, String token) {
        return llamar(() -> puerto.listarCuentasPorCliente(cedula, token));
    }

    @Override
    public RespuestaCuenta consultarCuenta(String cuenta, String token) {
        return llamar(() -> puerto.consultarCuenta(cuenta, token));
    }

    @Override
    public RespuestaMovimientos consultarMovimientos(String cuenta, String token) {
        return llamar(() -> puerto.consultarMovimientos(cuenta, token));
    }

    @Override
    public RespuestaMovimiento realizarDeposito(String cuenta, BigDecimal monto, String token) {
        return llamar(() -> puerto.realizarDeposito(cuenta, monto, token));
    }

    @Override
    public RespuestaMovimiento realizarRetiro(String cuenta, BigDecimal monto, String token) {
        return llamar(() -> puerto.realizarRetiro(cuenta, monto, token));
    }

    @Override
    public RespuestaTransferencia realizarTransferencia(String cuentaOrigen, String cuentaDestino,
            BigDecimal monto, String token) {
        return llamar(() -> puerto.realizarTransferencia(cuentaOrigen, cuentaDestino, monto, token));
    }

    @Override
    public RespuestaCostos consultarCostosMantenimiento(String cuenta, String token) {
        return llamar(() -> puerto.consultarCostosMantenimiento(cuenta, token));
    }

    @Override
    public RespuestaCuentas listarCuentas(String token) {
        return llamar(() -> puerto.listarCuentas(token));
    }

    @Override
    public RespuestaAgencias listarAgencias(String token) {
        return llamar(() -> puerto.listarAgencias(token));
    }

    @Override
    public RespuestaComercioQr consultarComercioQr(String contenidoQr, String token) {
        return llamar(() -> puerto.consultarComercioQr(contenidoQr, token));
    }

    @Override
    public RespuestaPagoQr pagarConQr(String contenidoQr, String cuentaOrigen, BigDecimal monto,
            String claveIdempotencia, String token) {
        return llamar(() -> puerto.pagarConQr(contenidoQr, cuentaOrigen, monto, claveIdempotencia, token));
    }

    /**
     * Ejecuta la llamada SOAP y traduce cualquier fallo de comunicación a una
     * sola excepción del cliente, para que el resto del programa no dependa
     * de las excepciones de JAX-WS.
     */
    private <R extends RespuestaBase> R llamar(Supplier<R> operacion) {
        R respuesta;
        try {
            respuesta = operacion.get();
        } catch (WebServiceException e) {
            throw new ExcepcionServicio("No se pudo comunicar con el servidor en " + url, e);
        }
        if (respuesta == null || respuesta.getEstado() == null || respuesta.getCodigo() == null) {
            throw new ExcepcionServicio(
                    "El servidor en " + url + " contestó algo que no es una respuesta del banco", null);
        }
        return respuesta;
    }
}
