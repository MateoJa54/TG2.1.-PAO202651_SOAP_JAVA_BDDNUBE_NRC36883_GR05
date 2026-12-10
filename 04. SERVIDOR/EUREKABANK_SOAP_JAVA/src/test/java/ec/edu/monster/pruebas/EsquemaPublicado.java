package ec.edu.monster.pruebas;

import ec.edu.monster.controladores.ws.WSEUREKABANKImpl;
import jakarta.xml.ws.Endpoint;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Publica el servicio con Metro y descarga el esquema XML que genera, para
 * compararlo con el contrato congelado.
 */
final class EsquemaPublicado {

    private static Path ruta;

    private EsquemaPublicado() {
    }

    /**
     * Publica el servicio, descarga el esquema y detiene el servidor.
     *
     * @return la ruta del fichero con el esquema publicado
     * @throws IOException si no se puede publicar o descargar
     */
    static synchronized Path descargar() throws IOException {
        if (ruta != null) {
            return ruta;
        }
        int puerto;
        try (ServerSocket hueco = new ServerSocket(0)) {
            puerto = hueco.getLocalPort();
        }
        String url = "http://localhost:" + puerto + "/EUREKABANK_SOAP_JAVA/WSEUREKABANK";
        Endpoint punto = Endpoint.create(new WSEUREKABANKImpl());
        punto.publish(url);
        try {
            byte[] esquema = descargar(url + "?xsd=1");
            ruta = Files.createTempFile("eurekabank-esquema-publicado", ".xsd");
            Files.write(ruta, esquema);
            return ruta;
        } finally {
            punto.stop();
        }
    }

    /**
     * @return {@code true} si el esquema publicado esta disponible
     */
    static boolean existe() {
        return ruta != null;
    }

    /**
     * @return la ruta del esquema publicado
     */
    static Path ruta() {
        return ruta;
    }

    private static byte[] descargar(String direccion) throws IOException {
        HttpURLConnection conexion = (HttpURLConnection) new URL(direccion).openConnection();
        conexion.setConnectTimeout(10000);
        conexion.setReadTimeout(20000);
        try (InputStream entrada = conexion.getInputStream()) {
            return entrada.readAllBytes();
        }
    }
}
