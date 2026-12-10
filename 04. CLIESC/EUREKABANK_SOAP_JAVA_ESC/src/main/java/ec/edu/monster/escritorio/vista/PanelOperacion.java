package ec.edu.monster.escritorio.vista;

import ec.edu.monster.escritorio.controlador.ControladorMovimientos;
import ec.edu.monster.escritorio.modelo.RespuestaMovimiento;
import ec.edu.monster.escritorio.modelo.RespuestaTransferencia;
import ec.edu.monster.escritorio.util.ExcepcionServicio;
import ec.edu.monster.escritorio.util.Formato;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Pestaña de operaciones (CU-05 a CU-07): depósito, retiro y transferencia.
 *
 * <p>La operación se hace en segundo plano, con {@link SwingWorker}, y los
 * importes se muestran con dos decimales, como en la base de datos.
 *
 * <p>Los errores se muestran tal como los entrega el servidor: el código y el
 * mensaje, con el formato {@code [CODIGO] mensaje}.
 */
public class PanelOperacion extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Modo depósito. */
    public static final String MODO_DEPOSITO = "Deposito";

    /** Modo retiro. */
    public static final String MODO_RETIRO = "Retiro";

    /** Modo transferencia. */
    public static final String MODO_TRANSFERENCIA = "Transferencia";


    private final ControladorMovimientos controlador;
    private final JComboBox<String> selectorModo =
            new JComboBox<>(new String[] {MODO_DEPOSITO, MODO_RETIRO, MODO_TRANSFERENCIA});
    private final JTextField campoCuenta = new JTextField(14);
    private final JTextField campoCuentaDestino = new JTextField(14);
    private final JTextField campoMonto = new JTextField(10);
    private final JLabel etiquetaDestino = new JLabel("Cuenta destino");
    private final JButton botonEjecutar = new JButton("Ejecutar");
    private final JLabel etiquetaEstado = new JLabel(" ");

    /**
     * @param controlador controlador de movimientos, obligatorio
     */
    public PanelOperacion(ControladorMovimientos controlador) {
        super(new BorderLayout(0, 12));
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de movimientos es obligatorio");
        }
        this.controlador = controlador;
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(armarFormulario(), BorderLayout.NORTH);
        add(armarEstado(), BorderLayout.CENTER);
        selectorModo.addActionListener(evento -> mostrarDestino());
        botonEjecutar.addActionListener(evento -> ejecutar());
        mostrarDestino();
    }

    /**
     * Arma el formulario de la operación.
     *
     * @return panel del formulario
     */
    private JPanel armarFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        selectorModo.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        campoCuenta.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        campoCuentaDestino.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        campoMonto.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        etiquetaDestino.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        etiquetaDestino.setForeground(Tema.TEXTO);

        botonEjecutar.setBackground(Tema.ACENTO);
        botonEjecutar.setForeground(Color.WHITE);
        botonEjecutar.setFocusPainted(false);
        botonEjecutar.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(0, 0, 6, 8);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.gridx = 0;
        restricciones.gridy = 0;
        panel.add(new JLabel("Operación"), restricciones);

        restricciones.gridx = 1;
        panel.add(selectorModo, restricciones);

        restricciones.gridx = 0;
        restricciones.gridy = 1;
        panel.add(new JLabel("Cuenta"), restricciones);

        restricciones.gridx = 1;
        panel.add(campoCuenta, restricciones);

        restricciones.gridx = 0;
        restricciones.gridy = 2;
        panel.add(etiquetaDestino, restricciones);

        restricciones.gridx = 1;
        panel.add(campoCuentaDestino, restricciones);

        restricciones.gridx = 0;
        restricciones.gridy = 3;
        panel.add(new JLabel("Monto"), restricciones);

        restricciones.gridx = 1;
        panel.add(campoMonto, restricciones);

        restricciones.gridx = 1;
        restricciones.gridy = 4;
        restricciones.insets = new Insets(6, 0, 0, 0);
        panel.add(botonEjecutar, restricciones);
        return panel;
    }

    /**
     * Arma la línea de estado.
     *
     * @return panel del mensaje
     */
    private JPanel armarEstado() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        etiquetaEstado.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        etiquetaEstado.setForeground(Tema.TEXTO);
        panel.add(etiquetaEstado);
        return panel;
    }

    /**
     * Muestra el campo de cuenta destino solo en la transferencia.
     */
    private void mostrarDestino() {
        boolean esTransferencia = MODO_TRANSFERENCIA.equals(selectorModo.getSelectedItem());
        etiquetaDestino.setVisible(esTransferencia);
        campoCuentaDestino.setVisible(esTransferencia);
        revalidate();
        repaint();
    }

    /**
     * Ejecuta la operación elegida, con el monto escrito.
     */
    public void ejecutar() {
        String modo = selectorModo.getSelectedItem() == null
                ? MODO_DEPOSITO : selectorModo.getSelectedItem().toString();
        String cuenta = campoCuenta.getText().trim();
        if (cuenta.isEmpty()) {
            mostrarEstado("Escriba el código de la cuenta.", Tema.ERROR);
            return;
        }
        String destino = campoCuentaDestino.getText().trim();
        if (MODO_TRANSFERENCIA.equals(modo) && destino.isEmpty()) {
            mostrarEstado("Escriba el código de la cuenta destino.", Tema.ERROR);
            return;
        }
        BigDecimal monto = interpretarMonto(campoMonto.getText());
        if (monto == null) {
            mostrarEstado(Formato.resultado("MON-001",
                    "El monto debe ser mayor que cero y con máximo dos decimales"), Tema.ERROR);
            return;
        }
        botonEjecutar.setEnabled(false);
        mostrarEstado("Procesando...", Tema.TEXTO_SUAVE);
        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() {
                if (MODO_DEPOSITO.equals(modo)) {
                    return textoMovimiento(controlador.depositar(cuenta, monto));
                }
                if (MODO_RETIRO.equals(modo)) {
                    return textoMovimiento(controlador.retirar(cuenta, monto));
                }
                return textoTransferencia(controlador.transferir(cuenta, destino, monto));
            }

            @Override
            protected void done() {
                botonEjecutar.setEnabled(true);
                try {
                    mostrarEstado(get(), Tema.TEXTO);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    mostrarEstado(Formato.resultado(ExcepcionServicio.CODIGO, ExcepcionServicio.MENSAJE),
                            Tema.ERROR);
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    mostrarEstado(causa instanceof ExcepcionServicio
                            ? causa.getMessage()
                            : Formato.resultado(ExcepcionServicio.CODIGO, ExcepcionServicio.MENSAJE),
                            Tema.ERROR);
                }
            }
        }.execute();
    }

    /**
     * Arma el texto del resultado de un depósito o de un retiro.
     *
     * @param respuesta respuesta del servidor
     * @return el texto a mostrar
     */
    private static String textoMovimiento(RespuestaMovimiento respuesta) {
        if (!"OK".equals(respuesta.getEstado())) {
            return Formato.resultado(respuesta.getCodigo(), respuesta.getMensaje());
        }
        return "Operación realizada. Saldo nuevo: " + Formato.monto(respuesta.getSaldoNuevo())
                + ", costo: " + Formato.monto(respuesta.getCostoAplicado())
                + ", ITF: " + Formato.monto(respuesta.getItfAplicado());
    }

    /**
     * Arma el texto del resultado de una transferencia.
     *
     * @param respuesta respuesta del servidor
     * @return el texto a mostrar
     */
    private static String textoTransferencia(RespuestaTransferencia respuesta) {
        if (!"OK".equals(respuesta.getEstado())) {
            return Formato.resultado(respuesta.getCodigo(), respuesta.getMensaje());
        }
        return "Transferencia realizada. Saldo origen: " + Formato.monto(respuesta.getSaldoOrigen())
                + ", saldo destino: " + Formato.monto(respuesta.getSaldoDestino())
                + ", ITF: " + Formato.monto(respuesta.getItfAplicado());
    }

    /**
     * Convierte el texto escrito en un número. Las reglas de monto (mayor que
     * cero, máximo dos decimales) las valida el servidor, no la vista.
     *
     * @param texto texto escrito
     * @return el número sin redondear, o {@code null} si no es un número
     */
    public static BigDecimal interpretarMonto(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim().replace(',', '.');
        if (limpio.isEmpty()) {
            return null;
        }
        BigDecimal importe;
        try {
            importe = new BigDecimal(limpio);
        } catch (NumberFormatException e) {
            return null;
        }
        return importe;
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
