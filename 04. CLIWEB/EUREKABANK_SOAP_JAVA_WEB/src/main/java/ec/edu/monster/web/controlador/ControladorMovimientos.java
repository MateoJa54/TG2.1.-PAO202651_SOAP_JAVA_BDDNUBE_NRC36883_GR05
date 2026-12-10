package ec.edu.monster.web.controlador;

import ec.edu.monster.web.cliente.IClienteEUREKABANK;
import ec.edu.monster.web.modelo.RespuestaMovimiento;
import ec.edu.monster.web.modelo.RespuestaMovimientos;
import ec.edu.monster.web.modelo.RespuestaTransferencia;
import ec.edu.monster.web.modelo.SesionUsuario;
import java.math.BigDecimal;

/**
 * Controlador de los movimientos de las cuentas (CU-04 a CU-07).
 *
 * <p>El saldo, el costo por movimiento y el ITF los calcula el servidor; el
 * cliente solo envía la operación y muestra lo que le devuelven.
 *
 * <p>El cliente no reimplementa las reglas del banco: el monto y las cuentas
 * van al servidor tal como los escribió la persona y es el servidor quien
 * decide si son válidos (MON-001, CTA-003, SAL-001). El controlador solo
 * revisa que los datos de la operación existan.
 */
public class ControladorMovimientos extends ControladorProtegido {

    /**
     * @param cliente cliente del servicio, obligatorio
     * @param sesion  sesión local del usuario, obligatoria
     */
    public ControladorMovimientos(IClienteEUREKABANK cliente, SesionUsuario sesion) {
        super(cliente, sesion);
    }

    /**
     * Consulta los movimientos de una cuenta.
     *
     * @param cuenta código de la cuenta
     * @return el sobre del servidor
     */
    public RespuestaMovimientos consultarMovimientos(String cuenta) {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaMovimientos());
        }
        if (cuenta == null || cuenta.isBlank()) {
            return exigirDato(new RespuestaMovimientos());
        }
        return revisarSesion(cliente.consultarMovimientos(cuenta, obtenerToken()));
    }

    /**
     * Realiza un depósito.
     *
     * @param cuenta código de la cuenta
     * @param monto  importe del depósito
     * @return el sobre del servidor
     */
    public RespuestaMovimiento depositar(String cuenta, BigDecimal monto) {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaMovimiento());
        }
        if (cuenta == null || cuenta.isBlank() || monto == null) {
            return exigirDato(new RespuestaMovimiento());
        }
        return revisarSesion(cliente.realizarDeposito(cuenta, monto, obtenerToken()));
    }

    /**
     * Realiza un retiro.
     *
     * @param cuenta código de la cuenta
     * @param monto  importe del retiro
     * @return el sobre del servidor
     */
    public RespuestaMovimiento retirar(String cuenta, BigDecimal monto) {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaMovimiento());
        }
        if (cuenta == null || cuenta.isBlank() || monto == null) {
            return exigirDato(new RespuestaMovimiento());
        }
        return revisarSesion(cliente.realizarRetiro(cuenta, monto, obtenerToken()));
    }

    /**
     * Realiza una transferencia entre dos cuentas.
     *
     * @param cuentaOrigen  cuenta de la que sale el monto
     * @param cuentaDestino cuenta que recibe el monto
     * @param monto         importe de la transferencia
     * @return el sobre del servidor
     */
    public RespuestaTransferencia transferir(String cuentaOrigen, String cuentaDestino,
            BigDecimal monto) {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaTransferencia());
        }
        if (cuentaOrigen == null || cuentaOrigen.isBlank()
                || cuentaDestino == null || cuentaDestino.isBlank() || monto == null) {
            return exigirDato(new RespuestaTransferencia());
        }
        return revisarSesion(
                cliente.realizarTransferencia(cuentaOrigen, cuentaDestino, monto, obtenerToken()));
    }
}
