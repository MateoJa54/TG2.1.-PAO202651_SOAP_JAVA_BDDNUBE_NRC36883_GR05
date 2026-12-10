package ec.edu.monster.escritorio;

import ec.edu.monster.escritorio.cliente.ClienteWSEUREKABANK;
import ec.edu.monster.escritorio.cliente.IClienteEUREKABANK;
import ec.edu.monster.escritorio.controlador.ControladorAutenticacion;
import ec.edu.monster.escritorio.controlador.ControladorCostos;
import ec.edu.monster.escritorio.controlador.ControladorCuentas;
import ec.edu.monster.escritorio.controlador.ControladorMovimientos;
import ec.edu.monster.escritorio.modelo.SesionUsuario;
import ec.edu.monster.escritorio.vista.PanelLogin;
import ec.edu.monster.escritorio.vista.VentanaPrincipal;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Punto de arranque del cliente de escritorio de EURECABANK.
 *
 * <p>La dirección del servicio se toma, en este orden, del primer argumento
 * del programa, de la propiedad {@code -Dws.url}, de la variable de entorno
 * {@code WS_URL} o, si no hay ninguna, del servidor local.
 *
 * <p>Primero se abre la pantalla de inicio de sesión. Cuando el servidor
 * acepta el acceso, esa ventana se cambia por la ventana principal, con las
 * pestañas de cuentas y movimientos.
 *
 * <p>El cliente arranca aunque el servidor esté apagado: el WSDL es local y el
 * fallo aparece, controlado, en la primera llamada.
 */
public final class Main {

    /** Título de la ventana de inicio de sesión. */
    public static final String TITULO = "EUREKABANK";

    private Main() {
    }

    /**
     * Abre la ventana del cliente con la pantalla de inicio de sesión.
     *
     * @param argumentos dirección del servicio, opcional
     */
    public static void main(String[] argumentos) {
        String url = resolverUrl(argumentos);
        SwingUtilities.invokeLater(() -> abrirLogin(url));
    }

    /**
     * Abre una ventana nueva con la pantalla de inicio de sesion.
     *
     * @param url direccion del servicio
     */
    private static void abrirLogin(String url) {
        JFrame ventana = new JFrame(TITULO);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setContentPane(construirContenido(url, ventana));
        ventana.setMinimumSize(new Dimension(460, 560));
        ventana.setSize(560, 620);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    /**
     * Arma lo que se ve dentro de la ventana: la pantalla de login.
     *
     * @param url     dirección del servicio
     * @param ventana ventana de login, que se cierra al entrar
     * @return panel con el contenido de la ventana
     */
    private static JPanel construirContenido(String url, JFrame ventana) {
        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        try {
            IClienteEUREKABANK cliente = new ClienteWSEUREKABANK(url);
            SesionUsuario sesion = new SesionUsuario();
            ControladorAutenticacion autenticacion = new ControladorAutenticacion(cliente, sesion);
            ControladorCuentas cuentas = new ControladorCuentas(cliente, sesion);
            ControladorMovimientos movimientos = new ControladorMovimientos(cliente, sesion);
            ControladorCostos costos = new ControladorCostos(cliente, sesion);
            PanelLogin login = new PanelLogin(autenticacion);
            login.setAlAutenticar(() -> {
                ventana.dispose();
                new VentanaPrincipal(autenticacion, cuentas, movimientos, costos,
                        () -> abrirLogin(url)).setVisible(true);
            });
            contenido.add(login, BorderLayout.CENTER);
        } catch (IllegalArgumentException e) {
            contenido.add(panelDeError(e.getMessage()), BorderLayout.CENTER);
        }
        return contenido;
    }

    /**
     * Panel que muestra un problema de arranque, por ejemplo una dirección de
     * servicio mal escrita.
     *
     * @param mensaje texto del problema
     * @return panel con el mensaje
     */
    private static JPanel panelDeError(String mensaje) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        JLabel etiqueta = new JLabel(mensaje, SwingConstants.CENTER);
        etiqueta.setForeground(new Color(0xB8, 0x31, 0x3A));
        panel.add(etiqueta, BorderLayout.CENTER);
        return panel;
    }

    /**
     * @param argumentos argumentos del programa
     * @return la dirección del servicio resuelta
     */
    public static String resolverUrl(String[] argumentos) {
        if (argumentos != null && argumentos.length > 0 && !argumentos[0].isBlank()) {
            return argumentos[0].trim();
        }
        String url = System.getProperty("ws.url");
        if (url == null || url.isBlank()) {
            url = System.getenv("WS_URL");
        }
        return (url == null || url.isBlank()) ? ClienteWSEUREKABANK.URL_POR_DEFECTO : url.trim();
    }
}
