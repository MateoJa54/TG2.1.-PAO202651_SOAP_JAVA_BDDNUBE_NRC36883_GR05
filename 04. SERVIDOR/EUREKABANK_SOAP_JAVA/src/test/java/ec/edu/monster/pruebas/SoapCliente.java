package ec.edu.monster.pruebas;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Cliente SOAP minimo para las pruebas de extremo a extremo.
 *
 * <p>Envia sobre SOAP 1.1 de estilo document/literal wrapped tal y como los
 * envia un cliente real y devuelve el cuerpo de la respuesta ya analizado.
 */
final class SoapCliente {

    private final String url;

    SoapCliente(String url) {
        this.url = url;
    }

    /**
     * Envia una peticion SOAP y devuelve el cuerpo XML de la respuesta.
     *
     * @param operacion nombre de la operacion del contrato
     * @param cuerpo    XML con los parametros de la operacion
     * @return el cuerpo de la respuesta
     * @throws IOException si la llamada falla
     */
    String enviar(String operacion, String cuerpo) throws IOException {
        String sobre = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\">"
                + "<soapenv:Body>"
                + "<ns2:" + operacion + " xmlns:ns2=\"http://ws.monster.edu.ec/\">"
                + cuerpo
                + "</ns2:" + operacion + ">"
                + "</soapenv:Body></soapenv:Envelope>";
        HttpURLConnection conexion = (HttpURLConnection) new URL(url).openConnection();
        conexion.setRequestMethod("POST");
        conexion.setDoOutput(true);
        conexion.setConnectTimeout(10000);
        conexion.setReadTimeout(30000);
        conexion.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
        conexion.setRequestProperty("SOAPAction", "");
        conexion.getOutputStream().write(sobre.getBytes(StandardCharsets.UTF_8));
        int codigo = conexion.getResponseCode();
        InputStream entrada = codigo < 400 ? conexion.getInputStream() : conexion.getErrorStream();
        String respuesta = entrada == null ? "" : new String(entrada.readAllBytes(),
                StandardCharsets.UTF_8);
        if (codigo >= 400) {
            throw new IOException("La peticion " + operacion + " devolvio el codigo " + codigo
                    + ": " + respuesta);
        }
        return respuesta;
    }

    /**
     * Descarga el WSDL del servicio.
     *
     * @return el cuerpo del documento WSDL
     * @throws IOException si la descarga falla
     */
    String descargarWsdl() throws IOException {
        return descargar(url + "?wsdl");
    }

    /**
     * Descarga el esquema XML del servicio.
     *
     * @return el cuerpo del documento XSD
     * @throws IOException si la descarga falla
     */
    String descargarEsquema() throws IOException {
        return descargar(url + "?xsd=1");
    }

    private String descargar(String direccion) throws IOException {
        HttpURLConnection conexion = (HttpURLConnection) new URL(direccion).openConnection();
        conexion.setConnectTimeout(10000);
        conexion.setReadTimeout(30000);
        try (InputStream entrada = conexion.getInputStream()) {
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Devuelve el valor del primer elemento con ese nombre local.
     *
     * @param xml  documento XML de la respuesta
     * @param nombre nombre local del elemento
     * @return el texto del elemento, o cadena vacia si no existe
     */
    static String valor(String xml, String nombre) {
        for (Element elemento : elementos(xml)) {
            if (nombre.equals(local(elemento))) {
                return elemento.getTextContent();
            }
        }
        return "";
    }

    /**
     * Devuelve todos los elementos con ese nombre local.
     *
     * @param xml    documento XML de la respuesta
     * @param nombre nombre local del elemento
     * @return lista de textos
     */
    static List<String> valores(String xml, String nombre) {
        List<String> textos = new ArrayList<>();
        for (Element elemento : elementos(xml)) {
            if (nombre.equals(local(elemento))) {
                textos.add(elemento.getTextContent());
            }
        }
        return textos;
    }

    /**
     * Indica si el documento contiene un elemento con ese nombre local.
     *
     * @param xml    documento XML de la respuesta
     * @param nombre nombre local del elemento
     * @return {@code true} si existe
     */
    static boolean contiene(String xml, String nombre) {
        return !valores(xml, nombre).isEmpty();
    }

    /**
     * Devuelve el nombre local de un elemento, o su nombre completo si el
     * documento no tiene espacios de nombres.
     *
     * @param elemento elemento del documento
     * @return el nombre local
     */
    private static String local(Element elemento) {
        String local = elemento.getLocalName();
        return local == null ? elemento.getNodeName() : local;
    }

    private static List<Element> elementos(String xml) {        List<Element> elementos = new ArrayList<>();
        try {
            DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
            fabrica.setNamespaceAware(true);
            DocumentBuilder constructor = fabrica.newDocumentBuilder();
            Document documento = constructor.parse(new ByteArrayInputStream(
                    xml.getBytes(StandardCharsets.UTF_8)));
            NodeList nodos = documento.getElementsByTagName("*");
            for (int i = 0; i < nodos.getLength(); i++) {
                Node nodo = nodos.item(i);
                if (nodo instanceof Element) {
                    elementos.add((Element) nodo);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo analizar el XML de la respuesta: "
                    + xml, e);
        }
        return elementos;
    }
}
