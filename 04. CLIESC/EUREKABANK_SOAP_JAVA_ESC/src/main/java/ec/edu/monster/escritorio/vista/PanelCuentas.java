package ec.edu.monster.escritorio.vista;

import ec.edu.monster.escritorio.controlador.ControladorCuentas;
import ec.edu.monster.escritorio.modelo.CuentaDTO;
import ec.edu.monster.escritorio.modelo.RespuestaCuentas;
import ec.edu.monster.escritorio.util.ExcepcionServicio;
import ec.edu.monster.escritorio.util.Formato;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
 * Pantalla de cuentas (CU-03): listado de las cuentas de un cliente.
 *
 * <p>La consulta al servidor se hace en segundo plano, con
 * {@link SwingWorker}, para que la ventana no se congele mientras espera.
 *
 * <p>Los errores se muestran tal como los entrega el servidor: el código y el
 * mensaje, con el formato {@code [CODIGO] mensaje}.
 */
public class PanelCuentas extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorCuentas controlador;
    private final JTextField campoCedula = new JTextField(12);
    private final JButton botonBuscar = new JButton("Buscar");
    private final JLabel etiquetaEstado = new JLabel(" ");
    private final ModeloTabla modelo = new ModeloTabla(
            new String[] {"Código", "Moneda", "Saldo", "Estado"});
    private final JTable tabla = new JTable(modelo);

    /**
     * @param controlador controlador de cuentas, obligatorio
     */
    public PanelCuentas(ControladorCuentas controlador) {
        super(new BorderLayout(0, 12));
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de cuentas es obligatorio");
        }
        this.controlador = controlador;
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(armarBuscador(), BorderLayout.NORTH);
        add(armarTabla(), BorderLayout.CENTER);
        add(etiquetaEstado, BorderLayout.SOUTH);
        botonBuscar.addActionListener(evento -> buscar());
        campoCedula.addActionListener(evento -> buscar());
    }

    /**
     * Arma la fila con el campo de cédula y el botón de búsqueda.
     *
     * @return panel del buscador
     */
    private JPanel armarBuscador() {
        JPanel buscador = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buscador.setOpaque(false);
        JLabel etiqueta = new JLabel("Cédula del cliente");
        etiqueta.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        etiqueta.setForeground(Tema.TEXTO);
        campoCedula.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        botonBuscar.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        botonBuscar.setBackground(Tema.ACENTO);
        botonBuscar.setForeground(Color.WHITE);
        botonBuscar.setFocusPainted(false);
        botonBuscar.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        buscador.add(etiqueta);
        buscador.add(campoCedula);
        buscador.add(botonBuscar);
        return buscador;
    }

    /**
     * Arma la tabla de cuentas.
     *
     * @return panel con la tabla
     */
    private JPanel armarTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        tabla.setBackground(Tema.SUPERFICIE);
        tabla.setForeground(Tema.TEXTO);
        tabla.setFont(Tema.fuente(Tema.TAMANO_TEXTO));
        tabla.setRowHeight(24);
        tabla.setSelectionBackground(Tema.ACENTO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setGridColor(Tema.BORDE);
        tabla.getTableHeader().setFont(Tema.fuenteNegrita(Tema.TAMANO_TEXTO));
        tabla.getTableHeader().setBackground(Tema.NAVY);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        tabla.setPreferredSize(new Dimension(640, 320));

        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        panel.add(desplazamiento, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Busca las cuentas del cliente con la cédula escrita y las muestra.
     */
    public void buscar() {
        String cedula = campoCedula.getText().trim();
        botonBuscar.setEnabled(false);
        mostrarEstado("Consultando...", Tema.TEXTO_SUAVE);
        new SwingWorker<RespuestaCuentas, Void>() {

            @Override
            protected RespuestaCuentas doInBackground() {
                return controlador.listarCuentas(cedula);
            }

            @Override
            protected void done() {
                botonBuscar.setEnabled(true);
                try {
                    RespuestaCuentas respuesta = get();
                    if (!"OK".equals(respuesta.getEstado())) {
                        mostrarEstado(Formato.resultado(respuesta.getCodigo(), respuesta.getMensaje()),
                                Tema.ERROR);
                        return;
                    }
                    llenarTabla(respuesta.getCuentas());
                    List<CuentaDTO> cuentas = respuesta.getCuentas();
                    int cantidad = cuentas == null ? 0 : cuentas.size();
                    mostrarEstado(cantidad == 0
                            ? "El cliente no tiene cuentas registradas."
                            : "Cuentas de " + Formato.texto(respuesta.getNombreCliente())
                                    + ": " + cantidad, Tema.TEXTO);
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
     * Pone las cuentas en la tabla con los importes ya formateados.
     *
     * @param cuentas cuentas que devolvió el servidor
     */
    private void llenarTabla(List<CuentaDTO> cuentas) {
        modelo.setRowCount(0);
        if (cuentas == null) {
            return;
        }
        for (CuentaDTO cuenta : cuentas) {
            modelo.addRow(new Object[] {
                    Formato.texto(cuenta.getCodigo()),
                    Formato.texto(cuenta.getDescripcionMoneda()),
                    Formato.monto(cuenta.getSaldo()),
                    Formato.texto(cuenta.getEstado())});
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
     * Tabla que solo se lee: los datos los pone el servidor, no la persona.
     */
    private static final class ModeloTabla extends DefaultTableModel {

        private static final long serialVersionUID = 1L;

        private ModeloTabla(String[] columnas) {
            super(columnas, 0);
        }

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    }
}
