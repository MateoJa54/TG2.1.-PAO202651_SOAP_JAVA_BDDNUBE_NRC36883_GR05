package ec.edu.monster.web.mashup.conversion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FrankfurterProviderTest {

    private static final String CUERPO =
            "{\"date\":\"2026-12-07\",\"base\":\"USD\",\"quote\":\"PEN\",\"rate\":3.7512}";

    @Test
    void leeLaTasaYLaFechaDeLaRespuesta() {
        TasaCambio tasa = FrankfurterProvider.leer("USD", "PEN", CUERPO);
        assertEquals(new BigDecimal("3.7512"), tasa.tasa());
        assertEquals(LocalDate.of(2026, 12, 7), tasa.fecha());
        assertEquals("USD", tasa.origen());
        assertEquals("PEN", tasa.destino());
    }

    @Test
    void rechazaUnaRespuestaSinTasa() {
        assertThrows(TasaNoDisponibleException.class,
                () -> FrankfurterProvider.leer("USD", "PEN", "{\"date\":\"2026-12-07\"}"));
    }

    @Test
    void rechazaUnaTasaCero() {
        assertThrows(TasaNoDisponibleException.class,
                () -> FrankfurterProvider.leer("USD", "PEN", "{\"date\":\"2026-12-07\",\"rate\":0}"));
    }

    @Test
    void lamismaMonedaDaTasaUnoSinLlamarAlServicio() {
        FrankfurterProvider proveedor = new FrankfurterProvider("http://no-usar.invalid/", HttpClient.newHttpClient());
        TasaCambio tasa = proveedor.obtenerTasa("PEN", "pen");
        assertEquals(BigDecimal.ONE, tasa.tasa());
    }

    @Test
    void rechazaUnCodigoDeMonedaInvalido() {
        FrankfurterProvider proveedor = new FrankfurterProvider("http://no-usar.invalid/", HttpClient.newHttpClient());
        assertThrows(IllegalArgumentException.class, () -> proveedor.obtenerTasa("US1", "PEN"));
    }
}
