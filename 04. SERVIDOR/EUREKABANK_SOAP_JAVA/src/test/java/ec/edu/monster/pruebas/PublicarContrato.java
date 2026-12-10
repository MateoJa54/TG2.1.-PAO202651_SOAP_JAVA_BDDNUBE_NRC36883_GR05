package ec.edu.monster.pruebas;

import ec.edu.monster.controladores.ws.WSEUREKABANKImpl;
import jakarta.xml.ws.Endpoint;
import java.net.ServerSocket;

/** Utilidad temporal: publica el servicio y guarda el WSDL y el XSD publicados. */
public final class PublicarContrato {

    private PublicarContrato() {
    }

    /**
     * Publica el servicio y descarga el contrato publicado.
     *
     * @param argumentos rutas donde guardar el WSDL y el XSD
     * @throws Exception si falla la publicacion o la descarga
     */
    public static void main(String[] argumentos) throws Exception {
        int puerto;
        try (ServerSocket hueco = new ServerSocket(0)) {
            puerto = hueco.getLocalPort();
        }
        String url = "http://localhost:" + puerto + "/EUREKABANK_SOAP_JAVA/WSEUREKABANK";
        Endpoint punto = Endpoint.create(new WSEUREKABANKImpl());
        punto.publish(url);
        try {
            SoapCliente cliente = new SoapCliente(url);
            java.nio.file.Files.write(java.nio.file.Path.of(argumentos[0]),
                    cliente.descargarWsdl().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            java.nio.file.Files.write(java.nio.file.Path.of(argumentos[1]),
                    cliente.descargarEsquema().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            System.out.println("OK: " + argumentos[0] + " y " + argumentos[1]);
        } finally {
            punto.stop();
        }
    }
}
