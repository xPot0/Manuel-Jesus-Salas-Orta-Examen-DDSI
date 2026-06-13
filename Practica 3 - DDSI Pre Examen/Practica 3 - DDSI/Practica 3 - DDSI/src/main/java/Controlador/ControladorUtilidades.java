package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaInscripciones;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Set;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador de utilidades para la gestión de inscripciones de {@link Socio}
 * en {@link Actividad}.
 *
 * <p>
 * Se encarga de:</p>
 * <ul>
 * <li>Cargar el combo de socios y las listas de actividades (inscritas / no
 * inscritas).</li>
 * <li>Inscribir y desinscribir a un socio en actividades mediante transacciones
 * Hibernate.</li>
 * <li>Refrescar la UI (listas de {@code JList}) después de cada operación.</li>
 * </ul>
 *
 * <h2>Acciones gestionadas</h2>
 * <ul>
 * <li>"Dar de Alta": inscribe al socio seleccionado en la actividad
 * elegida.</li>
 * <li>"Dar de Baja": desinscribe al socio seleccionado de la actividad
 * elegida.</li>
 * <li>"Cerrar": cierra el diálogo de inscripciones.</li>
 * <li>Cambio en el combo de socios: recarga automáticamente ambas listas.</li>
 * </ul>
 */
public class ControladorUtilidades implements ActionListener {

    private final SessionFactory sessionFactory;
    private final VistaInscripciones vInscripciones;

    // Modelos para gestionar los datos visuales de las dos listas (JList)
    private DefaultListModel<Actividad> modeloInscritas;
    private DefaultListModel<Actividad> modeloNoInscritas;

    /**
     * Crea el controlador de utilidades de inscripción.
     *
     * <p>
     * Inicializa modelos de datos, los vincula a las {@code JList} de la vista
     * y registra los listeners necesarios (botones y combo de socios).</p>
     *
     * @param sessionFactory fábrica de sesiones de Hibernate (no nula)
     * @param vInscripciones vista de inscripciones modal (no nula)
     */
    public ControladorUtilidades(SessionFactory sessionFactory, VistaInscripciones vInscripciones) {
        this.sessionFactory = sessionFactory;
        this.vInscripciones = vInscripciones;

        // Inicializamos los modelos de datos vacíos
        modeloInscritas = new DefaultListModel<>();
        modeloNoInscritas = new DefaultListModel<>();

        // Conectamos esos modelos a las listas visuales de la ventana
        this.vInscripciones.listaActividadesInscritas.setModel(modeloInscritas);
        this.vInscripciones.listaActividadesNoInscritas.setModel(modeloNoInscritas);

        addListeners();
    }

    /**
     * Registra los listeners de los botones y el combo de socios.
     * <p>
     * Cuando cambia el socio seleccionado, se recargan las listas
     * automáticamente.</p>
     */
    private void addListeners() {
        vInscripciones.BotonAlta.addActionListener(this);
        vInscripciones.BotonBaja.addActionListener(this);
        vInscripciones.BotonCerrar.addActionListener(this);

        // Listener especial para el Desplegable de Socios
        // Cuando el usuario cambia de socio, recargamos las listas automáticamente
        vInscripciones.sociosInput.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarListas();
            }
        });
    }

    /**
     * Maneja los eventos de acción de la vista de inscripciones.
     *
     * @param e evento que describe la acción disparada
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "Dar de Alta":
                moverActividad(true); // true = Mover de Derecha a Izquierda (Inscribir)
                break;
            case "Dar de Baja":
                moverActividad(false); // false = Mover de Izquierda a Derecha (Borrar)
                break;
            case "Cerrar":
                vInscripciones.dispose();
                break;
        }
    }

    /**
     * Carga en el combo de la vista todos los socios disponibles.
     * <p>
     * Limpia previamente el combo para evitar duplicados.</p>
     */
    private void cargarSocios() {
        // Borramos lo que hubiera antes para no duplicar
        vInscripciones.sociosInput.removeAllItems();

        Session sesion = sessionFactory.openSession();
        try {
            List<Socio> socios = new SocioDAO().listaSocios(sesion);

            // Añadimos cada objeto Socio al desplegable
            for (Socio s : socios) {
                vInscripciones.sociosInput.addItem(s);
            }
        } catch (Exception ex) {
            System.out.println("Error al cargar socios: " + ex.getMessage());
        } finally {
            sesion.close();
        }
    }

    /**
     * Carga y clasifica las actividades en dos listas:
     * <ul>
     * <li>Inscritas: actividades en las que ya participa el socio
     * seleccionado.</li>
     * <li>No inscritas: resto de actividades disponibles.</li>
     * </ul>
     * <p>
     * Si no hay socio seleccionado, no realiza ninguna acción.</p>
     */
    private void cargarListas() {
        // Limpiamos las listas visuales
        modeloInscritas.clear();
        modeloNoInscritas.clear();

        // Obtenemos qué socio está seleccionado en el desplegable
        Socio socioSeleccionado = (Socio) vInscripciones.sociosInput.getSelectedItem();

        // Si no hay socio seleccionado (ej: lista vacía), no hacemos nada
        if (socioSeleccionado == null) {
            return;
        }

        Session sesion = sessionFactory.openSession();
        try {
            // Recuperamos al socio CON sus actividades
            Socio socioCompleto = new SocioDAO().numSocio(sesion, socioSeleccionado.getNumeroSocio());

            // Obtenemos el conjunto de actividades en las que YA está apuntado
            Set<Actividad> misActividades = socioCompleto.getActividades();

            // Recuperamos TODAS las actividades que existen en el gimnasio
            List<Actividad> todasLasActividades = new ActividadDAO().listaActividades(sesion);

            // Clasificación: ¿Dónde va cada actividad?
            for (Actividad a : todasLasActividades) {
                if (contieneActividad(misActividades, a)) {
                    // Si ya la tiene --> A la lista de INSCRITAS (Izquierda)
                    modeloInscritas.addElement(a);
                } else {
                    // Si no la tiene --> A la lista de NO INSCRITAS (Derecha)
                    modeloNoInscritas.addElement(a);
                }
            }
        } catch (Exception ex) {
            System.out.println("Error al cargar listas: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            sesion.close();
        }
    }

    /**
     * Comprueba si un conjunto de actividades contiene una actividad con el
     * mismo ID.
     * <p>
     * Se compara por identificador para evitar problemas de igualdad por
     * referencia.</p>
     *
     * @param set conjunto de actividades a revisar
     * @param a actividad objetivo
     * @return {@code true} si el conjunto contiene una actividad con el mismo
     * ID; {@code false} en caso contrario
     */
    private boolean contieneActividad(Set<Actividad> set, Actividad a) {
        for (Actividad act : set) {
            if (act.getIdActividad().equals(a.getIdActividad())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Mueve una actividad entre listas y persiste el cambio (inscripción/ba
     * ja).
     *
     * <p>
     * Si {@code esAlta} es {@code true}, inscribe al socio en la actividad
     * seleccionada en la lista de "No Inscritas". Si es {@code false},
     * desinscribe al socio de la actividad seleccionada en la lista de
     * "Inscritas".</p>
     *
     * <p>
     * La operación se realiza dentro de una transacción Hibernate. Tras el
     * commit, se recargan las listas para reflejar el cambio visualmente.</p>
     *
     * @param esAlta {@code true} para inscribir; {@code false} para
     * desinscribir
     */
    private void moverActividad(boolean esAlta) {
        Actividad actividadSeleccionada = null;

        // Averiguar qué actividad ha seleccionado el usuario
        if (esAlta) {
            // Si es ALTA, cogemos de la lista de la DERECHA (No Inscritas)
            actividadSeleccionada = (Actividad) vInscripciones.listaActividadesNoInscritas.getSelectedValue();
        } else {
            // Si es BAJA, cogemos de la lista de la IZQUIERDA (Inscritas)
            actividadSeleccionada = (Actividad) vInscripciones.listaActividadesInscritas.getSelectedValue();
        }

        if (actividadSeleccionada == null && esAlta) {
            JOptionPane.showMessageDialog(vInscripciones, "Por favor, selecciona una actividad de la lista de No inscritas.");
            return;
        } else if (actividadSeleccionada == null && !esAlta) {
            JOptionPane.showMessageDialog(vInscripciones, "Por favor, selecciona una actividad de la lista de Inscritas.");
            return;
        }

        Socio socioSeleccionado = (Socio) vInscripciones.sociosInput.getSelectedItem();

        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();

            // Usamos merge para asegurar que los objetos están conectados a esta sesión
            Socio s = (Socio) sesion.merge(socioSeleccionado);
            Actividad a = (Actividad) sesion.merge(actividadSeleccionada);

            SocioDAO dao = new SocioDAO();

            if (esAlta) {
                // Llamamos al método de INSCRIBIR
                dao.inscribirSocio(sesion, s, a);
                JOptionPane.showMessageDialog(vInscripciones, "Se dio de Alta Correctamente a la actividad " + a.getNombre());
            } else {
                // Llamamos al método de DESINSCRIBIR
                dao.desinscribirSocio(sesion, s, a);
                JOptionPane.showMessageDialog(vInscripciones, "Se dio de baja Correctamente a la actividad " + a.getNombre());
            }

            tx.commit();

            // Recargamos las listas para ver el cambio visualmente
            cargarListas();

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            JOptionPane.showMessageDialog(vInscripciones, "Error al guardar cambios: " + e.getMessage());
        } finally {
            sesion.close();
        }
    }

    /**
     * Abre el diálogo de inscripciones centrado en pantalla y carga el combo de
     * socios.
     * <p>
     * Tras cargar los socios, la selección inicial disparará la carga de
     * listas.</p>
     */
    void inscripciones() {
        cargarSocios();
        vInscripciones.setLocationRelativeTo(null);
        vInscripciones.setVisible(true);
    }
}
