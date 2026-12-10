package ec.edu.monster.escritorio.controlador;

import ec.edu.monster.escritorio.cliente.IClienteEUREKABANK;
import ec.edu.monster.escritorio.modelo.RespuestaBase;
import ec.edu.monster.escritorio.modelo.RespuestaMovimiento;
import ec.edu.monster.escritorio.modelo.RespuestaMovimientos;
import ec.edu.monster.escritorio.modelo.RespuestaTransferencia;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import java.math.BigDecimal;

/**
 * Controlador de los movimientos de las cuentas (CU-04 a CU-07).
 *
 * <p>El saldo, el costo por movimiento y el ITF los calcula el servidor; el
 * cliente solo envía la operación y muestra lo que le devuelven.
 *
 * <p>Las reglas de monto y de cuentas (MON-001, CTA-003) las decide el servidor.
 * El controlador solo revisa que los datos existan y envía el monto tal como
 * lo escribió el usuario, para que el servidor lo rechace si no cumple.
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
        if (cuenta == null || cuenta.isBlank()) {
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
        if (cuenta == null || cuenta.isBlank()) {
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
                || cuentaDestino == null || cuentaDestino.isBlank()) {
            return exigirDato(new RespuestaTransferencia());
        }
        return revisarSesion(
                cliente.realizarTransferencia(cuentaOrigen, cuentaDestino, monto, obtenerToken()));
    }
}
