package ec.edu.monster.web.util;

/**
 * Escape de texto para las páginas HTML y para las respuestas JSON de los
 * mashups. Evita que un dato de la base de datos se interprete como código.
 */
public final class Texto {

    private Texto() {
    }

    /**
     * @param texto texto a mostrar en HTML
     * @return el texto con los caracteres especiales de HTML escapados
     */
    public static String html(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /**
     * @param texto texto a incluir en JSON
     * @return el texto entre comillas, con los caracteres escapados según JSON;
     *         {@code null} si el texto es nulo
     */
    public static String json(String texto) {
        if (texto == null) {
            return "null";
        }
        StringBuilder salida = new StringBuilder("\"");
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"' -> salida.append("\\\"");
                case '\\' -> salida.append("\\\\");
                case '\n' -> salida.append("\\n");
                case '\r' -> salida.append("\\r");
                case '\t' -> salida.append("\\t");
                default -> {
                    if (c < 0x20) {
                        salida.append(String.format("\\u%04x", (int) c));
                    } else {
                        salida.append(c);
                    }
                }
            }
        }
        return salida.append('"').toString();
    }
}
