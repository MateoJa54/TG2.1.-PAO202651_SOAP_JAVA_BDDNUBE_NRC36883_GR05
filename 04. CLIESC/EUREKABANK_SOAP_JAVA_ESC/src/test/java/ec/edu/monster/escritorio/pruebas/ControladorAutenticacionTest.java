package ec.edu.monster.escritorio.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.escritorio.controlador.ControladorAutenticacion;
import ec.edu.monster.escritorio.modelo.RespuestaAutenticacion;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del inicio y el cierre de sesión (CU-01).
 */
class ControladorAutenticacionTest {

    private ClienteFalso cliente;
    private SesionUsuario sesion;
    private ControladorAutenticacion controlador;

    @BeforeEach
    void preparar() {
        cliente = new ClienteFalso();
        sesion = new SesionUsuario();
        controlador = new ControladorAutenticacion(cliente, sesion);
    }

    @Test
    @DisplayName("Un usuario vacío no llama al servidor y devuelve DAT-001")
    void usuarioVacioNoLlamaAlServidor() {
        RespuestaAutenticacion respuesta = controlador.autenticar("", ClienteFalso.CLAVE);

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("DAT-001", respuesta.getCodigo());
        assertEquals("Los datos de la petición están incompletos o son incorrectos",
                respuesta.getMensaje());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("Una clave vacía no llama al servidor y devuelve DAT-001")
    void claveVaciaNoLlamaAlServidor() {
        RespuestaAutenticacion respuesta = controlador.autenticar(ClienteFalso.USUARIO, "");

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("DAT-001", respuesta.getCodigo());
        assertEquals("Los datos de la petición están incompletos o son incorrectos",
                respuesta.getMensaje());
        assertFalse(cliente.recibioLlamadas());
    }

    @Test
    @DisplayName("AUTH-001 se propaga con su mensaje literal")
    void auth001SePropaga() {
        cliente.respuestaAutenticacion = ClienteFalso.error(new RespuestaAutenticacion(), "AUTH-001",
                "El usuario o la contraseña son incorrectos");

        RespuestaAutenticacion respuesta = controlador.autenticar(ClienteFalso.USUARIO,
                ClienteFalso.CLAVE);

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("AUTH-001", respuesta.getCodigo());
        assertEquals("El usuario o la contraseña son incorrectos", respuesta.getMensaje());
        assertEquals(1, cliente.cantidadDeLlamadas());
    }

    @Test
    @DisplayName("AUTH-002 se propaga con su mensaje literal")
    void auth002SePropaga() {
        cliente.respuestaAutenticacion = ClienteFalso.error(new RespuestaAutenticacion(), "AUTH-002",
                "El usuario se encuentra inactivo");

        RespuestaAutenticacion respuesta = controlador.autenticar(ClienteFalso.USUARIO,
                ClienteFalso.CLAVE);

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("AUTH-002", respuesta.getCodigo());
        assertEquals("El usuario se encuentra inactivo", respuesta.getMensaje());
    }

    @Test
    @DisplayName("Un login exitoso guarda la sesión")
    void loginExitosoGuardaLaSesion() {
        RespuestaAutenticacion respuesta = controlador.autenticar(ClienteFalso.USUARIO,
                ClienteFalso.CLAVE);

        assertEquals("OK", respuesta.getEstado());
        assertEquals(ClienteFalso.TOKEN, sesion.getToken());
        assertEquals("0001", sesion.getEmpleado());
        assertEquals("Carlos Romero", sesion.getNombreEmpleado());
        assertEquals(ClienteFalso.EXPIRACION_FUTURA, sesion.getExpiracion());
        assertEquals("Consultas", sesion.getRol());
        assertTrue(controlador.haySesionActiva());
    }

    @Test
    @DisplayName("La clave viaja como hash SHA-256, no en claro")
    void laClaveViajaHasheada() {
        controlador.autenticar(ClienteFalso.USUARIO, ClienteFalso.CLAVE);

        assertEquals("autenticar(" + ClienteFalso.USUARIO + "," + ClienteFalso.HASH_CLAVE + ")",
                cliente.llamadas.get(0));
    }

    @Test
    @DisplayName("Tras cerrar sesión ya no hay sesión activa")
    void trasCerrarSesionNoHaySesionActiva() {
        controlador.autenticar(ClienteFalso.USUARIO, ClienteFalso.CLAVE);
        assertTrue(controlador.haySesionActiva());

        controlador.cerrarSesion();

        assertFalse(controlador.haySesionActiva());
        assertNull(sesion.getToken());
        assertNull(sesion.getNombreEmpleado());
    }
}
