package ec.edu.monster.web.mashup.conversion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula el equivalente de un saldo en otra moneda, usando la tasa de un
 * {@link ProveedorTasas}.
 *
 * <p>Es solo informativo: no modifica ningún saldo del banco (restricción
 * académica del taller). El resultado se redondea a dos decimales con
 * HALF_UP, igual que los montos del servidor.
 */
public class ServicioConversion {

    private final ProveedorTasas proveedor;

    /**
     * @param proveedor fuente de las tasas, obligatoria
     */
    public ServicioConversion(ProveedorTasas proveedor) {
        this.proveedor = Objects.requireNonNull(proveedor, "El proveedor de tasas es obligatorio");
    }

    /**
     * @param saldo   saldo a convertir, mayor o igual que cero
     * @param origen  moneda del saldo
     * @param destino moneda en la que se quiere ver el saldo
     * @return la conversión con la tasa y la fecha usadas
     * @throws IllegalArgumentException si el saldo es negativo o una moneda no es válida
     * @throws TasaNoDisponibleException si no se pudo obtener la tasa
     */
    public Conversion convertir(BigDecimal saldo, String origen, String destino) {
        if (saldo == null || saldo.signum() < 0) {
            throw new IllegalArgumentException("El saldo a convertir no puede ser negativo");
        }
        TasaCambio tasa = proveedor.obtenerTasa(origen, destino);
        BigDecimal equivalente = saldo.multiply(tasa.tasa()).setScale(2, RoundingMode.HALF_UP);
        return new Conversion(saldo.setScale(2, RoundingMode.HALF_UP), tasa, equivalente);
    }

    /**
     * Resultado de una conversión.
     *
     * @param saldo       saldo original, a dos decimales
     * @param tasa        tasa usada, con su fecha
     * @param equivalente saldo en la moneda de destino, a dos decimales
     */
    public record Conversion(BigDecimal saldo, TasaCambio tasa, BigDecimal equivalente) {
    }
}
