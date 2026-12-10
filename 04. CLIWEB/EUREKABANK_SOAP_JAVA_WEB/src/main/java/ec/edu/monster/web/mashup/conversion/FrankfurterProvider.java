package ec.edu.monster.web.mashup.conversion;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tasas de Frankfurter (api.frankfurter.dev, API v2), con tiempo de espera,
 * un reintento y caché de una hora por par de monedas.
 *
 * <p>Frankfurter no exige clave de API. La caché evita llamar al servicio en
 * cada recarga y respeta sus límites de uso.
 */
public class FrankfurterProvider implements ProveedorTasas {

    /** Dirección base de la API v2 de tasas de Frankfurter. */
    public static final String URL_POR_DEFECTO = "https://api.frankfurter.dev/v2/rate/";

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final Duration VIDA_CACHE = Duration.ofHours(1);
    private static final int INTENTOS = 2;
    private static final Pattern TASA = Pattern.compile("\"rate\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern FECHA = Pattern.compile("\"date\"\\s*:\\s*\"(\\d{4}-\\d{2}-\\d{2})\"");

    private final String url;
    private final HttpClient cliente;
    private final ConcurrentMap<String, EntradaCache> cache = new ConcurrentHashMap<>();

    /** Crea el proveedor con la dirección oficial de Frankfurter. */
    public FrankfurterProvider() {
        this(URL_POR_DEFECTO, HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
    }

    /**
     * @param url     dirección base de la API, terminada en {@code /}
     * @param cliente cliente HTTP ya configurado
     */
    public FrankfurterProvider(String url, HttpClient cliente) {
        this.url = url;
        this.cliente = cliente;
    }

    @Override
    public TasaCambio obtenerTasa(String origen, String destino) {
        String base = codigo(origen);
        String cotizada = codigo(destino);
        if (base.equals(cotizada)) {
            return new TasaCambio(base, cotizada, BigDecimal.ONE, LocalDate.now());
        }
        String clave = base + ":" + cotizada;
        EntradaCache guardada = cache.get(clave);
        if (guardada != null && guardada.expira().isAfter(Instant.now())) {
            return guardada.tasa();
        }
        TasaNoDisponibleException ultimo = null;
        for (int intento = 0; intento < INTENTOS; intento++) {
            try {
                TasaCambio tasa = solicitar(base, cotizada);
                cache.put(clave, new EntradaCache(tasa, Instant.now().plus(VIDA_CACHE)));
                return tasa;
            } catch (TasaNoDisponibleException e) {
                ultimo = e;
            }
        }
        throw ultimo;
    }

    private TasaCambio solicitar(String origen, String destino) {
        URI uri = URI.create(url + origen.toLowerCase(Locale.ROOT) + "/" + destino.toLowerCase(Locale.ROOT));
        HttpRequest peticion = HttpRequest.newBuilder(uri).timeout(TIMEOUT)
                .header("Accept", "application/json").GET().build();
        try {
            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() != 200) {
                throw new TasaNoDisponibleException("Frankfurter respondió con estado " + respuesta.statusCode());
            }
            return leer(origen, destino, respuesta.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TasaNoDisponibleException("Se interrumpió la consulta de tasas.", e);
        } catch (IOException | RuntimeException e) {
            if (e instanceof TasaNoDisponibleException t) {
                throw t;
            }
            throw new TasaNoDisponibleException("No fue posible consultar Frankfurter.", e);
        }
    }

    /**
     * Lee la tasa y la fecha de la respuesta JSON. Se usa una lectura por
     * expresión regular para no agregar una biblioteca JSON solo para dos
     * campos.
     *
     * @param origen  moneda de origen
     * @param destino moneda de destino
     * @param cuerpo  cuerpo JSON de la respuesta
     * @return la tasa leída
     */
    static TasaCambio leer(String origen, String destino, String cuerpo) {
        Matcher tasa = TASA.matcher(cuerpo == null ? "" : cuerpo);
        Matcher fecha = FECHA.matcher(cuerpo == null ? "" : cuerpo);
        if (!tasa.find() || !fecha.find()) {
            throw new TasaNoDisponibleException("La respuesta de Frankfurter no contiene tasa y fecha válidas.");
        }
        BigDecimal valor = new BigDecimal(tasa.group(1));
        if (valor.signum() <= 0) {
            throw new TasaNoDisponibleException("La tasa recibida no es válida.");
        }
        return new TasaCambio(origen, destino, valor, LocalDate.parse(fecha.group(1)));
    }

    private static String codigo(String valor) {
        if (valor == null || !valor.matches("(?i)[A-Z]{3}")) {
            throw new IllegalArgumentException("Selecciona un código de moneda válido.");
        }
        return valor.toUpperCase(Locale.ROOT);
    }

    private record EntradaCache(TasaCambio tasa, Instant expira) {
    }
}
