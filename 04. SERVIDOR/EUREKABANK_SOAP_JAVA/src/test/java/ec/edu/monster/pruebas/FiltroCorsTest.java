package ec.edu.monster.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.seguridad.FiltroCors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas del filtro CORS.
 */
class FiltroCorsTest {

    @Test
    void porDefectoSePermitenTodosLosOrigenes() {
        FiltroCors filtro = new FiltroCors();

        assertTrue(filtro.esOrigenPermitido("http://localhost:4200"));
        assertTrue(filtro.esOrigenPermitido("https://banco.eurekabank.ec"));
    }

    @Test
    void sinCabeceraOrigenNoHayPermiso() {
        FiltroCors filtro = new FiltroCors("*");

        assertFalse(filtro.esOrigenPermitido(null));
        assertFalse(filtro.esOrigenPermitido("   "));
    }

    @Test
    void conUnOrigenExactoSoloSePermiteEse() {
        FiltroCors filtro = new FiltroCors("http://localhost:4200");

        assertTrue(filtro.esOrigenPermitido("http://localhost:4200"));
        assertFalse(filtro.esOrigenPermitido("http://localhost:4201"));
        assertFalse(filtro.esOrigenPermitido("http://otro:4200"));
    }

    @Test
    void conVariosOrigenesSeAdmiteCadaUno() {
        FiltroCors filtro = new FiltroCors("http://localhost:4200, http://127.0.0.1:8081");

        assertTrue(filtro.esOrigenPermitido("http://localhost:4200"));
        assertTrue(filtro.esOrigenPermitido("http://127.0.0.1:8081"));
        assertFalse(filtro.esOrigenPermitido("http://localhost:9999"));
    }

    @Test
    void elComodinDePuertoAdmiteCualquierPuerto() {
        FiltroCors filtro = new FiltroCors("http://localhost:*");

        assertTrue(filtro.esOrigenPermitido("http://localhost:4200"));
        assertTrue(filtro.esOrigenPermitido("http://localhost:8080"));
        assertTrue(filtro.esOrigenPermitido("http://localhost"));
    }

    @Test
    void elComodinDePuertoNoAdmiteUnHostMalicioso() {
        FiltroCors filtro = new FiltroCors("http://localhost:*");

        assertFalse(filtro.esOrigenPermitido("http://localhost:80.malo.com"));
        assertFalse(filtro.esOrigenPermitido("http://localhost:abc"));
    }

    @Test
    void elComodinDePuertoNoAdmiteUnProtocoloDistinto() {
        FiltroCors filtro = new FiltroCors("http://localhost:*");

        assertFalse(filtro.esOrigenPermitido("https://localhost:4200"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ,  ", ",,"})
    void unaListaDeOrigenesVaciaNoDejaLlamarANadie(String origenes) {
        // Una configuracion vacia no es un permiso: es una lista sin origenes.
        FiltroCors filtro = new FiltroCors(origenes);

        assertFalse(filtro.esOrigenPermitido("http://cualquiera:1234"));
        assertFalse(filtro.esOrigenPermitido("http://localhost:4200"));
    }

    @Test
    void losEspaciosAlRededorDeLosOrigenesSeIgnoran() {
        FiltroCors filtro = new FiltroCors("  http://localhost:4200 ,  http://127.0.0.1:4200  ");

        assertTrue(filtro.esOrigenPermitido("http://localhost:4200"));
        assertTrue(filtro.esOrigenPermitido("http://127.0.0.1:4200"));
    }

    @Test
    void elNombreDelParametroDeInicializacionEsElEsperado() {
        assertEquals("cors.origenes.permitidos", FiltroCors.PARAMETRO_ORIGENES);
        assertEquals("EUREKABANK_ORIGENES_CORS", FiltroCors.VARIABLE_ORIGENES);
        assertEquals("eurekabank.cors.origenes", FiltroCors.PROPIEDAD_ORIGENES);
    }
}
