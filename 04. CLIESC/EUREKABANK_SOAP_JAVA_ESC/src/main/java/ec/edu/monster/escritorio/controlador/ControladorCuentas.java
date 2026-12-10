package ec.edu.monster.escritorio.controlador;

import ec.edu.monster.escritorio.cliente.IClienteEUREKABANK;
import ec.edu.monster.escritorio.modelo.RespuestaCuentas;
import ec.edu.monster.escritorio.modelo.RespuestaCuenta;
import ec.edu.monster.escritorio.modelo.SesionUsuario;

/**
 * Controlador de las consultas de cuentas (CU-03).
 *
 * <p>No decide nada sobre el negocio: el servidor es quien dice qué cuentas
 * existen y en qué estado están. Antes de preguntar, revisa que el dato que
 * pidió esté completo (regla DAT-001 del contrato).
 */
public class ControladorCuentas extends ControladorProtegido {

    /**
     * @param cliente cliente del servicio, obligatorio
     * @param sesion  sesión local del usuario, obligatoria
     */
    public ControladorCuentas(IClienteEUREKABANK cliente, SesionUsuario sesion) {
        super(cliente, sesion);
    }

    /**
     * Lista las cuentas de un cliente.
     *
     * @param cedula cédula del cliente
     * @return el sobre del servidor
     */
    public RespuestaCuentas listarCuentas(String cedula) {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaCuentas());
        }
        if (cedula == null || cedula.isBlank()) {
            return exigirDato(new RespuestaCuentas());
        }
        return revisarSesion(cliente.listarCuentasPorCliente(cedula, obtenerToken()));
    }

    /**
     * Consulta una cuenta por su código.
     *
     * @param cuenta código de la cuenta
     * @return el sobre del servidor
     */
    public RespuestaCuenta consultarCuenta(String cuenta) {
        if (!haySesionActiva()) {
            return exigirSesion(new RespuestaCuenta());
        }
        if (cuenta == null || cuenta.isBlank()) {
            return exigirDato(new RespuestaCuenta());
        }
        return revisarSesion(cliente.consultarCuenta(cuenta, obtenerToken()));
    }
}
