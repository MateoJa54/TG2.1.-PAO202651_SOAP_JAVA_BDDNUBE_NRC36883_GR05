package ec.edu.monster.web.mashup.conversion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ServicioConversionTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 7);

    private static ProveedorTasas proveedorCon(String tasa) {
        return (origen, destino) -> new TasaCambio(origen, destino, new BigDecimal(tasa), HOY);
    }

    @Test
    void multiplicaElSaldoPorLaTasaYRedondeaADosDecimales() {
        ServicioConversion servicio = new ServicioConversion(proveedorCon("3.7512"));
        ServicioConversion.Conversion resultado = servicio.convertir(new BigDecimal("100.00"), "USD", "PEN");
        assertEquals(new BigDecimal("375.12"), resultado.equivalente());
        assertEquals(new BigDecimal("100.00"), resultado.saldo());
        assertEquals(HOY, resultado.tasa().fecha());
    }

    @Test
    void redondeaHaciaArribaDesdeLaMitad() {
        ServicioConversion servicio = new ServicioConversion(proveedorCon("0.5"));
        ServicioConversion.Conversion resultado = servicio.convertir(new BigDecimal("1.01"), "USD", "EUR");
        assertEquals(new BigDecimal("0.51"), resultado.equivalente());
    }

    @Test
    void rechazaUnSaldoNegativo() {
        ServicioConversion servicio = new ServicioConversion(proveedorCon("1"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.convertir(new BigDecimal("-1"), "USD", "PEN"));
    }

    @Test
    void dejaPasarElFalloDelProveedor() {
        ProveedorTasas caido = (origen, destino) -> {
            throw new TasaNoDisponibleException("sin tasa");
        };
        ServicioConversion servicio = new ServicioConversion(caido);
        assertThrows(TasaNoDisponibleException.class,
                () -> servicio.convertir(new BigDecimal("10"), "USD", "PEN"));
    }
}
