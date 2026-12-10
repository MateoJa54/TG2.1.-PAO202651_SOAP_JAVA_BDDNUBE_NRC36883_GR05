package ec.edu.monster.web.util;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Fallo de comunicación con el servicio SOAP.
 *
 * <p>El cliente convierte cualquier error de JAX-WS en esta excepción, con el
 * código y el mensaje literal de {@code SER-001} del catálogo congelado. Así
 * el resto del programa no depende de las excepciones de JAX-WS.
 *
 * <p>Lo que la persona ve es solo {@code [SER-001] El servicio no está
 * disponible en este momento}: la dirección del servidor y la causa técnica
 * quedan en {@link #getDetalle()} y se registran, nunca se muestran.
 */
public class ExcepcionServicio extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Código del catálogo congelado para el servicio no disponible. */
    public static final String CODIGO = "SER-001";

    /** Mensaje literal del catálogo congelado para el servicio no disponible. */
    public static final String MENSAJE = "El servicio no está disponible en este momento";

    /** Registro donde se anota el detalle técnico del fallo. */
    private static final Logger REGISTRO = Logger.getLogger(ExcepcionServicio.class.getName());

    /** Detalle técnico de lo que pasó, para el diagnóstico. */
    private final String detalle;

    /**
     * @param detalle explicación de lo ocurrido, por ejemplo la dirección
     * @param causa    excepción original de JAX-WS
     */
    public ExcepcionServicio(String detalle, Throwable causa) {
        super("[" + CODIGO + "] " + MENSAJE, causa);
        this.detalle = detalle;
        REGISTRO.log(Level.WARNING, "El servicio no está disponible: {0}", detalle);
    }

    /**
     * @return el código del catálogo congelado
     */
    public String getCodigo() {
        return CODIGO;
    }

    /**
     * @return el detalle técnico del fallo, que nunca se muestra en la página
     */
    public String getDetalle() {
        return detalle;
    }
}
