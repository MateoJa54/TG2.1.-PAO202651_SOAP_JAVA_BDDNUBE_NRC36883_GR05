package ec.edu.monster.pruebas;

import ec.edu.monster.controladores.ws.WSEUREKABANKImpl;
import jakarta.xml.ws.Endpoint;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.sql.SQLException;

/**
 * Prueba de extremo a extremo del servidor con Metro, sin depender de Payara.
 *
 * <p>Levanta el servicio en un puerto libre, llama a las nueve operaciones por
 * HTTP y SOAP de verdad, comprueba el efecto en la base de datos y deja la base
 * de datos como estaba.
 *
 * <p>Se ejecuta con:
 * <pre>
 * mvn test-compile
 * java -cp target/classes;target/test-classes;&lt;dependencias&gt; \
 *      ec.edu.monster.pruebas.PruebaExtremoExtremo
 * </pre>
 */
public final class PruebaExtremoExtremo {

    private static final String HASH_CROMERO =
            "891337e9a11b6a3a19872e32f6318a2c24e5060f0d2652e716bf038fbd8c68d4";
    private static final String ORIGEN = "00200002";
    private static final String DESTINO = "00200001";

    private PruebaExtremoExtremo() {
    }

    /**
     * Levanta el servicio, ejecuta los nueve casos y detiene el servidor.
     *
     * @param argumentos sin uso
     * @throws Exception si la prueba falla
     */
    public static void main(String[] argumentos) throws Exception {
        if (!Integracion.hayBaseDeDatos()) {
            System.out.println("Falta la variable de entorno " + Integracion.VARIABLE_URL
                    + ": la prueba de extremo a extremo necesita la base de datos de pruebas.");
            return;
        }
        int puerto;
        try (ServerSocket hueco = new ServerSocket(0)) {
            puerto = hueco.getLocalPort();
        }
        String url = "http://localhost:" + puerto + "/EUREKABANK_SOAP_JAVA/WSEUREKABANK";
        Endpoint punto = Endpoint.create(new WSEUREKABANKImpl());
        punto.publish(url);
        SoapCliente cliente = new SoapCliente(url);
        try {
            esperar(cliente);
            ejecutarCasos(cliente);
        } finally {
            punto.stop();
            Integracion.recargarDatosDePrueba();
            System.out.println();
            System.out.println("Base de datos restaurada: CALL sp_cargar_datos_prueba();");
        }
    }

    private static void ejecutarCasos(SoapCliente cliente) throws IOException, SQLException {
        System.out.println("=====================================================================");
        System.out.println(" 1) GET " + "?wsdl  (contrato publicado)");
        System.out.println("=====================================================================");
        String wsdl = cliente.descargarWsdl();
        System.out.println("Longitud del WSDL: " + wsdl.length() + " caracteres");
        System.out.println("targetNamespace: " + valor(wsdl, "targetNamespace"));
        System.out.println("Operaciones en el WSDL: 9 -> " + contar(wsdl, "<operation name="));
        System.out.println("Tipos en el esquema: " + cliente.descargarEsquema().length() + " caracteres");

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" 2) autenticar  (usuario=cromero, clave = SHA-256 de Cromero2026)");
        System.out.println("=====================================================================");
        String ok = cliente.enviar("autenticar",
                "<usuario>cromero</usuario><clave>" + HASH_CROMERO + "</clave>");
        String token = SoapCliente.valor(ok, "token");
        System.out.println("estado=" + SoapCliente.valor(ok, "estado")
                + "  codigo=" + SoapCliente.valor(ok, "codigo")
                + "  mensaje=" + SoapCliente.valor(ok, "mensaje"));
        System.out.println("empleado=" + SoapCliente.valor(ok, "empleado")
                + "  nombreEmpleado=" + SoapCliente.valor(ok, "nombreEmpleado")
                + "  expiracion=" + SoapCliente.valor(ok, "expiracion")
                + "  rol=" + SoapCliente.valor(ok, "rol"));
        System.out.println("token=" + token);

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" 3) autenticar  con clave incorrecta");
        System.out.println("=====================================================================");
        String malo = cliente.enviar("autenticar",
                "<usuario>cromero</usuario><clave>clave-equivocada</clave>");
        System.out.println("estado=" + SoapCliente.valor(malo, "estado")
                + "  codigo=" + SoapCliente.valor(malo, "codigo")
                + "  mensaje=" + SoapCliente.valor(malo, "mensaje"));

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" 4) listarCuentasPorCliente  con un DNI inexistente");
        System.out.println("=====================================================================");
        String inexistente = cliente.enviar("listarCuentasPorCliente",
                "<cedula>99999999</cedula><token>" + token + "</token>");
        System.out.println("estado=" + SoapCliente.valor(inexistente, "estado")
                + "  codigo=" + SoapCliente.valor(inexistente, "codigo")
                + "  mensaje=" + SoapCliente.valor(inexistente, "mensaje"));

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" 5) listarCuentasPorCliente  sin token");
        System.out.println("=====================================================================");
        String sinToken = cliente.enviar("listarCuentasPorCliente",
                "<cedula>06914897</cedula><token></token>");
        System.out.println("estado=" + SoapCliente.valor(sinToken, "estado")
                + "  codigo=" + SoapCliente.valor(sinToken, "codigo")
                + "  mensaje=" + SoapCliente.valor(sinToken, "mensaje"));
        String tokenFalso = cliente.enviar("listarCuentasPorCliente",
                "<cedula>06914897</cedula><token>token-que-no-existe</token>");
        System.out.println("Con un token inexistente: codigo=" + SoapCliente.valor(tokenFalso, "codigo")
                + "  mensaje=" + SoapCliente.valor(tokenFalso, "mensaje"));

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" 6) realizarDeposito  de 100.00 sobre " + ORIGEN);
        System.out.println("=====================================================================");
        BigDecimal saldoAntes = Integracion.saldoDe(ORIGEN);
        String deposito = cliente.enviar("realizarDeposito",
                "<cuenta>" + ORIGEN + "</cuenta><monto>100.00</monto><token>" + token + "</token>");
        System.out.println("estado=" + SoapCliente.valor(deposito, "estado")
                + "  codigo=" + SoapCliente.valor(deposito, "codigo")
                + "  mensaje=" + SoapCliente.valor(deposito, "mensaje"));
        System.out.println("saldoNuevo=" + SoapCliente.valor(deposito, "saldoNuevo")
                + "  (saldo en la base de datos antes: " + saldoAntes
                + ", ahora: " + Integracion.saldoDe(ORIGEN) + ")");
        System.out.println("movimiento: numero=" + SoapCliente.valor(deposito, "numero")
                + "  tipoCodigo=" + SoapCliente.valor(deposito, "tipoCodigo")
                + "  tipoAccion=" + SoapCliente.valor(deposito, "tipoAccion")
                + "  importe=" + SoapCliente.valor(deposito, "importe"));

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" 7) realizarRetiro  de 999999.00 sobre " + ORIGEN);
        System.out.println("=====================================================================");
        BigDecimal saldoPrevio = Integracion.saldoDe(ORIGEN);
        String retiro = cliente.enviar("realizarRetiro",
                "<cuenta>" + ORIGEN + "</cuenta><monto>999999.00</monto><token>" + token + "</token>");
        System.out.println("estado=" + SoapCliente.valor(retiro, "estado")
                + "  codigo=" + SoapCliente.valor(retiro, "codigo")
                + "  mensaje=" + SoapCliente.valor(retiro, "mensaje"));
        System.out.println("saldo antes: " + saldoPrevio + "  saldo despues: "
                + Integracion.saldoDe(ORIGEN) + "  (no cambia)");

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" 8) realizarTransferencia  de 50.00 de " + ORIGEN + " a " + DESTINO);
        System.out.println("=====================================================================");
        String transferencia = cliente.enviar("realizarTransferencia",
                "<cuentaOrigen>" + ORIGEN + "</cuentaOrigen>"
                + "<cuentaDestino>" + DESTINO + "</cuentaDestino>"
                + "<monto>50.00</monto><token>" + token + "</token>");
        System.out.println("estado=" + SoapCliente.valor(transferencia, "estado")
                + "  codigo=" + SoapCliente.valor(transferencia, "codigo")
                + "  mensaje=" + SoapCliente.valor(transferencia, "mensaje"));
        System.out.println("numeroOrigen=" + SoapCliente.valor(transferencia, "numeroOrigen")
                + "  numeroDestino=" + SoapCliente.valor(transferencia, "numeroDestino")
                + "  saldoOrigen=" + SoapCliente.valor(transferencia, "saldoOrigen")
                + "  saldoDestino=" + SoapCliente.valor(transferencia, "saldoDestino")
                + "  itfAplicado=" + SoapCliente.valor(transferencia, "itfAplicado"));
        System.out.println("Movimientos con referencia cruzada en la base de datos:");
        System.out.println("  salida  009 en " + ORIGEN + " -> " + DESTINO + " : "
                + Integracion.valorUnico("SELECT COUNT(*) FROM movimiento WHERE chr_cuencodigo = ? "
                + "AND chr_tipocodigo = '009' AND chr_cuenreferencia = ?", ORIGEN, DESTINO)
                + " fila(s)");
        System.out.println("  entrada 008 en " + DESTINO + " -> " + ORIGEN + " : "
                + Integracion.valorUnico("SELECT COUNT(*) FROM movimiento WHERE chr_cuencodigo = ? "
                + "AND chr_tipocodigo = '008' AND chr_cuenreferencia = ?", DESTINO, ORIGEN)
                + " fila(s)");
        System.out.println("  ITF 007 en " + ORIGEN + " : "
                + Integracion.valorUnico("SELECT COUNT(*) FROM movimiento WHERE chr_cuencodigo = ? "
                + "AND chr_tipocodigo = '007'", ORIGEN) + " fila(s)");
        String otraMoneda = cliente.enviar("realizarTransferencia",
                "<cuentaOrigen>" + ORIGEN + "</cuentaOrigen>"
                + "<cuentaDestino>00200003</cuentaDestino>"
                + "<monto>50.00</monto><token>" + token + "</token>");
        System.out.println("Con una cuenta de otra moneda (00200003): codigo="
                + SoapCliente.valor(otraMoneda, "codigo") + "  mensaje="
                + SoapCliente.valor(otraMoneda, "mensaje"));

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" 9) consultarCostosMantenimiento  de " + ORIGEN);
        System.out.println("=====================================================================");
        String costos = cliente.enviar("consultarCostosMantenimiento",
                "<cuenta>" + ORIGEN + "</cuenta><token>" + token + "</token>");
        System.out.println("estado=" + SoapCliente.valor(costos, "estado")
                + "  codigo=" + SoapCliente.valor(costos, "codigo")
                + "  mensaje=" + SoapCliente.valor(costos, "mensaje"));
        System.out.println("saldoActual=" + SoapCliente.valor(costos, "saldoActual")
                + "  costoMantenimiento=" + SoapCliente.valor(costos, "costoMantenimiento")
                + "  costoMovimiento=" + SoapCliente.valor(costos, "costoMovimiento"));
        System.out.println("interesProyectado=" + SoapCliente.valor(costos, "interesProyectado")
                + "  limiteMantenimiento=" + SoapCliente.valor(costos, "limiteMantenimiento")
                + "  operacionesSinCosto=" + SoapCliente.valor(costos, "operacionesSinCosto"));

        System.out.println();
        System.out.println("=====================================================================");
        System.out.println(" XML completo de una respuesta (autenticar)");
        System.out.println("=====================================================================");
        System.out.println(ok);
    }

    private static void esperar(SoapCliente cliente) throws IOException {
        for (int intento = 0; intento < 40; intento++) {
            try {
                cliente.descargarWsdl();
                return;
            } catch (IOException e) {
                try {
                    Thread.sleep(250);
                } catch (InterruptedException interrumpido) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        throw new IllegalStateException("El servicio no respondio a tiempo");
    }

    private static int contar(String texto, String aguja) {
        int total = 0;
        int indice = texto.indexOf(aguja);
        while (indice >= 0) {
            total++;
            indice = texto.indexOf(aguja, indice + aguja.length());
        }
        return total;
    }

    private static String valor(String xml, String atributo) {
        int inicio = xml.indexOf(atributo + "=\"");
        if (inicio < 0) {
            return "";
        }
        int desde = inicio + atributo.length() + 2;
        int hasta = xml.indexOf('"', desde);
        return hasta < 0 ? "" : xml.substring(desde, hasta);
    }
}
