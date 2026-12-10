package ec.edu.monster.escritorio.vista;

import ec.edu.monster.escritorio.controlador.ControladorCostos;
import ec.edu.monster.escritorio.modelo.RespuestaCostos;
import ec.edu.monster.escritorio.util.ExcepcionServicio;
import ec.edu.monster.escritorio.util.Formato;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Pestaña de costos de mantenimiento (CU-08).
 *
 * <p>Muestra la proyección que hace el servidor: saldo actual, costo de
 * mantenimiento, costo por movimiento, interés proyectado, límite de
 * mantenimiento y operaciones sin costo.
 *
 * <p>La consulta se hace en segundo plano, con {@link SwingWorker}, y los
 * importes se muestran con dos decimales, como en la base de datos.
 *
 * <p>Los errores se muestran tal como los entrega el servidor: el código y el
 * mensaje, con el formato {@code [CODIGO] mensaje}.
 */
public class PanelCostos extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorCostos controlador;
    private final JTextField campoCuenta = new JTextField(14);
    private final JButton botonConsultar = new JButton("Consultar");
    private final JLabel etiquetaEstado = new JLabel(" ");

    private final JLabel valorSaldo = new JLabel(" ");
    private final JLabel valorMantenimiento = new JLabel(" ");
    private final JLabel valorMovimiento = new JLabel(" ");
    private final JLabel valorInteres = new JLabel(" ");
    private final JLabel valorLimite = new JLabel(" ");
    private final JLabel valorOperaciones = new JLabel(" ");

    /**
     * @param controlador controlador de costos, obligatorio
     */
    public PanelCostos(ControladorCostos controlador) {
        super(new BorderLayout(0, 12));
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de costos es obligatorio");
        }
        this.controlador = controlador;
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(armarBuscador(), BorderLayout.NORTH);
        add(armarDetalle(), BorderLayout.CENTER);
        add(armarEstado(), BorderLayout.SOUTH);
    }

    /**
     * Arma el campo de la cuenta y el botón de consulta.
     *
     * @return panel del buscador
     */
    private JPanel armarBuscador() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JLabel etiqueta = new JLabel("Código de la cuenta");
        etiqueta.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        etiqueta.setForeground(Tema.TEXTO);

        campoCuenta.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        campoCuenta.setForeground(Tema.TEXTO);
        campoCuenta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        campoCuenta.setPreferredSize(new Dimension(200, 32));

        botonConsultar.setBackground(Tema.ACENTO);
        botonConsultar.setForeground(Color.WHITE);
        botonConsultar.setFocusPainted(false);
        botonConsultar.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        botonConsultar.addActionListener(evento -> consultarCostos());
        campoCuenta.addActionListener(evento -> consultarCostos());

        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(0, 0, 0, 8);
        restricciones.anchor = GridBagConstraints.WEST;
        panel.add(etiqueta, restricciones);

        restricciones.gridx = 1;
        panel.add(campoCuenta, restricciones);

        restricciones.gridx = 2;
        restricciones.insets = new Insets(0, 0, 0, 0);
        panel.add(botonConsultar, restricciones);
        return panel;
    }

    /**
     * Arma la proyección de costos.
     *
     * @return panel con el detalle
     */
    private JPanel armarDetalle() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 4, 4, 12);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.gridx = 0;
        restricciones.gridy = 0;
        panel.add(etiqueta("Saldo actual"), restricciones);
        restricciones.gridx = 1;
        panel.add(valorSaldo, restricciones);

        restricciones.gridy = 1;
        restricciones.gridx = 0;
        panel.add(etiqueta("Costo de mantenimiento"), restricciones);
        restricciones.gridx = 1;
        panel.add(valorMantenimiento, restricciones);

        restricciones.gridy = 2;
        restricciones.gridx = 0;
        panel.add(etiqueta("Costo por movimiento"), restricciones);
        restricciones.gridx = 1;
        panel.add(valorMovimiento, restricciones);

        restricciones.gridy = 3;
        restricciones.gridx = 0;
        panel.add(etiqueta("Interés proyectado"), restricciones);
        restricciones.gridx = 1;
        panel.add(valorInteres, restricciones);

        restricciones.gridy = 4;
        restricciones.gridx = 0;
        panel.add(etiqueta("Límite de mantenimiento"), restricciones);
        restricciones.gridx = 1;
        panel.add(valorLimite, restricciones);

        restricciones.gridy = 5;
        restricciones.gridx = 0;
        panel.add(etiqueta("Operaciones sin costo"), restricciones);
        restricciones.gridx = 1;
        panel.add(valorOperaciones, restricciones);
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
        etiquetaEstado.setForeground(Tema.ERROR);
        panel.add(etiquetaEstado);
        return panel;
    }

    /**
     * @param texto texto de la etiqueta
     * @return la etiqueta de un dato
     */
    private JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        etiqueta.setForeground(Tema.TEXTO);
        return etiqueta;
    }

    /**
     * Consulta la proyección de costos de la cuenta escrita.
     */
    public void consultarCostos() {
        String cuenta = campoCuenta.getText().trim();
        if (cuenta.isEmpty()) {
            mostrarEstado("Escriba el código de la cuenta.", Tema.ERROR);
            return;
        }
        botonConsultar.setEnabled(false);
        mostrarEstado("Consultando...", Tema.TEXTO_SUAVE);
        new SwingWorker<RespuestaCostos, Void>() {

            @Override
            protected RespuestaCostos doInBackground() {
                return controlador.consultarCostos(cuenta);
            }

            @Override
            protected void done() {
                botonConsultar.setEnabled(true);
                try {
                    RespuestaCostos respuesta = get();
                    if (!"OK".equals(respuesta.getEstado())) {
                        mostrarEstado(Formato.resultado(respuesta.getCodigo(), respuesta.getMensaje()),
                                Tema.ERROR);
                        return;
                    }
                    llenarDetalle(respuesta);
                    mostrarEstado("Costos de mantenimiento de la cuenta "
                            + Formato.texto(cuenta), Tema.TEXTO);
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
     * Pone la proyección en las etiquetas.
     *
     * @param respuesta respuesta del servidor
     */
    private void llenarDetalle(RespuestaCostos respuesta) {
        valorSaldo.setText(Formato.monto(respuesta.getSaldoActual()));
        valorMantenimiento.setText(Formato.monto(respuesta.getCostoMantenimiento()));
        valorMovimiento.setText(Formato.monto(respuesta.getCostoMovimiento()));
        valorInteres.setText(Formato.monto(respuesta.getInteresProyectado()));
        valorLimite.setText(Formato.monto(respuesta.getLimiteMantenimiento()));
        valorOperaciones.setText(Formato.entero(respuesta.getOperacionesSinCosto()));
        for (JLabel valor : new JLabel[] {valorSaldo, valorMantenimiento, valorMovimiento,
                valorInteres, valorLimite, valorOperaciones}) {
            valor.setFont(Tema.fuenteNegrita(Tema.TAMANO_TEXTO));
            valor.setForeground(Tema.NAVY);
        }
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
