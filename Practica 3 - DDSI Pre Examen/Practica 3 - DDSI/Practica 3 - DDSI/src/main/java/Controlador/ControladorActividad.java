package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Monitor;
import Modelo.MonitorDAO;
import Vista.VistaActividad;
import Vista.VistaCRUDActividad;
import Vista.VistaEstadisticas;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador para la gestión de {@link Actividad} en la aplicación.
 * <p>
 * Se encarga de:
 * <ul>
 * <li>Escuchar y manejar los eventos de UI (botones, acciones) de
 * {@link VistaActividad} y {@link VistaCRUDActividad}.</li>
 * <li>Coordinar las operaciones CRUD con {@link ActividadDAO} y
 * {@link MonitorDAO} usando sesiones de Hibernate.</li>
 * <li>Validar entradas del formulario y mostrar mensajes a usuario mediante
 * {@link VistaMensajes}.</li>
 * <li>Controlar la visualización de estadísticas con
 * {@link VistaEstadisticas}.</li>
 * </ul>
 *
 * <h2>Acciones gestionadas</h2>
 * <ul>
 * <li>"Nueva Actividad"</li>
 * <li>"Eliminar Actividad"</li>
 * <li>"Actualización de Actividad"</li>
 * <li>"Ver Estadísticas de Actividad"</li>
 * <li>"Insertar o Actualizar Actividad"</li>
 * <li>"Cancelar"</li>
 * <li>"Buscar Actividades"</li>
 * </ul>
 *
 * Este controlador implementa {@link ActionListener} para centralizar el flujo
 * de eventos desde la interfaz gráfica.
 */
public class ControladorActividad implements ActionListener {

    private SessionFactory sessionFactory;
    private Session sesion;

    private final ActividadDAO actividadDAO;
    private Actividad actividad;
    private final MonitorDAO monitorDAO;

    private final VistaActividad vistaActividad;
    private final VistaCRUDActividad vistaCRUDActividad;
    private final VistaEstadisticas vistaEstadisticas;
    private final VistaMensajes vistaMensajes;

    // Arrays con valores posibles para días y horas
    String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
    Integer[] horas = {7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23};

    /**
     * Crea el controlador de actividades.
     *
     * <p>
     * Inicializa DAOs, vistas modales, rellena combos de día/hora y monitores,
     * registra listeners y dibuja la tabla inicial.</p>
     *
     * @param sessionFactory fábrica de sesiones de Hibernate (no nula)
     * @param vActividad vista principal de actividades (no nula)
     */
    public ControladorActividad(SessionFactory sessionFactory, VistaActividad vActividad) {
        this.sessionFactory = sessionFactory;

        actividadDAO = new ActividadDAO();
        monitorDAO = new MonitorDAO();
        actividad = new Actividad();

        vistaMensajes = new VistaMensajes();

        this.vistaActividad = vActividad;

        vistaCRUDActividad = new VistaCRUDActividad();
        vistaCRUDActividad.setLocationRelativeTo(null);
        vistaCRUDActividad.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vistaCRUDActividad.setResizable(false);
        vistaCRUDActividad.IdentificadorInput.setEditable(false);

        vistaEstadisticas = new VistaEstadisticas();
        vistaEstadisticas.setLocationRelativeTo(null);
        vistaEstadisticas.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vistaEstadisticas.setResizable(false);

        // Rellenar combos de Días y Horas
        vistaCRUDActividad.DiaInput.removeAllItems();
        for (String dia : dias) {
            vistaCRUDActividad.DiaInput.addItem(dia);
        }

        vistaCRUDActividad.HoraInput.removeAllItems();
        for (Integer hora : horas) {
            vistaCRUDActividad.HoraInput.addItem(hora);
        }

        // Cargar Monitores en el ComboBox
        ponerMonitoresCombobox();

        addListeners();

        GestionTablasActividad.inicializarTablaActividades(vActividad);
        GestionTablasActividad.dibujarTablaActividades(vActividad);
    }

    /**
     * Registra los listeners de acción sobre los botones de las vistas.
     */
    private void addListeners() {
        vistaCRUDActividad.BotonInsertaroActualizar.addActionListener(this);
        vistaCRUDActividad.BotonCancelar.addActionListener(this);

        vistaActividad.BotonBuscar.addActionListener(this);
        vistaActividad.BotonNuevaActividad.addActionListener(this);
        vistaActividad.BotonEliminarActividad.addActionListener(this);
        vistaActividad.BotonActualizarActividad.addActionListener(this);
        vistaActividad.BotonVerEstadisticas.addActionListener(this);
        vistaActividad.BuscarNombre.addActionListener(this);
        vistaActividad.BotonBuscarNombre.addActionListener(this);
    }

    /**
     * Carga la lista de monitores desde BD y la vuelca en el combo
     * {@code MonitorResponsableInput} con el formato "cod - nombre".
     *
     * <p>
     * Muestra mensaje de error si falla la carga.</p>
     */
    private void ponerMonitoresCombobox() {
        vistaCRUDActividad.MonitorResponsableInput.removeAllItems();
        sesion = sessionFactory.openSession();
        try {
            List<Monitor> monitores = monitorDAO.listaMonitores(sesion);
            for (Monitor m : monitores) {
                vistaCRUDActividad.MonitorResponsableInput.addItem(m.getCodMonitor() + " - " + m.getNombre());
            }
        } catch (Exception ex) {
            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "Error al cargar la lista de monitores");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Valida los datos introducidos en la vista de CRUD.
     *
     * @return {@code true} si todos los campos son válidos; {@code false} en
     * caso contrario.
     */
    private boolean validarDatos() {

        if (vistaCRUDActividad.NombreInput.getText().isEmpty()) {
            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "El campo Nombre está vacío");
            return false;
        }

        if (vistaCRUDActividad.DiaInput.getSelectedIndex() == -1) {
            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "Debe seleccionar un Día");
            return false;
        }

        if (vistaCRUDActividad.HoraInput.getSelectedIndex() == -1) {
            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "Debe seleccionar una Hora");
            return false;
        }

        if (vistaCRUDActividad.DescripcionInput.getText().isEmpty()) {
            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "El campo Descripcion está vacío");
            return false;
        }

        if (vistaCRUDActividad.PrecioInput.getText().isEmpty()) {
            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "El campo Precio está vacío");
            return false;
        } else {
            try {
                int precio = Integer.parseInt(vistaCRUDActividad.PrecioInput.getText());
                if (precio < 0) {
                    vistaMensajes.Mensaje(vistaCRUDActividad, "error", "El precio no puede ser negativo");
                    return false;
                }
            } catch (NumberFormatException e) {
                vistaMensajes.Mensaje(vistaCRUDActividad, "error", "El campo Precio debe ser un número entero válido (ej. 20)");
                return false;
            }
        }

        if (vistaCRUDActividad.MonitorResponsableInput.getSelectedIndex() == -1) {
            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "Debe seleccionar un Monitor Responsable");
            return false;
        }

        return true;
    }

    /**
     * Maneja todos los eventos de acción provenientes de las vistas asociadas.
     *
     * @param e evento de acción disparado por un componente
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Transaction tr = null;

        switch (e.getActionCommand()) {
            case "Nueva Actividad":
                actividad = null;
                crearActividad();
                break;
            case "Eliminar Actividad":
                actividad = actividadSeleccionada();
                if (actividad != null) {
                    eliminarActividad();
                    actualizarTablaActividades();
                }
                break;
            case "Actualización de Actividad":
                actividad = actividadSeleccionada();
                if (actividad != null) {
                    abrirActualizarActividad();
                }
                break;
            case "Ver Estadísticas de Actividad":
                actividad = actividadSeleccionada();
                if (actividad != null) {
                    verEstadisticasActividad();
                    actualizarTablaActividades();
                }
                break;
            case "Insertar o Actualizar Actividad":
                int tipo = (actividad == null) ? 1 : 2;

                if (validarDatos()) {
                    String nombreMon = (String) vistaCRUDActividad.MonitorResponsableInput.getSelectedItem();
                    String dia = (String) vistaCRUDActividad.DiaInput.getSelectedItem();
                    int hora = (Integer) vistaCRUDActividad.HoraInput.getSelectedItem();
                    String idActActual = vistaCRUDActividad.IdentificadorInput.getText();

                    sesion = sessionFactory.openSession();
                    tr = sesion.beginTransaction();

                    try {
                        // Buscamos el objeto Monitor seleccionado
                        Monitor monitorSeleccionado = null;
                        List<Monitor> listaMonitores = monitorDAO.listaMonitores(sesion);

                        for (Monitor m : listaMonitores) {
                            String formatoCombo = m.getCodMonitor() + " - " + m.getNombre();
                            if (formatoCombo.equals(nombreMon)) {
                                monitorSeleccionado = m;
                                break;
                            }
                        }

                        if (monitorSeleccionado != null) {

                            String idActividad = (tipo == 2) ? idActActual : "";

                            // Comprobamos que no haya una actividad en el mismo dia y hora para el mismo monitor
                            boolean esValido = monitorValido(monitorSeleccionado.getActividadesResponsable(), dia, hora, idActividad);

                            if (esValido) {
                                actividad = new Actividad(
                                        idActActual,
                                        vistaCRUDActividad.NombreInput.getText(),
                                        dia,
                                        hora,
                                        vistaCRUDActividad.DescripcionInput.getText(),
                                        Integer.parseInt(vistaCRUDActividad.PrecioInput.getText()),
                                        monitorSeleccionado
                                );

                                switch (tipo) {
                                    case 1: // Insertar
                                        actividadDAO.insertaActividad(sesion, actividad);
                                        break;
                                    case 2: // Actualizar
                                        actividadDAO.actualizaActividad(sesion, actividad);
                                        break;
                                }
                                tr.commit();
                                actualizarTablaActividades();

                                if (sesion != null && sesion.isOpen()) {
                                    sesion.close();
                                }
                                vistaCRUDActividad.setVisible(false);

                            } else {
                                vistaMensajes.Mensaje(vistaCRUDActividad, "error", "El monitor ya tiene una actividad asignada el " + dia + " a las " + hora + "h.");
                                if (tr != null) {
                                    tr.rollback();
                                }
                            }

                        } else {
                            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "Error al localizar el monitor seleccionado en la BD");
                            if (tr != null) {
                                tr.rollback();
                            }
                        }

                    } catch (Exception ex) {
                        if (tr != null) {
                            tr.rollback();
                        }
                        String accion = (tipo == 1) ? "inserción" : "actualización";
                        vistaMensajes.Mensaje(vistaCRUDActividad, "error", "Error en la " + accion + ": " + ex.getMessage());
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                    }
                }
                break;

            case "Cancelar":
                vistaCRUDActividad.setVisible(false);
                break;
            case "Buscar Actividades":
                if (vistaActividad.BuscarInput.getText().isEmpty()) {
                    actualizarTablaActividades();
                    vistaMensajes.Mensaje(vistaCRUDActividad, "info", "Se han mostrado todas las Actividades");
                } else {
                    String codigoMonitor = vistaActividad.BuscarInput.getText();
                    actualizarTablaActividadesPorMonitor(codigoMonitor);
                }
                break;
            case "BuscarNombreActividad":
                if (vistaActividad.BuscarNombre.getText().isEmpty()) {
                    actualizarTablaActividades();
                    vistaMensajes.Mensaje(vistaCRUDActividad, "info", "Se han mostrado todas las Actividades");
                } else {
                    String NombreAct = vistaActividad.BuscarNombre.getText();
                    actualizarTablaActividadesPorNombre(NombreAct);
                }
                break;
        }
    }

    /**
     * Prepara la vista para crear una nueva actividad:
     * <ul>
     * <li>Limpia el formulario</li>
     * <li>Genera el siguiente identificador disponible (p.ej. AC01,
     * AC02...)</li>
     * <li>Abre el diálogo en modo "Insertar"</li>
     * </ul>
     */
    private void crearActividad() {
        // Limpiar campos
        vistaCRUDActividad.IdentificadorInput.setText("");
        vistaCRUDActividad.NombreInput.setText("");
        vistaCRUDActividad.DescripcionInput.setText("");
        vistaCRUDActividad.PrecioInput.setText("");
        vistaCRUDActividad.DiaInput.setSelectedIndex(-1);
        vistaCRUDActividad.HoraInput.setSelectedIndex(-1);
        vistaCRUDActividad.MonitorResponsableInput.setSelectedIndex(-1);

        sesion = sessionFactory.openSession();
        try {
            String nuevoId;
            if (pideActividades().isEmpty()) {
                nuevoId = "AC01"; // ID Inicial
            } else {
                nuevoId = siguienteActividad(actividadDAO.ultimaActividad(sesion));
            }
            vistaCRUDActividad.IdentificadorInput.setText(nuevoId);

        } catch (Exception ex) {
            vistaMensajes.Mensaje(vistaCRUDActividad, "error", "Error al generar ID de actividad");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vistaCRUDActividad.BotonInsertaroActualizar.setText("Insertar");
        vistaCRUDActividad.setVisible(true);
    }

    /**
     * Prepara la vista de CRUD para actualizar la {@link #actividad} actual,
     * rellenando los campos con sus valores y abriendo el diálogo en modo
     * "Actualizar".
     */
    private void abrirActualizarActividad() {
        // Cargar datos en la vista
        vistaCRUDActividad.IdentificadorInput.setText(actividad.getIdActividad());
        vistaCRUDActividad.NombreInput.setText(actividad.getNombre());
        vistaCRUDActividad.DescripcionInput.setText(actividad.getDescripcion());
        vistaCRUDActividad.PrecioInput.setText(String.valueOf(actividad.getPrecioBaseMes()));
        vistaCRUDActividad.DiaInput.setSelectedItem(actividad.getDia());
        vistaCRUDActividad.HoraInput.setSelectedItem(actividad.getHora());
        vistaCRUDActividad.MonitorResponsableInput.setSelectedItem(actividad.getMonitorResponsable().getNombre());

        vistaCRUDActividad.BotonInsertaroActualizar.setText("Actualizar");
        vistaCRUDActividad.setVisible(true);
    }

    /**
     * Elimina la actividad seleccionada mediante confirmación del usuario.
     * <p>
     * Realiza la operación en una transacción y maneja errores con
     * rollback.</p>
     */
    private void eliminarActividad() {
        int confirmar = JOptionPane.showConfirmDialog(vistaCRUDActividad,
                "¿Seguro que quieres eliminar la actividad " + actividad.getNombre() + "?",
                "Confirmación de baja", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            sesion = this.sessionFactory.openSession();
            Transaction tr = sesion.beginTransaction();
            try {
                actividadDAO.eliminaActividad(sesion, actividad);
                tr.commit();
            } catch (Exception ex) {
                if (tr != null) {
                    tr.rollback();
                }
                vistaMensajes.Mensaje(null, "error", "Error al eliminar la actividad: " + ex.getMessage());
            } finally {
                if (sesion != null && sesion.isOpen()) {
                    sesion.close();
                }
            }
        }
    }

    /**
     * Verifica si un monitor está libre para una combinación día-hora
     * determinada, evitando conflicto con otra actividad distinta a la actual.
     *
     * @param actividades conjunto de actividades del monitor
     * @param dia día a comprobar (ej. "Lunes")
     * @param hora hora a comprobar (formato 24h)
     * @param idActual identificador de la actividad en edición; si coincide, no
     * se considera conflicto
     * @return {@code true} si el monitor está libre; {@code false} si ya tiene
     * actividad asignada en ese día y hora
     */
    public boolean monitorValido(Set<Actividad> actividades, String dia, int hora, String idActual) {
        for (Actividad a : actividades) {
            // Si coincide día y hora, Y NO es la misma actividad que estamos editando
            if (a.getDia().equals(dia) && a.getHora() == hora && !a.getIdActividad().equals(idActual)) {
                return false; // El monitor está ocupado
            }
        }
        return true; // El monitor está libre
    }

    /**
     * Calcula el siguiente identificador de actividad con prefijo "AC" y 2
     * dígitos.
     * <p>
     * Ejemplo: para "AC01" devuelve "AC02".</p>
     *
     * @param ultimaActividad último id existente (p.ej. "AC07")
     * @return siguiente identificador en secuencia (p.ej. "AC08")
     */
    private String siguienteActividad(String ultimaActividad) {
        String parteNumerica = ultimaActividad.substring(2);
        int num = Integer.parseInt(parteNumerica);
        num++;
        return String.format("AC%02d", num);
    }

    /**
     * Recupera el listado completo de actividades desde BD.
     *
     * @return lista de actividades (no nula)
     * @throws Exception si ocurre un error accediendo al DAO
     */
    private List<Actividad> pideActividades() throws Exception {
        return actividadDAO.listaActividades(sesion);
    }

    /**
     * Lanza el cálculo/visualización de estadísticas de la {@link #actividad}
     * actual usando el DAO y mostrando el resultado mediante un
     * {@code JOptionPane}.
     * <p>
     * Gestiona la sesión de Hibernate y captura errores.</p>
     */
    private void verEstadisticasActividad() {
        // 1. Abrimos una sesión nueva
        sesion = sessionFactory.openSession();

        try {
            // 2. Llamamos al método del DAO que ejecuta el procedimiento y muestra el JOptionPane
            // Usamos 'actividad.getIdActividad()' porque 'actividad' ya fue pasada al constructor por ControladorPrincipal
            actividadDAO.verEstadisticas(sesion, actividad.getIdActividad());

        } catch (Exception ex) {
            // 3. Manejo de errores
            vistaMensajes.Mensaje(null, "error", "Error al calcular estadísticas: " + ex.getMessage());
            System.out.println("Error detalle: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            // 4. Cerramos la sesión
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Obtiene la actividad seleccionada en la tabla de la vista principal,
     * consultándola a BD por su identificador.
     *
     * @return la actividad seleccionada; {@code null} si no hay selección o
     * ocurre un error.
     */
    private Actividad actividadSeleccionada() {
        int fila = vistaActividad.jTablaActividades.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(null, "error", "No se ha seleccionado ninguna actividad");
            return null;
        }
        String idActividad = (String) vistaActividad.jTablaActividades.getValueAt(fila, 0);
        Session s = sessionFactory.openSession();
        try {
            return actividadDAO.idActividad(s, idActividad);
        } catch (Exception ex) {
            vistaMensajes.Mensaje(null, "error", "Error al buscar la actividad");
            return null;
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    /**
     * Refresca el contenido de la tabla de actividades en la vista principal,
     * recargando todos los registros desde BD.
     */
    void actualizarTablaActividades() {
        Session s = sessionFactory.openSession();
        try {
            List<Actividad> actividades = actividadDAO.listaActividades(s);
            GestionTablasActividad.vaciarTablaActividades();
            GestionTablasActividad.rellenarTablaActividades(new ArrayList<>(actividades));
        } catch (Exception ex) {
            vistaMensajes.Mensaje(null, "error", "Error en la petición de actividades");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    /**
     * Refresca la tabla de actividades filtrando por el código de monitor
     * proporcionado.
     *
     * @param codigoMonitor código del monitor a filtrar
     */
    private void actualizarTablaActividadesPorMonitor(String codigoMonitor) {
        Session s = sessionFactory.openSession();
        try {
            Monitor m = monitorDAO.codMonitor(s, codigoMonitor);
            if (m == null) {
                vistaMensajes.Mensaje(vistaActividad, "error", "El monitor con el codigo " + codigoMonitor + " no existe");
            } else {
                List<Actividad> actividades = actividadDAO.actividadesMonitorResponsable(s, m);
                GestionTablasActividad.vaciarTablaActividades();
                GestionTablasActividad.rellenarTablaActividades(new ArrayList<>(actividades));
            }
        } catch (Exception ex) {
            vistaMensajes.Mensaje(null, "error", "Error en la petición de actividades");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    /**
     * Actualiza la tabla de actividades filtrando por el nombre proporcionado.
     *
     * <p>
     * Realiza una consulta mediante {@code actividadDAO} para obtener la lista
     * de actividades cuyo nombre coincide con el indicado. Si no existe ninguna
     * actividad con ese nombre, se muestra un mensaje de error. En caso
     * contrario, se vacía la tabla actual y se rellena con los resultados
     * obtenidos.
     * </p>
     *
     * @param Nombre el nombre de la actividad a buscar
     */
    private void actualizarTablaActividadesPorNombre(String Nombre) {
        Session s = sessionFactory.openSession();
        try {
            List<Actividad> a = actividadDAO.nombreActividadLista(s, Nombre);
            if (a.isEmpty()) {
                vistaMensajes.Mensaje(vistaActividad, "error", "La actividad con el nombe: " + Nombre + " no existe");
            } else {

                GestionTablasActividad.vaciarTablaActividades();
                GestionTablasActividad.rellenarTablaActividades(new ArrayList<>(a));
            }
        } catch (Exception ex) {
            vistaMensajes.Mensaje(null, "error", "Error en la petición de actividades");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }
}
