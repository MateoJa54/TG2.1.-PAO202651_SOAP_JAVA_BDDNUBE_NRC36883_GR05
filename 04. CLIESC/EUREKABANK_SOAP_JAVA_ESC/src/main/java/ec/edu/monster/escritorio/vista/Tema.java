package ec.edu.monster.escritorio.vista;

import java.awt.Color;
import java.awt.Font;

/**
 * Paleta, tipografía y medidas de la interfaz del cliente de escritorio.
 *
 * <p>Los colores son los mismos que usa la web del banco
 * ({@code 04. CLIWEB/src/main/webapp/css/app.css}): un solo acento, un fondo
 * claro, un texto oscuro y un color de error. Contraste WCAG AA en textos
 * sobre fondo y sobre acento.
 */
public final class Tema {

    /** Fondo de la aplicación: {@code #F3F7FB}. */
    public static final Color FONDO = new Color(0xF3, 0xF7, 0xFB);

    /** Color principal del texto: {@code #1F3142}. */
    public static final Color TEXTO = new Color(0x1F, 0x31, 0x42);

    /** Color de acento para botones y enlaces: {@code #2563EB}. */
    public static final Color ACENTO = new Color(0x25, 0x63, 0xEB);

    /** Color de la cabecera y de los títulos: {@code #133049}. */
    public static final Color NAVY = new Color(0x13, 0x30, 0x49);

    /** Color de los mensajes de error: {@code #B8313A}. */
    public static final Color ERROR = new Color(0xB8, 0x31, 0x3A);

    /** Color de las tarjetas y de los campos de texto. */
    public static final Color SUPERFICIE = Color.WHITE;

    /** Color de los bordes de los campos y de las tarjetas. */
    public static final Color BORDE = new Color(0xD5, 0xDF, 0xEA);

    /** Color de los textos secundarios: etiquetas y ayudas. */
    public static final Color TEXTO_SUAVE = new Color(0x5B, 0x6B, 0x7B);

    /** Radio de las esquinas, en píxeles: el mismo de la web. */
    public static final int RADIO = 12;

    /** Familia tipográfica de la interfaz. */
    public static final String FUENTE = "SansSerif";

    /** Tamaño de los títulos de la aplicación. */
    public static final int TAMANO_TITULO = 22;

    /** Tamaño del texto normal. */
    public static final int TAMANO_TEXTO = 14;

    private Tema() {
    }

    /**
     * @param tamano tamaño de la fuente
     * @return una fuente de la familia de la interfaz
     */
    public static Font fuente(int tamano) {
        return new Font(FUENTE, Font.PLAIN, tamano);
    }

    /**
     * @param tamano tamaño de la fuente
     * @return una fuente de la familia de la interfaz, en negrita
     */
    public static Font fuenteNegrita(int tamano) {
        return new Font(FUENTE, Font.BOLD, tamano);
    }
}
