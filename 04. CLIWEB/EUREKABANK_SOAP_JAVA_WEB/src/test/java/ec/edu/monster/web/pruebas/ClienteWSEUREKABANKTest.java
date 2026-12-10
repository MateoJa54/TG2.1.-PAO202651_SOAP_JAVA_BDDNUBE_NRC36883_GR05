package ec.edu.monster.web.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ec.edu.monster.web.cliente.ClienteWSEUREKABANK;
import org.junit.jupiter.api.Test;

/**
 * Comprueba que el adaptador SOAP arranca con el WSDL v2.0 copiado en
 * {@code src/main/resources/wsdl}. Crear el cliente lee el WSDL y crea el
 * puerto, sin enviar ningún mensaje por la red.
 */
class ClienteWSEUREKABANKTest {

    @Test
    void elAdaptadorArrancaConElContratoV2() {
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK("http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK");
        assertEquals("http://localhost:8080/EUREKABANK_SOAP_JAVA/WSEUREKABANK", cliente.getUrl());
    }

    @Test
    void rechazaUnaDireccionQueNoEsHttp() {
        assertThrows(IllegalArgumentException.class, () -> new ClienteWSEUREKABANK("ftp://servidor/WSEUREKABANK"));
    }
}
