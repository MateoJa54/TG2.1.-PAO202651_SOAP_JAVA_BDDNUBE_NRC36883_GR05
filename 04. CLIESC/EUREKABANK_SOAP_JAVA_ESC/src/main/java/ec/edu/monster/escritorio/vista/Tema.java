package ec.edu.monster.escritorio.vista;

import java.awt.Color;
import java.awt.Font;

/**
 * Paleta y tipografia de EurekaBank (cliente escritorio).
 * Estilo CLIMOV/BanQuito: navy/teal/canvas/card (alineado con CLIWEB).
 */
public final class Tema {

    /** Fondo tipo canvas (CLIMOV surface_canvas). */
    public static final Color FONDO = new Color(0xF6, 0xF8, 0xFB);

    /** Color principal del texto. */
    public static final Color TEXTO = new Color(0x22, 0x30, 0x3F);

    /** Acento primario teal. */
    public static final Color ACENTO = new Color(0x00, 0x7D, 0x70);

    /** Navy (titulos, encabezados). */
    public static final Color NAVY = new Color(0x11, 0x30, 0x4E);

    /** Navy oscuro (detalles). */
    public static final Color NAVY_OSCURO = new Color(0x0C, 0x25, 0x3F);

    /** Mensajes de error. */
    public static final Color ERROR = new Color(0xAE, 0x36, 0x36);

    /** Superficies (paneles/campos). */
    public static final Color SUPERFICIE = new Color(0xFF, 0xFF, 0xFF);

    /** Bordes suaves. */
    public static final Color BORDE = new Color(0xDE, 0xE5, 0xEC);

    /** Textos secundarios. */
    public static final Color TEXTO_SUAVE = new Color(0x67, 0x75, 0x84);

    /** Acento secundario (suave). */
    public static final Color ACENTO_2 = new Color(0xE5, 0xF3, 0xF0);

    /** Radio referencial. */
    public static final int RADIO = 12;

    /** Tipografia principal. */
    public static final String FUENTE = "Segoe UI";

    /** Tipografia de titulos (sans). */
    public static final String FUENTE_TITULO = "Segoe UI";

    /** Tamano de titulos. */
    public static final int TAMANO_TITULO = 24;

    /** Tamano de texto normal. */
    public static final int TAMANO_TEXTO = 14;

    private Tema() {
    }

    public static Font fuente(int tamano) {
        return new Font(FUENTE, Font.PLAIN, tamano);
    }

    public static Font fuenteNegrita(int tamano) {
        return new Font(FUENTE, Font.BOLD, tamano);
    }

    public static Font fuenteTitulo(int tamano) {
        return new Font(FUENTE_TITULO, Font.BOLD, tamano);
    }
}