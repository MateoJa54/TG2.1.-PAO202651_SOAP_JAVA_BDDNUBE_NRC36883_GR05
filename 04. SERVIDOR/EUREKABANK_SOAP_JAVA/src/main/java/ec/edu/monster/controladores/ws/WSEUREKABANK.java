package ec.edu.monster.controladores.ws;

import ec.edu.monster.modelos.RespuestaAgencias;
import ec.edu.monster.modelos.RespuestaAutenticacion;
import ec.edu.monster.modelos.RespuestaComercioQr;
import ec.edu.monster.modelos.RespuestaBase;
import ec.edu.monster.modelos.RespuestaCostos;
import ec.edu.monster.modelos.RespuestaCuenta;
import ec.edu.monster.modelos.RespuestaCuentas;
import ec.edu.monster.modelos.RespuestaMovimiento;
import ec.edu.monster.modelos.RespuestaMovimientos;
import ec.edu.monster.modelos.RespuestaPagoQr;
import ec.edu.monster.modelos.RespuestaTransferencia;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.math.BigDecimal;

/**
 * Contrato del servicio web SOAP {@code WSEUREKABANK}.
 *
 * <p>Estilo {@code document/literal/wrapped} sobre HTTP (SOAP 1.1). Los nombres
 * de las operaciones y de los parametros son los del XSD congelado y el token de
 * sesion va siempre en el ultimo parametro, salvo en {@code autenticar}, que lo
 * produce.
 *
 * <p>El {@code targetNamespace} va fijo: si se dejara por defecto saldria del
 * nombre del paquete y cualquier cambio de empaquetado romperia el contrato con
 * los cuatro clientes del banco.
 */
@WebService(
        name = "WSEUREKABANK",
        serviceName = "WSEUREKABANK",
        portName = "WSEUREKABANKPort",
        targetNamespace = "http://ws.monster.edu.ec/")
public interface WSEUREKABANK {

    /**
     * Operacion 1 (CU-01): autentica al empleado y devuelve el token de sesion.
     *
     * @param usuario usuario del empleado que inicia sesion
     * @param clave   clave del empleado que inicia sesion
     * @return sobre con el estado, el codigo, el mensaje y los datos de la sesion
     */
    @WebMethod(operationName = "autenticar")
    RespuestaAutenticacion autenticar(
            @WebParam(name = "usuario") String usuario,
            @WebParam(name = "clave") String clave);

    /**
     * Operacion 2 (CU-01): cierra la sesion abierta con el token recibido.
     *
     * @param token token de sesion que se cierra
     * @return sobre con el estado, el codigo y el mensaje
     */
    @WebMethod(operationName = "cerrarSesion")
    RespuestaBase cerrarSesion(
            @WebParam(name = "token") String token);

    /**
     * Operacion 3 (CU-03): lista las cuentas del cliente con la cedula indicada.
     *
     * @param cedula cedula del cliente cuyas cuentas se listan
     * @param token  token de sesion del empleado
     * @return sobre con los datos del cliente y sus cuentas
     */
    @WebMethod(operationName = "listarCuentasPorCliente")
    RespuestaCuentas listarCuentasPorCliente(
            @WebParam(name = "cedula") String cedula,
            @WebParam(name = "token") String token);

    /**
     * Operacion 4 (CU-03): consulta una cuenta por su codigo.
     *
     * @param cuenta codigo de la cuenta que se consulta
     * @param token  token de sesion del empleado
     * @return sobre con los datos completos de la cuenta
     */
    @WebMethod(operationName = "consultarCuenta")
    RespuestaCuenta consultarCuenta(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "token") String token);

    /**
     * Operacion 5 (CU-04): consulta los movimientos de una cuenta.
     *
     * @param cuenta codigo de la cuenta cuyos movimientos se consultan
     * @param token  token de sesion del empleado
     * @return sobre con la cuenta y la lista de movimientos
     */
    @WebMethod(operationName = "consultarMovimientos")
    RespuestaMovimientos consultarMovimientos(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "token") String token);

    /**
     * Operacion 6 (CU-05): realiza un deposito en la cuenta indicada.
     *
     * @param cuenta codigo de la cuenta que recibe el deposito
     * @param monto  monto del deposito
     * @param token  token de sesion del empleado
     * @return sobre con el movimiento, el saldo nuevo, el costo y el ITF aplicados
     */
    @WebMethod(operationName = "realizarDeposito")
    RespuestaMovimiento realizarDeposito(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "monto") BigDecimal monto,
            @WebParam(name = "token") String token);

    /**
     * Operacion 7 (CU-06): realiza un retiro de la cuenta indicada.
     *
     * @param cuenta codigo de la cuenta de la que se retira el monto
     * @param monto  monto del retiro
     * @param token  token de sesion del empleado
     * @return sobre con el movimiento, el saldo nuevo, el costo y el ITF aplicados
     */
    @WebMethod(operationName = "realizarRetiro")
    RespuestaMovimiento realizarRetiro(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "monto") BigDecimal monto,
            @WebParam(name = "token") String token);

    /**
     * Operacion 8 (CU-07): transfiere un monto entre dos cuentas del banco.
     *
     * @param cuentaOrigen  codigo de la cuenta de la que sale el monto
     * @param cuentaDestino codigo de la cuenta que recibe el monto
     * @param monto         monto de la transferencia
     * @param token         token de sesion del empleado
     * @return sobre con los numeros, los saldos y el ITF de la transferencia
     */
    @WebMethod(operationName = "realizarTransferencia")
    RespuestaTransferencia realizarTransferencia(
            @WebParam(name = "cuentaOrigen") String cuentaOrigen,
            @WebParam(name = "cuentaDestino") String cuentaDestino,
            @WebParam(name = "monto") BigDecimal monto,
            @WebParam(name = "token") String token);

    /**
     * Operacion 9 (CU-08): proyecta los costos de mantenimiento y el interes de
     * una cuenta.
     *
     * @param cuenta codigo de la cuenta cuyos costos se consultan
     * @param token  token de sesion del empleado
     * @return sobre con la proyeccion de costos de la cuenta
     */
    @WebMethod(operationName = "consultarCostosMantenimiento")
    RespuestaCostos consultarCostosMantenimiento(
            @WebParam(name = "cuenta") String cuenta,
            @WebParam(name = "token") String token);

    /**
     * Operacion 10 (CU-12, contrato v2.0): lista las agencias ACTIVAS con su ubicacion.
     *
     * @param token token de sesion
     * @return sobre con las agencias (latitud y longitud para el mapa)
     */
    @WebMethod(operationName = "listarAgencias")
    RespuestaAgencias listarAgencias(
            @WebParam(name = "token") String token);

    /**
     * Operacion 11 (CU-13, contrato v2.0): identifica al comercio de un codigo QR.
     *
     * @param contenidoQr contenido completo del QR, EUREKABANK|PAY|token
     * @param token       token de sesion
     * @return sobre con el nombre y la moneda del comercio
     */
    @WebMethod(operationName = "consultarComercioQr")
    RespuestaComercioQr consultarComercioQr(
            @WebParam(name = "contenidoQr") String contenidoQr,
            @WebParam(name = "token") String token);

    /**
     * Operacion 12 (CU-13, contrato v2.0): paga a un comercio con un codigo QR.
     *
     * @param contenidoQr       contenido completo del QR
     * @param cuentaOrigen      cuenta del cliente que paga
     * @param monto             importe a pagar
     * @param claveIdempotencia clave que evita cobrar dos veces (maximo 64 caracteres)
     * @param token             token de sesion
     * @return sobre con el pago y el saldo nuevo de la cuenta de origen
     */
    @WebMethod(operationName = "pagarConQr")
    RespuestaPagoQr pagarConQr(
            @WebParam(name = "contenidoQr") String contenidoQr,
            @WebParam(name = "cuentaOrigen") String cuentaOrigen,
            @WebParam(name = "monto") BigDecimal monto,
            @WebParam(name = "claveIdempotencia") String claveIdempotencia,
            @WebParam(name = "token") String token);

    /**
     * Operacion 13: lista todas las cuentas del banco (sin su clave).
     *
     * @param token token de sesion del empleado
     * @return sobre con las cuentas
     */
    @WebMethod(operationName = "listarCuentas")
    RespuestaCuentas listarCuentas(
            @WebParam(name = "token") String token);
}
