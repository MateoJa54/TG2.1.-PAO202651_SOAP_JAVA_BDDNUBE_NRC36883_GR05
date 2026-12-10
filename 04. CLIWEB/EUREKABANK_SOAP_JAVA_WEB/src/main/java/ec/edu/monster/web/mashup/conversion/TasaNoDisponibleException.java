package ec.edu.monster.web.mashup.conversion;

/**
 * Se lanza cuando el servicio externo de tasas no respondió una tasa válida,
 * por fallo de red, tiempo agotado o respuesta mal formada.
 */
public class TasaNoDisponibleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje descripción del fallo, en español
     */
    public TasaNoDisponibleException(String mensaje) {
        super(mensaje);
    }

    /**
     * @param mensaje descripción del fallo, en español
     * @param causa   excepción original
     */
    public TasaNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
