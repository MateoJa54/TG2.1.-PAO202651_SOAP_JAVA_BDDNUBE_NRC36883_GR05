package ec.edu.monster.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Compara el contrato publicado por el servidor con el contrato congelado.
 *
 * <p>El servidor publica su WSDL con Metro; el contrato de referencia esta en
 * {@code 04. SERVIDOR/contrato}. Se comparan los nombres de las nueve
 * operaciones, los nombres de los parametros, los nombres de los tipos, los
 * nombres de los elementos del sobre y los nombres de los elementos globales.
 */
class ComparacionContratoTest {

    private static final Path CARPETA_CONTRATO = Path.of("..", "contrato");
    private static final Path WSDL_CONTRATO = CARPETA_CONTRATO.resolve("WSEUREKABANK.wsdl");
    private static final Path XSD_CONTRATO = CARPETA_CONTRATO.resolve("WSEUREKABANK_schema.xsd");

    private static final List<String> OPERACIONES = List.of("autenticar", "cerrarSesion",
            "listarCuentasPorCliente", "consultarCuenta", "consultarMovimientos",
            "realizarDeposito", "realizarRetiro", "realizarTransferencia",
            "consultarCostosMantenimiento");

    private static final List<String> TIPOS = List.of("respuestaBase", "respuestaAutenticacion",
            "respuestaCuentas", "respuestaCuenta", "respuestaMovimientos", "respuestaMovimiento",
            "respuestaTransferencia", "respuestaCostos", "cuentaDTO", "movimientoDTO");

    private static final List<String> ELEMENTOS_DEL_SOBRE = List.of("estado", "codigo", "mensaje");

    private static Map<String, List<String>> tiposPublicados;
    private static Set<String> elementosGlobalesPublicados;
    private static String wsdlPublicado;

    @BeforeAll
    static void leerElContratoPublicado() throws Exception {
        Assumptions.assumeTrue(Files.exists(XSD_CONTRATO),
                "No se encuentra el contrato congelado en " + XSD_CONTRATO.toAbsolutePath());
        // El esquema que el servidor publica se descarga del servicio real.
        EsquemaPublicado.descargar();
        Documento contrato = Documento.leer(XSD_CONTRATO);
        tiposPublicados = tiposDelEsquemaGenerado();
        elementosGlobalesPublicados = elementosGlobalesDelEsquemaGenerado();
        assertFalse(contrato.tipos().isEmpty(), "El contrato congelado no tiene tipos");
    }

    @Test
    void losTiposPublicadosSonLosDelContratoCongelado() throws IOException {
        Documento contrato = Documento.leer(XSD_CONTRATO);

        assertEquals(new TreeSet<>(contrato.tipos().keySet()), new TreeSet<>(tiposPublicados.keySet()),
                "Los tipos del esquema publicado no coinciden con los del contrato");
    }

    @Test
    void losElementosGlobalesPublicadosSonLosDelContratoCongelado() throws IOException {
        Documento contrato = Documento.leer(XSD_CONTRATO);

        assertEquals(new TreeSet<>(contrato.elementosGlobales()), new TreeSet<>(elementosGlobalesPublicados),
                "Los elementos globales del esquema publicado no coinciden con los del contrato");
    }

    @Test
    void losNombresDeLosParametrosCoincidenEnCadaOperacion() throws IOException {
        Documento contrato = Documento.leer(XSD_CONTRATO);

        for (String operacion : OPERACIONES) {
            assertTrue(contrato.tipos().containsKey(operacion),
                    "El contrato no declara el tipo de la operacion " + operacion);
            assertTrue(tiposPublicados.containsKey(operacion),
                    "El esquema publicado no declara el tipo de la operacion " + operacion);
            assertEquals(new TreeSet<>(contrato.tipos().get(operacion)),
                    new TreeSet<>(tiposPublicados.get(operacion)),
                    "Los parametros de la operacion " + operacion + " no coinciden");
        }
    }

    @Test
    void losElementosDelSobreCoinciden() throws IOException {
        Documento contrato = Documento.leer(XSD_CONTRATO);

        assertEquals(new TreeSet<>(contrato.tipos().get("respuestaBase")),
                new TreeSet<>(tiposPublicados.get("respuestaBase")),
                "Los elementos del sobre (estado, codigo, mensaje) no coinciden");
        for (String elemento : ELEMENTOS_DEL_SOBRE) {
            assertTrue(tiposPublicados.get("respuestaBase").contains(elemento),
                    "El sobre publicado no tiene el elemento " + elemento);
        }
    }

    @Test
    void losTiposDeRespuestaTienenLosMismosCamposQueElContrato() throws IOException {
        Documento contrato = Documento.leer(XSD_CONTRATO);

        for (String tipo : TIPOS) {
            if ("respuestaBase".equals(tipo)) {
                continue;
            }
            assertEquals(new TreeSet<>(contrato.tipos().get(tipo)),
                    new TreeSet<>(tiposPublicados.get(tipo)),
                    "Los campos del tipo " + tipo + " no coinciden con los del contrato");
        }
    }

    @Test
    void elNombreDeLasNueveOperacionesCoincide() throws IOException {
        String wsdl = Files.readString(WSDL_CONTRATO);

        for (String operacion : OPERACIONES) {
            assertTrue(wsdl.contains("name=\"" + operacion + "\""),
                    "El WSDL del contrato no declara la operacion " + operacion);
        }
    }

    @Test
    void elServicioElPuertoYElBindingCoinciden() throws IOException {
        String wsdl = Files.readString(WSDL_CONTRATO);

        assertTrue(wsdl.contains("<service name=\"WSEUREKABANK\">"), "El nombre del servicio no coincide");
        assertTrue(wsdl.contains("<port name=\"WSEUREKABANKPort\""), "El nombre del puerto no coincide");
        assertTrue(wsdl.contains("name=\"WSEUREKABANKPortBinding\""), "El nombre del binding no coincide");
        assertTrue(wsdl.contains("targetNamespace=\"http://ws.monster.edu.ec/\""),
                "El espacio de nombres no coincide");
        assertTrue(wsdl.contains("<portType name=\"WSEUREKABANK\">"), "El portType no coincide");
    }

    @Test
    void elEspacioDeNombresDelEsquemaCoincide() throws IOException {
        String xsd = Files.readString(XSD_CONTRATO);

        assertTrue(xsd.contains("targetNamespace=\"http://ws.monster.edu.ec/\""),
                "El espacio de nombres del esquema no coincide");
        assertTrue(xsd.contains("elementFormDefault=\"unqualified\""),
                "El esquema del contrato declara elementos sin cualificar");
    }

    // ------------------------------------------------------------------
    // Esquema que genera el servidor: se lee del WSDL publicado por Metro
    // ------------------------------------------------------------------

    private static Map<String, List<String>> tiposDelEsquemaGenerado() throws IOException {
        return esquemaGenerado().tipos();
    }

    private static Set<String> elementosGlobalesDelEsquemaGenerado() throws IOException {
        return new TreeSet<>(esquemaGenerado().elementosGlobales());
    }

    private static Documento esquemaGenerado() throws IOException {
        Assumptions.assumeTrue(EsquemaPublicado.existe(),
                "El esquema publicado por el servidor no esta disponible");
        return Documento.leer(EsquemaPublicado.ruta());
    }

    /**
     * Documento XML de un esquema: sus tipos y sus elementos globales.
     */
    static final class Documento {

        private final Map<String, List<String>> tipos = new LinkedHashMap<>();
        private final List<String> elementosGlobales = new ArrayList<>();

        static Documento leer(Path ruta) throws IOException {
            Documento documento = new Documento();
            DocumentBuilder constructor;
            DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
            fabrica.setNamespaceAware(true);
            try {
                constructor = fabrica.newDocumentBuilder();
            } catch (javax.xml.parsers.ParserConfigurationException e) {
                throw new IOException("No se pudo crear el analizador de XML", e);
            }
            try (InputStream entrada = Files.newInputStream(ruta)) {
                org.w3c.dom.Document xml;
                try {
                    xml = constructor.parse(entrada);
                } catch (org.xml.sax.SAXException e) {
                    throw new IOException("No se pudo analizar el esquema " + ruta, e);
                }
                Element esquema = xml.getDocumentElement();
                for (Element hijo : hijos(esquema)) {
                    String nombre = nombreLocal(hijo);
                    if ("element".equals(nombre)) {
                        documento.elementosGlobales.add(atributo(hijo, "name"));
                    } else if ("complexType".equals(nombre)) {
                        String tipo = atributo(hijo, "name");
                        documento.tipos.put(tipo, elementosDeSecuencia(hijo));
                    }
                }
            }
            return documento;
        }

        private static List<String> elementosDeSecuencia(Element complexType) {
            List<String> nombres = new ArrayList<>();
            for (Element hijo : hijos(complexType)) {
                if ("sequence".equals(nombreLocal(hijo))) {
                    for (Element elemento : hijos(hijo)) {
                        if ("element".equals(nombreLocal(elemento))) {
                            nombres.add(atributo(elemento, "name"));
                        }
                    }
                } else if ("complexContent".equals(nombreLocal(hijo))) {
                    for (Element extension : hijos(hijo)) {
                        for (Element secuencia : hijos(extension)) {
                            if ("sequence".equals(nombreLocal(secuencia))) {
                                for (Element elemento : hijos(secuencia)) {
                                    if ("element".equals(nombreLocal(elemento))) {
                                        nombres.add(atributo(elemento, "name"));
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return nombres;
        }

        private static List<Element> hijos(Element padre) {
            List<Element> elementos = new ArrayList<>();
            NodeList nodos = padre.getChildNodes();
            for (int i = 0; i < nodos.getLength(); i++) {
                Node nodo = nodos.item(i);
                if (nodo instanceof Element) {
                    elementos.add((Element) nodo);
                }
            }
            return elementos;
        }

        private static String nombreLocal(Element elemento) {
            String local = elemento.getLocalName();
            return local == null ? elemento.getNodeName() : local;
        }

        private static String atributo(Element elemento, String nombre) {
            return elemento.getAttribute(nombre);
        }

        Map<String, List<String>> tipos() {
            return tipos;
        }

        List<String> elementosGlobales() {
            return elementosGlobales;
        }
    }
}
