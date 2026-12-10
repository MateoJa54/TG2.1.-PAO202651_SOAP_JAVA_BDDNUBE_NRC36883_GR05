package ec.edu.monster.web.mashup.conversion;

/**
 * Fuente de tasas de cambio. Separa la conversión del servicio externo, para
 * poder probarla con un proveedor falso.
 */
public interface ProveedorTasas {

    /**
     * @param origen  código ISO 4217 de la moneda de origen
     * @param destino código ISO 4217 de la moneda de destino
     * @return la tasa vigente
     * @throws TasaNoDisponibleException si el servicio externo no respondió una tasa válida
     */
    TasaCambio obtenerTasa(String origen, String destino);
}
