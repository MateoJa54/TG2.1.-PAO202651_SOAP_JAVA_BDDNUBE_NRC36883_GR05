package ec.edu.monster.escritorio.ws;

import ec.edu.monster.escritorio.modelo.RespuestaAutenticacion;
import ec.edu.monster.escritorio.modelo.RespuestaBase;
import ec.edu.monster.escritorio.modelo.RespuestaCostos;
import ec.edu.monster.escritorio.modelo.RespuestaCuenta;
import ec.edu.monster.escritorio.modelo.RespuestaCuentas;
import ec.edu.monster.escritorio.modelo.RespuestaMovimiento;
import ec.edu.monster.escritorio.modelo.RespuestaMovimientos;
import ec.edu.monster.escritorio.modelo.RespuestaTransferencia;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.math.BigDecimal;

/**
 * Contrato del servicio SOAP {@code WSEUREKABANK} visto desde el cliente.
 *
 * <p>Es una copia, escrita a mano, de lo que publica el WSDL del servidor
 * ({@code 04. SERVIDOR/contrato}): mismos nombres de operación, mismos nombres
 * de parámetro y mismo espacio de nombres. JAX-WS fabrica en tiempo de
 * ejecución un objeto que implementa esta interfaz y convierte cada llamada en
 * un mensaje SOAP.
 *
 * <p>Se escribe a mano, en lugar de generarla con {@code wsimport}, para que
 * el proyecto compile aunque el servidor esté apagado: el WSDL local vive en
 * {@code src/main/resources/wsdl} y no se descarga de la red.
 *
 * <p>Los nombres de los parámetros son los del XSD congelado y el token de
 * sesión va siempre en el último parámetro, salvo en {@code autenticar}, que lo
 * produce.
 */
@WebService(name = "WSEUREKABANK", targetNamespace = WS_EUREKABANK.ESPACIO_DE_NOMBRES)
public interface WS_EUREKABANK {

    /** Espacio de nombres del servicio, congelado en el contrato. */
    String ESPACIO_DE_NOMBRES = "http://ws.monster.edu.ec/";

    /**
     * Operación 1 (CU-01): autentica al empleado y devuelve el token de sesión.
     *
     * @param usuario usuario del empleado que inicia sesión
     * @param clave   hash SHA-256 hexadecimal de la clave del empleado
     * @return sobre con el estado, el código, el mensaje y los datos de la sesión
     */
    @WebMethod(operationName = "autenticar")
    RespuestaAutenticacion autenticar(
            @WebParam(name = "usuario") String usuario,
            @WebParam(name = "clave") String clave);

    /**
     * Operación 2 (CU-01): cierra la sesión abierta con el token recibido.
     *
     * @param token token de sesión que se cierra
     * @return sobre con el estado, el código y el mensaje
     */
    @WebMethod(operationName = "cerrarSesion")
    RespuestaBase cerrarSesion(
            @WebParam(name = "token") String token);

    /**
     * Operación 3 (CU-03): lista las cuentas del cliente con la cédula indicada.
     *
     * @param cedula cédula del cliente cuyas cuentas se listan
     * @param token  token de sesión del empleado
     * @return sobre con los datos del cliente y sus cuentas
     */
    @WebMethod(operationName = "listarCuentasPorCliente")
    RespuestaCuentas listarCuentasPorCliente(
            @WebParam(name = "cedula") String cedula,
            @WebParam(name = "token") String token);

    /**
     * Operación 4 (CU-03): consulta una cuenta por su código.
     *
     * @param cuenta código de la cuenta que se consulta
     * @param token  token de sesión del empleado
     * @return sobre con los datos completos de la cuenta
     */
    @WebMethod(operationName = "consultarCuenta")
    RespuestaCuenta consultarCuenta(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "token") String token);

    /**
     * Operación 5 (CU-04): consulta los movimientos de una cuenta.
     *
     * @param cuenta código de la cuenta cuyos movimientos se consultan
     * @param token  token de sesión del empleado
     * @return sobre con la cuenta y la lista de movimientos
     */
    @WebMethod(operationName = "consultarMovimientos")
    RespuestaMovimientos consultarMovimientos(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "token") String token);

    /**
     * Operación 6 (CU-05): realiza un depósito en la cuenta indicada.
     *
     * @param cuenta código de la cuenta que recibe el depósito
     * @param monto  monto del depósito
     * @param token  token de sesión del empleado
     * @return sobre con el movimiento, el saldo nuevo, el costo y el ITF aplicados
     */
    @WebMethod(operationName = "realizarDeposito")
    RespuestaMovimiento realizarDeposito(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "monto") BigDecimal monto,
            @WebParam(name = "token") String token);

    /**
     * Operación 7 (CU-06): realiza un retiro de la cuenta indicada.
     *
     * @param cuenta código de la cuenta de la que se retira el monto
     * @param monto  monto del retiro
     * @param token  token de sesión del empleado
     * @return sobre con el movimiento, el saldo nuevo, el costo y el ITF aplicados
     */
    @WebMethod(operationName = "realizarRetiro")
    RespuestaMovimiento realizarRetiro(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "monto") BigDecimal monto,
            @WebParam(name = "token") String token);

    /**
     * Operación 8 (CU-07): transfiere un monto entre dos cuentas del banco.
     *
     * @param cuentaOrigen  código de la cuenta de la que sale el monto
     * @param cuentaDestino código de la cuenta que recibe el monto
     * @param monto         monto de la transferencia
     * @param token         token de sesión del empleado
     * @return sobre con los números, los saldos y el ITF de la transferencia
     */
    @WebMethod(operationName = "realizarTransferencia")
    RespuestaTransferencia realizarTransferencia(
            @WebParam(name = "cuentaOrigen") String cuentaOrigen,
            @WebParam(name = "cuentaDestino") String cuentaDestino,
            @WebParam(name = "monto") BigDecimal monto,
            @WebParam(name = "token") String token);

    /**
     * Operación 9 (CU-08): proyecta los costos de mantenimiento y el interés de
     * una cuenta.
     *
     * @param cuenta código de la cuenta cuyos costos se consultan
     * @param token  token de sesión del empleado
     * @return sobre con la proyección de costos de la cuenta
     */
    @WebMethod(operationName = "consultarCostosMantenimiento")
    RespuestaCostos consultarCostosMantenimiento(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "token") String token);
}
