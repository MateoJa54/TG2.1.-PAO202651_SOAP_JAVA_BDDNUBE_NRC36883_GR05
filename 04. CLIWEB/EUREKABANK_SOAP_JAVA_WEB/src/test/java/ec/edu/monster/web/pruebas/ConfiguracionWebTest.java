package ec.edu.monster.web.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.web.ConfiguracionWeb;
import ec.edu.monster.web.cliente.ClienteWSEUREKABANK;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Pruebas de la configuración compartida del cliente web. */
class ConfiguracionWebTest {

    @Test
    void usaLaDireccionDeWebXmlYLaRecorta() {
        assertEquals("http://servidor:9090/ws", ConfiguracionWeb.resolverUrl("  http://servidor:9090/ws "));
    }

    @Test
    void sinNingunaFuenteUsaElServidorLocal() {
        String url = ConfiguracionWeb.resolverUrl(null);
        assertTrue(url.startsWith("http"), url);
    }

    @Test
    void entregaElClienteGuardadoEnElContexto() throws Exception {
        Map<String, Object> atributos = new HashMap<>();
        ClienteWSEUREKABANK cliente = new ClienteWSEUREKABANK(ClienteWSEUREKABANK.URL_POR_DEFECTO);
        atributos.put(ConfiguracionWeb.ATRIBUTO_CLIENTE, cliente);
        assertEquals(cliente, ConfiguracionWeb.cliente(contexto(atributos)));
    }

    @Test
    void sinClienteEnElContextoFalla() {
        assertThrows(ServletException.class, () -> ConfiguracionWeb.cliente(contexto(new HashMap<>())));
    }

    private static ServletContext contexto(Map<String, Object> atributos) {
        return (ServletContext) Proxy.newProxyInstance(
                ServletContext.class.getClassLoader(),
                new Class<?>[] {ServletContext.class},
                (proxy, metodo, args) -> "getAttribute".equals(metodo.getName()) ? atributos.get(args[0]) : null);
    }
}
