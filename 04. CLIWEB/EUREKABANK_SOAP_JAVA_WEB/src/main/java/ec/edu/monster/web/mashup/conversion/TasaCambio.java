package ec.edu.monster.web.mashup.conversion;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tasa de cambio obtenida de un servicio externo.
 *
 * @param origen  código ISO 4217 de la moneda de origen, por ejemplo {@code USD}
 * @param destino código ISO 4217 de la moneda de destino, por ejemplo {@code PEN}
 * @param tasa    unidades de destino por una unidad de origen, mayor que cero
 * @param fecha   fecha a la que corresponde la tasa
 */
public record TasaCambio(String origen, String destino, BigDecimal tasa, LocalDate fecha) {
}
