package Controlador;

import Vista.VistaActividad;
import Vista.VistaInicio;
import Vista.VistaInscripciones;
import Vista.VistaMensajes;
import Vista.VistaMonitor;
import Vista.VistaPrincipal;
import Vista.VistaSocio;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JPanel;
import org.hibernate.SessionFactory;

/**
 * Controlador principal de la aplicación.
 *
 * <p>
 * Se encarga de gestionar la navegación entre los distintos módulos: monitores,
 * socios, actividades e inscripciones. Controla la ventana principal
 * {@link VistaPrincipal}, gestiona los eventos de menús y botones, y coordina
 * la inicialización de todos los controladores secundarios.</p>
 *
 * <h2>Responsabilidades</h2>
 * <ul>
 * <li>Inicializar las vistas principales de la aplicación.</li>
 * <li>Crear y mantener los controladores de cada módulo.</li>
 * <li>Gestionar la transición entre paneles usando {@link CardLayout}.</li>
 * <li>Encargarse de la salida segura de la aplicación.</li>
 * </ul>
 *
 * Implementa {@link ActionListener} para recibir y gestionar los eventos del
 * menú principal.
 */
public class ControladorPrincipal implements ActionListener {

    ControladorSocio controladorSocio;
    ControladorMonitor controladorMonitor;
    ControladorActividad controladorActividad;
    ControladorUtilidades controladorUtilidades;
    ControladorModificacion controladorModificacion;

    private final VistaMensajes vistaMensajes;
    private final VistaPrincipal vistaPrincipal;
    private final VistaInicio vistaInicio;
    private final VistaMonitor vistaMonitor;
    private final VistaSocio vistaSocio;
    private final VistaActividad vistaActividad;
    private final VistaInscripciones vistaInscripciones;

    /**
     * Crea el controlador principal de la aplicación.
     *
     * <p>
     * Este constructor inicializa:
     * <ul>
     * <li>Todas las vistas principales</li>
     * <li>Todos los controladores secundarios</li>
     * <li>La configuración del contenedor principal con {@link CardLayout}</li>
     * <li>La pantalla inicial de la aplicación</li>
     * </ul>
     *
     * @param sessionFactory la fábrica de sesiones Hibernate usada por todos
     * los módulos de la aplicación
     */
    public ControladorPrincipal(SessionFactory sessionFactory) {

        vistaMensajes = new VistaMensajes();
        vistaPrincipal = new VistaPrincipal();
        vistaInicio = new VistaInicio();
        vistaMonitor = new VistaMonitor();
        vistaSocio = new VistaSocio();
        vistaActividad = new VistaActividad();
        vistaInscripciones = new VistaInscripciones(vistaPrincipal, true);

        controladorSocio = new ControladorSocio(sessionFactory, vistaSocio);
        controladorMonitor = new ControladorMonitor(sessionFactory, vistaMonitor);
        controladorActividad = new ControladorActividad(sessionFactory, vistaActividad);
        controladorUtilidades = new ControladorUtilidades(sessionFactory, vistaInscripciones);
        controladorModificacion = new ControladorModificacion(sessionFactory);

        addListeners();

        vistaPrincipal.setBounds(400, 300, 1200, 600);
        vistaPrincipal.getContentPane().setLayout(new CardLayout());
        vistaPrincipal.setLocationRelativeTo(null);
        vistaPrincipal.setResizable(false);

        vistaPrincipal.add(vistaInicio, "Inicio");
        vistaPrincipal.add(vistaMonitor, "Monitor");
        vistaPrincipal.add(vistaSocio, "Socio");
        vistaPrincipal.add(vistaActividad, "Actividad");

        muestraPanel(vistaInicio);
        vistaPrincipal.setVisible(true);
    }

    /**
     * Registra los listeners de acción para los botones del menú principal.
     */
    private void addListeners() {
        vistaPrincipal.pag_principal.addActionListener(this);
        vistaPrincipal.mon.addActionListener(this);
        vistaPrincipal.BotonGestionSoc.addActionListener(this);
        vistaPrincipal.BotonGestionAct.addActionListener(this);
        vistaPrincipal.BotonInscripciones.addActionListener(this);
        vistaPrincipal.sal.addActionListener(this);
        vistaPrincipal.ModificacionMonitor.addActionListener(this);
        vistaPrincipal.ModificacionSocio.addActionListener(this);
    }

    /**
     * Maneja los eventos generados desde el menú de la vista principal.
     *
     * <p>
     * Cada acción del menú activa el módulo correspondiente o ejecuta una
     * función concreta como cargar tablas o salir de la aplicación.</p>
     *
     * @param e el evento disparado por un botón del menú
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        switch (e.getActionCommand()) {
            case "Volver a la pag principal":
                muestraPanel(vistaInicio);
                break;
            case "Gestion de Monitores":
                muestraPanel(vistaMonitor);
                controladorMonitor.actualizarTablaMonitores();
                break;
            case "Gestion de Socios":
                muestraPanel(vistaSocio);
                controladorSocio.actualizarTablaSocios();
                break;
            case "Gestion de Actividades":
                muestraPanel(vistaActividad);
                controladorActividad.actualizarTablaActividades();
                break;
            case "Inscripciones":
                controladorUtilidades.inscripciones();
                break;
            case "info. Actividades - Monitor":
                controladorModificacion.lanzaMon();
                break;
            case "info. Inscripciones - Socio":
                controladorModificacion.lanzaSoc();
                break;
            case "Salir":
                vistaMensajes.Mensaje(null, "info", "Salida correcta de la aplicación");
                vistaPrincipal.dispose();
                System.exit(0);
                break;
        }
    }

    /**
     * Cambia el panel visible en la ventana principal.
     *
     * <p>
     * Usa el mecanismo de ocultar/mostrar paneles debido a que las vistas no
     * utilizan directamente el intercambio del {@link CardLayout}.
     *
     * @param panel nombre del panel a mostrar:
     * <ul>
     * <li>"Inicio"</li>
     * <li>"Monitor"</li>
     * <li>"Socio"</li>
     * <li>"Actividad"</li>
     * </ul>
     */
    private void muestraPanel(JPanel panel) {
    
                vistaInicio.setVisible(false);
                vistaMonitor.setVisible(false);
                vistaSocio.setVisible(false);
                vistaActividad.setVisible(false);
                panel.setVisible(true);
    }
}
