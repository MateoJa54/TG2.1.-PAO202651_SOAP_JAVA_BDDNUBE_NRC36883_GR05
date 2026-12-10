package ec.edu.monster.escritorio.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import ec.edu.monster.escritorio.controlador.ControladorCuentas;
import ec.edu.monster.escritorio.controlador.ControladorCostos;
import ec.edu.monster.escritorio.modelo.RespuestaCuentas;
import ec.edu.monster.escritorio.modelo.RespuestaCostos;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las consultas de cuentas y de la proyección de costos (CU-03 y
 * CU-08).
 */
class ControladorCuentasYCostosTest {

    private ClienteFalso cliente;
    private SesionUsuario sesion;
    private ControladorCuentas cuentas;
    private ControladorCostos costos;

    @BeforeEach
    void preparar() {
        cliente = new ClienteFalso();
        sesion = new SesionUsuario();
        sesion.setToken(ClienteFalso.TOKEN);
        cuentas = new ControladorCuentas(cliente, sesion);
        costos = new ControladorCostos(cliente, sesion);
    }

    @Test
    @DisplayName("Una cédula vacía devuelve DAT-001 sin llamar al servidor")
    void cedulaVaciaDevuelveDat001() {
        RespuestaCuentas respuesta = cuentas.listarCuentas("");

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("DAT-001", respuesta.getCodigo());
        assertEquals("Los datos de la petición están incompletos o son incorrectos",
                respuesta.getMensaje());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("Una cédula en blanco devuelve DAT-001 sin llamar al servidor")
    void cedulaEnBlancoDevuelveDat001() {
        RespuestaCuentas respuesta = cuentas.listarCuentas("   ");

        assertEquals("DAT-001", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("Una cuenta vacía en la proyección de costos devuelve DAT-001")
    void cuentaVaciaEnCostosDevuelveDat001() {
        RespuestaCostos respuesta = costos.consultarCostos("");

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("DAT-001", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("Una cédula válida llega al servidor")
    void cedulaValidaLlegaAlServidor() {
        RespuestaCuentas respuesta = cuentas.listarCuentas(ClienteFalso.CEDULA);

        assertEquals("OK", respuesta.getEstado());
        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("Una cuenta válida en la proyección de costos llega al servidor")
    void cuentaValidaEnCostosLlegaAlServidor() {
        RespuestaCostos respuesta = costos.consultarCostos(ClienteFalso.CUENTA);

        assertEquals("OK", respuesta.getEstado());
        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("Sin sesión, la consulta de cuentas devuelve AUTH-003")
    void sinSesionDevuelveAuth003() {
        ControladorCuentas sinToken = new ControladorCuentas(cliente, new SesionUsuario());

        RespuestaCuentas respuesta = sinToken.listarCuentas(ClienteFalso.CEDULA);

        assertEquals("AUTH-003", respuesta.getCodigo());
        assertFalse(cliente.recibioLlamadas());
    }
}
