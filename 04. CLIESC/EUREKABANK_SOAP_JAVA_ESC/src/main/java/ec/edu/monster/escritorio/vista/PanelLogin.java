package ec.edu.monster.escritorio.vista;

import ec.edu.monster.escritorio.controlador.ControladorAutenticacion;
import ec.edu.monster.escritorio.modelo.RespuestaAutenticacion;
import ec.edu.monster.escritorio.util.ExcepcionServicio;
import ec.edu.monster.escritorio.util.Formato;
import ec.edu.monster.escritorio.util.HashClave;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.ExecutionException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

/**
 * Pantalla de inicio de sesión del cliente de escritorio (CU-01).
 *
 * <p>Pide el usuario y la clave. La clave se hashea con SHA-256 antes de
 * enviarse (regla RB-13): por la red solo viaja el hash, nunca la contraseña
 * en claro.
 *
 * <p>La llamada al servidor se hace en segundo plano, con
 * {@link SwingWorker}, para que la ventana no se congele mientras espera.
 *
 * <p>Los errores se muestran tal como los entrega el servidor: el código y el
 * mensaje, con el formato {@code [CODIGO] mensaje}.
 */
public class PanelLogin extends JPanel {

    /** Ruta del recurso con la imagen de la marca. */
    private static final String RUTA_IMAGEN = "/imagenes/Monster.png";

    /** Alto de la imagen mostrada, en píxeles. */
    private static final int ALTO_IMAGEN = 150;

    private final ControladorAutenticacion controlador;
    private final JTextField campoUsuario = new JTextField(18);
    private final JPasswordField campoClave = new JPasswordField(18);
    private final JButton botonIngresar = new JButton("Ingresar");
    private final JLabel etiquetaEstado = new JLabel(" ");
    private Runnable alAutenticar;

    /**
     * @param controlador controlador de autenticación, obligatorio
     */
    public PanelLogin(ControladorAutenticacion controlador) {
        super(new GridBagLayout());
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de autenticación es obligatorio");
        }
        this.controlador = controlador;
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(48, 56, 48, 56));
        armar();
    }

    /**
     * Indica qué hacer cuando el servidor acepta el inicio de sesión.
     *
     * @param alAutenticar acción que se ejecuta tras la autenticación, o
     *                     {@code null} si no hay ninguna
     */
    public void setAlAutenticar(Runnable alAutenticar) {
        this.alAutenticar = alAutenticar;
    }

    /**
     * Arma la pantalla: marca, campos, botón y línea de estado.
     */
    private void armar() {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridx = 0;
        restricciones.gridy = 0;
        restricciones.gridwidth = 2;
        restricciones.anchor = GridBagConstraints.CENTER;
        restricciones.insets = new Insets(0, 0, 32, 0);
        add(panelMarca(), restricciones);

        restricciones.gridy = 1;
        restricciones.gridwidth = 1;
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.fill = GridBagConstraints.NONE;
        restricciones.weightx = 0;
        restricciones.insets = new Insets(0, 0, 8, 12);
        add(etiqueta("Usuario"), restricciones);

        restricciones.gridx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        add(campoUsuario, restricciones);

        restricciones.gridx = 0;
        restricciones.gridy = 2;
        restricciones.fill = GridBagConstraints.NONE;
        restricciones.weightx = 0;
        restricciones.insets = new Insets(0, 0, 8, 12);
        add(etiqueta("Clave"), restricciones);

        restricciones.gridx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        restricciones.insets = new Insets(0, 0, 24, 0);
        add(campoClave, restricciones);

        restricciones.gridx = 0;
        restricciones.gridy = 3;
        restricciones.gridwidth = 2;
        restricciones.fill = GridBagConstraints.NONE;
        restricciones.weightx = 0;
        restricciones.insets = new Insets(0, 0, 16, 0);
        botonIngresar.setBackground(Tema.ACENTO);
        botonIngresar.setForeground(new Color(255, 253, 249));
        botonIngresar.setFocusPainted(false);
        botonIngresar.setFont(Tema.fuenteNegrita(Tema.TAMANO_TEXTO));
        campoUsuario.setBackground(Tema.SUPERFICIE);
        campoClave.setBackground(Tema.SUPERFICIE);
        add(botonIngresar, restricciones);

        restricciones.gridy = 4;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.insets = new Insets(0, 0, 0, 0);
        etiquetaEstado.setForeground(Tema.ERROR);
        etiquetaEstado.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        add(etiquetaEstado, restricciones);

        botonIngresar.addActionListener(evento -> autenticar());
        campoClave.addActionListener(evento -> autenticar());
    }

    /**
     * @return el panel con la imagen de la marca y el título
     */
    private JPanel panelMarca() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        JLabel imagen = new JLabel();
        imagen.setHorizontalAlignment(SwingConstants.CENTER);
        imagen.setIcon(imagenMarca());
        panel.add(imagen, BorderLayout.CENTER);

        JLabel titulo = new JLabel("BanQuito", SwingConstants.CENTER);
        titulo.setFont(Tema.fuenteTitulo(Tema.TAMANO_TITULO));
        titulo.setForeground(Tema.NAVY);
        panel.add(titulo, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * @param texto texto de la etiqueta
     * @return la etiqueta de un campo
     */
    private JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        etiqueta.setForeground(Tema.TEXTO);
        return etiqueta;
    }

    /**
     * Carga la imagen de la marca desde los recursos y la reduce para que no
     * pese en la pantalla.
     *
     * @return el icono de la marca, o {@code null} si el recurso no está
     */
    private ImageIcon imagenMarca() {
        URL recurso = PanelLogin.class.getResource(RUTA_IMAGEN);
        if (recurso == null) {
            return null;
        }
        try (InputStream flujo = PanelLogin.class.getResourceAsStream(RUTA_IMAGEN)) {
            BufferedImage original = ImageIO.read(flujo);
            if (original == null) {
                return null;
            }
            int ancho = (int) Math.round((double) original.getWidth() * ALTO_IMAGEN / original.getHeight());
            ImageIcon icono = new ImageIcon(original);
            return new ImageIcon(icono.getImage().getScaledInstance(ancho, ALTO_IMAGEN, Image.SCALE_SMOOTH));
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Autentica al empleado: hashea la clave, llama al servidor en segundo
     * plano y muestra el resultado.
     */
    public void autenticar() {
        String usuario = campoUsuario.getText().trim();
        String clave = new String(campoClave.getPassword());
        if (usuario.isEmpty() || clave.isEmpty()) {
            mostrarEstado("Complete el usuario y la clave.", Tema.ERROR);
            return;
        }
        botonIngresar.setEnabled(false);
        mostrarEstado("Ingresando...", Tema.TEXTO_SUAVE);
        String hash = HashClave.sha256(clave);
        new SwingWorker<RespuestaAutenticacion, Void>() {

            @Override
            protected RespuestaAutenticacion doInBackground() {
                return controlador.autenticarConHash(usuario, hash);
            }

            @Override
            protected void done() {
                botonIngresar.setEnabled(true);
                try {
                    RespuestaAutenticacion respuesta = get();
                    if ("OK".equals(respuesta.getEstado())) {
                        mostrarEstado("Acceso concedido. Bienvenido, "
                                + Formato.texto(respuesta.getNombreEmpleado()), Tema.TEXTO);
                        if (alAutenticar != null) {
                            alAutenticar.run();
                        }
                    } else {
                        mostrarEstado(Formato.resultado(respuesta.getCodigo(), respuesta.getMensaje()), Tema.ERROR);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    mostrarEstado(Formato.resultado(ExcepcionServicio.CODIGO, ExcepcionServicio.MENSAJE), Tema.ERROR);
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    mostrarEstado(causa instanceof ExcepcionServicio
                            ? causa.getMessage()
                            : Formato.resultado(ExcepcionServicio.CODIGO, ExcepcionServicio.MENSAJE), Tema.ERROR);
                }
            }
        }.execute();
    }

    /**
     * Muestra un mensaje en la línea de estado.
     *
     * @param texto mensaje a mostrar
     * @param color color del mensaje
     */
    private void mostrarEstado(String texto, Color color) {
        etiquetaEstado.setForeground(color);
        etiquetaEstado.setText(texto);
    }
}
