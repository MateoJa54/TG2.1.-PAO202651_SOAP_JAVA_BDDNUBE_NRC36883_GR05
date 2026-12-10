package ec.edu.monster.servicio;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Consulta Frankfurter y convierte saldos con aritmética decimal. */
public final class FrankfurterService {
    private static final String API = "https://api.frankfurter.dev/v2/rate/";
    private static final Pattern RATE = Pattern.compile("\"rate\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern DATE = Pattern.compile("\"date\"\\s*:\\s*\"(\\d{4}-\\d{2}-\\d{2})\"");
    private static final ConcurrentHashMap<String, CachedRate> CACHE = new ConcurrentHashMap<>();

    public Conversion convert(BigDecimal amount, String source, String target) throws Exception {
        if (amount == null || amount.signum() < 0) throw new IllegalArgumentException("El saldo no puede ser negativo.");
        String from = code(source), to = code(target);
        Rate rate = from.equals(to) ? new Rate(BigDecimal.ONE, "mismo día") : rate(from, to);
        return new Conversion(amount.setScale(2, RoundingMode.HALF_UP), rate.value,
                amount.multiply(rate.value).setScale(2, RoundingMode.HALF_UP), from, to, rate.date);
    }

    private Rate rate(String source, String target) throws Exception {
        String key = source + ":" + target;
        CachedRate cached = CACHE.get(key);
        if (cached != null && cached.expiry.isAfter(Instant.now())) return cached.rate;
        HttpURLConnection connection = (HttpURLConnection) new URL(API + source.toLowerCase(Locale.ROOT)
                + "/" + target.toLowerCase(Locale.ROOT)).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setRequestProperty("Accept", "application/json");
        try {
            int status = connection.getResponseCode();
            if (status != 200) throw new IllegalStateException("Frankfurter respondió HTTP " + status + ".");
            String json;
            try (InputStream input = connection.getInputStream(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[2048];
                int count;
                while ((count = input.read(buffer)) != -1) bytes.write(buffer, 0, count);
                json = bytes.toString(StandardCharsets.UTF_8.name());
            }
            Matcher rate = RATE.matcher(json), date = DATE.matcher(json);
            if (!rate.find() || !date.find()) throw new IllegalStateException("Frankfurter devolvió una tasa incompleta.");
            Rate value = new Rate(new BigDecimal(rate.group(1)), date.group(1));
            if (value.value.signum() <= 0) throw new IllegalStateException("La tasa recibida no es válida.");
            CACHE.put(key, new CachedRate(value, Instant.now().plusSeconds(3600)));
            return value;
        } finally {
            connection.disconnect();
        }
    }

    private static String code(String value) {
        if (value == null || !value.trim().matches("(?i)[A-Z]{3}"))
            throw new IllegalArgumentException("Selecciona un código ISO de moneda válido.");
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private static final class Rate {
        final BigDecimal value;
        final String date;
        Rate(BigDecimal value, String date) { this.value = value; this.date = date; }
    }
    private static final class CachedRate {
        final Rate rate;
        final Instant expiry;
        CachedRate(Rate rate, Instant expiry) { this.rate = rate; this.expiry = expiry; }
    }
    public static final class Conversion {
        public final BigDecimal amount, rate, converted;
        public final String source, target, date;
        Conversion(BigDecimal amount, BigDecimal rate, BigDecimal converted, String source, String target, String date) {
            this.amount = amount; this.rate = rate; this.converted = converted;
            this.source = source; this.target = target; this.date = date;
        }
    }
}
