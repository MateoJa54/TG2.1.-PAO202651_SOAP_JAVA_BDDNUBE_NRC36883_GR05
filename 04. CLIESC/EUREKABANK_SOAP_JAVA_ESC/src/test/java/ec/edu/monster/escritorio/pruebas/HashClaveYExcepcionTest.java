package ec.edu.monster.escritorio.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.escritorio.controlador.ControladorCuentas;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import ec.edu.monster.escritorio.util.ExcepcionServicio;
import ec.edu.monster.escritorio.util.HashClave;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del hash SHA-256 de la clave (regla RB-13) y del error de servicio.
 */
class HashClaveYExcepcionTest {

    /** Hash de la contraseña de la semilla del contrato. */
    private static final String HASH_DE_CROMERO2026 =
            "891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4";

    @Test
    @DisplayName("El hash de Cromero2026 es el del contrato")
    void hashDeCromero2026() {
        assertEquals(HASH_DE_CROMERO2026, HashClave.sha256("Cromero2026"));
    }

    @Test
    @DisplayName("El hash tiene sesenta y cuatro caracteres en hexadecimal")
    void longitudDelHash() {
        String hash = HashClave.sha256("Cromero2026");

        assertEquals(HashClave.LONGITUD_HASH, hash.length());
        assertEquals(64, hash.length());
        assertTrue(hash.matches("[0-9a-f]{64}"));
    }

    @Test
    @DisplayName("Dos claves distintas dan hashes distintos")
    void clavesDistintasDanHashesDistintos() {
        assertFalse(HashClave.sha256("Cromero2026").equals(HashClave.sha256("Cromero2027")));
    }

    @Test
    @DisplayName("Un hash se reconoce como hash")
    void seReconoceUnHash() {
        assertTrue(HashClave.esHashSha256(HashClave.sha256("Cromero2026")));
        assertTrue(HashClave.esHashSha256(HASH_DE_CROMERO2026.toUpperCase()));
    }

    @Test
    @DisplayName("Una clave en claro no se reconoce como hash")
    void unaClaveNoEsHash() {
        assertFalse(HashClave.esHashSha256("Cromero2026"));
        assertFalse(HashClave.esHashSha256(null));
        assertFalse(HashClave.esHashSha256(HASH_DE_CROMERO2026 + "a"));
    }

    @Test
    @DisplayName("Un texto nulo no se puede hashear")
    void textoNuloNoSeHashea() {
        assertThrows(IllegalArgumentException.class, () -> HashClave.sha256(null));
    }

    @Test
    @DisplayName("La excepción del servicio lleva el código SER-001")
    void excepcionDelServicioLlevaSer001() {
        ExcepcionServicio excepcion = new ExcepcionServicio("no hay servidor", null);

        assertEquals("SER-001", excepcion.getCodigo());
        assertEquals("no hay servidor", excepcion.getDetalle());
        assertTrue(excepcion.getMessage().startsWith("[SER-001]"));
        assertTrue(excepcion.getMessage().contains("El servicio no está disponible"));
    }

    @Test
    @DisplayName("Cuando el cliente falla, el error que sube a la vista es SER-001")
    void cuandoElClienteFallaElErrorEsSer001() {
        ClienteFalso cliente = new ClienteFalso();
        cliente.servidorApagado = true;
        SesionUsuario sesion = new SesionUsuario();
        sesion.setToken(ClienteFalso.TOKEN);
        ControladorCuentas controlador = new ControladorCuentas(cliente, sesion);

        ExcepcionServicio fallo = assertThrows(ExcepcionServicio.class,
                () -> controlador.listarCuentas(ClienteFalso.CEDULA));

        assertEquals("SER-001", fallo.getCodigo());
    }
}
