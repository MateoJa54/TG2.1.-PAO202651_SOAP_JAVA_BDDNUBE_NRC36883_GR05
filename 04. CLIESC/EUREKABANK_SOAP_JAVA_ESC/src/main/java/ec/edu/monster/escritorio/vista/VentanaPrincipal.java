package ec.edu.monster.escritorio.vista;

import ec.edu.monster.escritorio.controlador.ControladorAutenticacion;
import ec.edu.monster.escritorio.controlador.ControladorCostos;
import ec.edu.monster.escritorio.controlador.ControladorCuentas;
import ec.edu.monster.escritorio.controlador.ControladorMovimientos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

/**
 * Ventana principal del cliente de escritorio: las pestañas con las
 * operaciones del banco.
 *
 * <p>Se abre cuando el empleado ya se autenticó. Cada pestaña recibe su
 * controlador y trabaja por su cuenta, sin lógica de negocio.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Título de la ventana. */
    public static final String TITULO = "EUREKABANK";

    private final JTabbedPane pestanas = new JTabbedPane();

    /**
     * @param autenticacion   controlador que cierra la sesion, obligatorio
     * @param cuentas         controlador de cuentas, obligatorio
     * @param movimientos     controlador de movimientos, obligatorio
     * @param costos          controlador de costos, obligatorio
     * @param alCerrarSesion  accion que vuelve al inicio de sesion, obligatoria
     */
    public VentanaPrincipal(ControladorAutenticacion autenticacion, ControladorCuentas cuentas,
            ControladorMovimientos movimientos, ControladorCostos costos,
            Runnable alCerrarSesion) {
        super(TITULO);
        if (autenticacion == null || cuentas == null || movimientos == null || costos == null
                || alCerrarSesion == null) {
            throw new IllegalArgumentException("Los controladores y la accion de cierre son obligatorios");
        }
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 480));
        setSize(820, 600);
        setLocationRelativeTo(null);

        pestanas.addTab("Cuentas", new PanelCuentas(cuentas));
        pestanas.addTab("Movimientos", new PanelMovimientos(movimientos));
        pestanas.addTab("Operación", new PanelOperacion(movimientos));
        pestanas.addTab("Costos", new PanelCostos(costos));
        pestanas.setBackground(Tema.SUPERFICIE);
        pestanas.setForeground(Tema.NAVY);
        pestanas.setFont(Tema.fuenteNegrita(Tema.TAMANO_TEXTO));

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Tema.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        contenido.add(pestanas, BorderLayout.CENTER);
        contenido.add(barraInferior(autenticacion, alCerrarSesion), BorderLayout.SOUTH);
        setContentPane(contenido);
    }

    /**
     * Barra inferior con el boton de cerrar sesion. La llamada al servidor se
     * hace en segundo plano, y al terminar se vuelve al inicio de sesion.
     *
     * @param autenticacion  controlador que cierra la sesion
     * @param alCerrarSesion accion que vuelve al inicio de sesion
     * @return el panel con el boton
     */
    private static JPanel barraInferior(ControladorAutenticacion autenticacion,
            Runnable alCerrarSesion) {
        JButton cerrar = new JButton("Cerrar sesión");
        cerrar.addActionListener(evento -> {
            cerrar.setEnabled(false);
            new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground() {
                    autenticacion.cerrarSesion();
                    return null;
                }

                @Override
                protected void done() {
                    alCerrarSesion.run();
                }
            }.execute();
        });
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        barra.setBackground(Tema.FONDO);
        barra.add(cerrar);
        return barra;
    }

    /**
     * @return las pestañas de la ventana
     */
    public JTabbedPane getPestanas() {
        return pestanas;
    }
}
