package ec.edu.monster.escritorio.vista;

import ec.edu.monster.escritorio.controlador.ControladorMovimientos;
import ec.edu.monster.escritorio.modelo.MovimientoDTO;
import ec.edu.monster.escritorio.modelo.RespuestaMovimientos;
import ec.edu.monster.escritorio.util.ExcepcionServicio;
import ec.edu.monster.escritorio.util.Formato;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Pestaña de movimientos (CU-04): consulta el libro de movimientos de una
 * cuenta.
 *
 * <p>La consulta se hace en segundo plano, con {@link SwingWorker}, y los
 * importes se muestran con dos decimales, como en la base de datos.
 *
 * <p>Los errores se muestran tal como los entrega el servidor: el código y el
 * mensaje, con el formato {@code [CODIGO] mensaje}.
 */
public class PanelMovimientos extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Columnas de la tabla de movimientos. */
    private static final String[] COLUMNAS = {"Numero", "Fecha", "Tipo", "Importe"};

    private final ControladorMovimientos controlador;
    private final JTextField campoCuenta = new JTextField(14);
    private final JButton botonConsultar = new JButton("Consultar");
    private final JLabel etiquetaEstado = new JLabel(" ");
    private final ModeloTabla modelo = new ModeloTabla(COLUMNAS);
    private final JTable tabla = new JTable(modelo);

    /**
     * @param controlador controlador de movimientos, obligatorio
     */
    public PanelMovimientos(ControladorMovimientos controlador) {
        super(new BorderLayout(0, 12));
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de movimientos es obligatorio");
        }
        this.controlador = controlador;
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(armarBuscador(), BorderLayout.NORTH);
        add(armarTabla(), BorderLayout.CENTER);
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
        botonConsultar.addActionListener(evento -> consultarMovimientos());
        campoCuenta.addActionListener(evento -> consultarMovimientos());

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
     * Arma la tabla de movimientos.
     *
     * @return panel con la tabla
     */
    private JScrollPane armarTabla() {
        tabla.setBackground(Tema.SUPERFICIE);
        tabla.setForeground(Tema.TEXTO);
        tabla.setGridColor(Tema.BORDE);
        tabla.setSelectionBackground(Tema.ACENTO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setFont(Tema.fuenteNegrita(Tema.TAMANO_TEXTO));
        tabla.getTableHeader().setBackground(Tema.SUPERFICIE);
        tabla.getTableHeader().setForeground(Tema.NAVY);
        JScrollPane panel = new JScrollPane(tabla);
        panel.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        panel.setBackground(Tema.SUPERFICIE);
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
     * Consulta los movimientos de la cuenta escrita y los muestra en la
     * tabla.
     */
    public void consultarMovimientos() {
        String cuenta = campoCuenta.getText().trim();
        if (cuenta.isEmpty()) {
            mostrarEstado("Escriba el código de la cuenta.", Tema.ERROR);
            return;
        }
        botonConsultar.setEnabled(false);
        mostrarEstado("Consultando...", Tema.TEXTO_SUAVE);
        new SwingWorker<RespuestaMovimientos, Void>() {

            @Override
            protected RespuestaMovimientos doInBackground() {
                return controlador.consultarMovimientos(cuenta);
            }

            @Override
            protected void done() {
                botonConsultar.setEnabled(true);
                try {
                    RespuestaMovimientos respuesta = get();
                    if (!"OK".equals(respuesta.getEstado())) {
                        mostrarEstado(Formato.resultado(respuesta.getCodigo(), respuesta.getMensaje()), Tema.ERROR);
                        return;
                    }
                    llenarTabla(respuesta.getMovimientos());
                    mostrarEstado("Movimientos de la cuenta " + Formato.texto(respuesta.getCuenta()), Tema.TEXTO);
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
     * Pone los movimientos recibidos en la tabla.
     *
     * @param movimientos movimientos de la cuenta
     */
    private void llenarTabla(List<MovimientoDTO> movimientos) {
        modelo.setRowCount(0);
        if (movimientos == null || movimientos.isEmpty()) {
            return;
        }
        for (MovimientoDTO movimiento : movimientos) {
            modelo.addRow(new Object[] {
                    Formato.entero(movimiento.getNumero()),
                    Formato.texto(movimiento.getFecha()),
                    Formato.texto(movimiento.getTipoCodigo()) + " " + Formato.texto(movimiento.getTipoDescripcion()),
                    Formato.monto(movimiento.getImporte())});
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

    /**
     * Modelo de tabla que no deja editar las celdas: los datos vienen del
     * servidor y solo se muestran.
     */
    private static final class ModeloTabla extends DefaultTableModel {

        private static final long serialVersionUID = 1L;

        /**
         * @param columnas nombres de las columnas
         */
        private ModeloTabla(String[] columnas) {
            super(columnas, 0);
        }

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    }
}
