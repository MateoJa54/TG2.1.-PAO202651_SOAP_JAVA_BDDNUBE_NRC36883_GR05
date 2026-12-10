package ec.edu.monster.escritorio.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.escritorio.util.Formato;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del formato de presentación de importes y textos.
 */
class FormatoTest {

    @Test
    @DisplayName("Un importe nulo se muestra como cero")
    void importeNulo() {
        assertEquals("0.00", Formato.monto(null));
    }

    @Test
    @DisplayName("Un importe cero se muestra con dos decimales")
    void importeCero() {
        assertEquals("0.00", Formato.monto(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Un importe negativo conserva el signo")
    void importeNegativo() {
        assertEquals("-45.50", Formato.monto(new BigDecimal("-45.50")));
    }

    @Test
    @DisplayName("Un importe con más de dos decimales se redondea con HALF_UP")
    void importeConMasDecimales() {
        assertEquals("10.56", Formato.monto(new BigDecimal("10.555")));
        assertEquals("10.55", Formato.monto(new BigDecimal("10.554")));
    }

    @Test
    @DisplayName("Un importe con un decimal se completa con ceros")
    void importeConUnDecimal() {
        assertEquals("10.50", Formato.monto(new BigDecimal("10.5")));
    }

    @Test
    @DisplayName("Un entero nulo se muestra como cero")
    void enteroNulo() {
        assertEquals("0", Formato.entero(null));
    }

    @Test
    @DisplayName("Un entero se muestra sin decimales")
    void entero() {
        assertEquals("15", Formato.entero(15));
        assertEquals("0", Formato.entero(0));
    }

    @Test
    @DisplayName("Un texto nulo se muestra vacío")
    void textoNulo() {
        assertEquals("", Formato.texto(null));
    }

    @Test
    @DisplayName("Un texto se muestra tal cual")
    void texto() {
        assertEquals("Cliente de Prueba", Formato.texto("Cliente de Prueba"));
    }

    @Test
    @DisplayName("El resultado se muestra con el código y el mensaje")
    void resultado() {
        assertEquals("[AUTH-001] El usuario o la contraseña son incorrectos",
                Formato.resultado("AUTH-001", "El usuario o la contraseña son incorrectos"));
    }

    @Test
    @DisplayName("El resultado con un código o un mensaje nulo no rompe")
    void resultadoConNulos() {
        assertEquals("[] ", Formato.resultado(null, null));
        assertEquals("[AUTH-001] ", Formato.resultado("AUTH-001", null));
        assertEquals("[] mensaje", Formato.resultado(null, "mensaje"));
    }

    @Test
    @DisplayName("La escala de los importes es de dos decimales")
    void laEscalaEsDeDosDecimales() {
        assertEquals(2, Formato.ESCALA);
        assertTrue(Formato.monto(new BigDecimal("1")).endsWith("00"));
    }
}
