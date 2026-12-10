package ec.edu.monster.web.controlador;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.mashup.conversion.ServicioConversion;
import ec.edu.monster.web.mashup.conversion.ServicioConversion.Conversion;
import ec.edu.monster.web.modelo.CuentaDTO;
import ec.edu.monster.web.modelo.RespuestaCuenta;
import ec.edu.monster.web.modelo.SesionUsuario;

/**
 * Controlador de la conversión de saldos (mashup de conversión monetaria).
 *
 * <p>Lee el saldo de la cuenta desde el servidor SOAP y lo convierte con la
 * tasa de Frankfurter. La conversión es solo informativa: no modifica el saldo.
 */
public class ControladorConversion extends ControladorProtegido {

    private final ServicioConversion conversion;

    /**
     * @param cliente    cliente del servicio, obligatorio
     * @param sesion     sesión local del usuario, obligatoria
     * @param conversion servicio que calcula la conversión, obligatorio
     */
    public ControladorConversion(IClienteEUREKABANK cliente, SesionUsuario sesion,
            ServicioConversion conversion) {
        super(cliente, sesion);
        this.conversion = conversion;
    }

    /**
     * Consulta el saldo de la cuenta y lo convierte a la moneda elegida.
     *
     * @param cuenta       código de la cuenta
     * @param monedaOrigen moneda en la que se consideran los saldos del banco
     * @param monedaDestino moneda en la que se quiere ver el equivalente
     * @return el resultado con la cuenta y la conversión, o el error del servidor
     */
    public Resultado convertirSaldo(String cuenta, String monedaOrigen, String monedaDestino) {
        if (!haySesionActiva()) {
            return new Resultado(exigirSesion(new RespuestaCuenta()), null);
        }
        if (cuenta == null || cuenta.isBlank()) {
            return new Resultado(exigirDato(new RespuestaCuenta()), null);
        }
        RespuestaCuenta sobre = revisarSesion(cliente.consultarCuenta(cuenta.trim(), obtenerToken()));
        if (!"OK".equals(sobre.getEstado()) || sobre.getCuenta() == null) {
            return new Resultado(sobre, null);
        }
        CuentaDTO datos = sobre.getCuenta();
        Conversion resultado = conversion.convertir(datos.getSaldo(), monedaOrigen, monedaDestino);
        return new Resultado(sobre, resultado);
    }

    /**
     * @param sobre      respuesta del servidor con la cuenta
     * @param conversion conversión calculada, {@code null} si el servidor no respondió OK
     */
    public record Resultado(RespuestaCuenta sobre, Conversion conversion) {
    }
}
