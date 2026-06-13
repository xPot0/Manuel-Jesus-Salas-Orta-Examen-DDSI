package Controlador;

import Modelo.Monitor;
import Modelo.MonitorDAO;
import Vista.VistaCRUDMonitor;
import Vista.VistaMensajes;
import Vista.VistaMonitor;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador para la gestión de entidades {@link Monitor}.
 *
 * <p>
 * Responsabilidades principales:</p>
 * <ul>
 * <li>Escuchar y manejar eventos de la UI en {@link VistaMonitor} y
 * {@link VistaCRUDMonitor}.</li>
 * <li>Coordinar operaciones CRUD con {@link MonitorDAO} usando sesiones de
 * Hibernate.</li>
 * <li>Validar entradas del formulario y notificar al usuario mediante
 * {@link VistaMensajes}.</li>
 * <li>Gestionar la tabla de monitores (carga inicial, refrescos y
 * filtrados).</li>
 * </ul>
 *
 * <h2>Acciones gestionadas</h2>
 * <ul>
 * <li>"Nuevo Monitor"</li>
 * <li>"Baja de Monitor"</li>
 * <li>"Actualización de Monitor"</li>
 * <li>"Insertar o Actualizar Monitor"</li>
 * <li>"Cancelar"</li>
 * </ul>
 *
 * <p>
 * Implementa {@link java.awt.event.ActionListener} para centralizar el flujo de
 * eventos desde la interfaz.</p>
 */
public class ControladorMonitor implements ActionListener {

    private SessionFactory sessionFactory;
    private Session sesion;

    private final MonitorDAO monitorDAO;
    private Monitor monitor;

    private final VistaMonitor vMonitor;
    private final VistaCRUDMonitor vCRUDMonitor;
    private final VistaMensajes vMensajes;

    SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Crea el controlador de monitores.
     *
     * <p>
     * Inicializa DAOs, vistas, listeners y dibuja la tabla inicial.</p>
     *
     * @param sessionFactory fábrica de sesiones Hibernate (no nula)
     * @param vMonitor vista principal de monitores (no nula)
     */
    public ControladorMonitor(SessionFactory sessionFactory, VistaMonitor vMonitor) {
        this.sessionFactory = sessionFactory;

        monitorDAO = new MonitorDAO();

        vMensajes = new VistaMensajes();

        this.vMonitor = vMonitor;

        vCRUDMonitor = new VistaCRUDMonitor();
        vCRUDMonitor.setLocationRelativeTo(null);
        vCRUDMonitor.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDMonitor.setResizable(false);
        vCRUDMonitor.CodigoInput.setEditable(false);

        addListeners();

        GestionTablasMonitor.inicializarTablaMonitores(vMonitor);
        GestionTablasMonitor.dibujarTablaMonitores(vMonitor);
    }

    /**
     * Registra los listeners de acción en los botones de las vistas.
     */
    private void addListeners() {
        vCRUDMonitor.BotonInsertaroActualizar.addActionListener(this);
        vCRUDMonitor.BotonCancelar.addActionListener(this);

        vMonitor.BotonNuevoMonitor.addActionListener(this);
        vMonitor.BotonBajaMonitor.addActionListener(this);
        vMonitor.BotonActualizarMonitor.addActionListener(this);
    }

    /**
     * Valida los datos introducidos en el formulario de CRUD para un
     * {@link Monitor}.
     * <p>
     * Comprueba: nombre no vacío, DNI con 8 dígitos + letra mayúscula, teléfono
     * con 9 dígitos, correo con el patrón básico <code>xxx@xxx</code>, nick no
     * vacío, y fecha de entrada no futura.</p>
     *
     * @return {@code true} si todos los campos son válidos; {@code false} en
     * caso contrario.
     */
    private boolean validarDatos() {
        Date fechaActual = new Date();

        if (vCRUDMonitor.NombreInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Nombre está vacío");
            return false;
        }

        if (vCRUDMonitor.DNIInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo DNI está vacío");
            return false;
        } else {
            String dni = vCRUDMonitor.DNIInput.getText();
            boolean dniOk = false;
            if (dni.length() == 9) {
                int j = 0;
                for (int i = 0; i < 8; i++) {
                    if (!Character.isDigit(dni.charAt(i))) {
                        j++;
                    }
                }
                if (j == 0) {
                    char letra = dni.charAt(8);
                    if (Character.isLetter(letra) && Character.isUpperCase(letra)) {
                        dniOk = true;
                    }
                }
            }
            if (!dniOk) {
                vMensajes.Mensaje(vCRUDMonitor, "error", "El campo DNI no tiene 8 dígitos y una letra mayúscula");
                return false;
            }
        }

        if (vCRUDMonitor.TelefonoInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Teléfono está vacío");
            return false;
        } else {
            String telefono = vCRUDMonitor.TelefonoInput.getText();
            boolean telefonoOk = false;
            int j = 0;
            if (telefono.length() == 9) {
                for (int i = 0; i < telefono.length(); i++) {
                    if (!Character.isDigit(telefono.charAt(i))) {
                        j++;
                    }
                }
                if (j == 0) {
                    telefonoOk = true;
                }
            }
            if (!telefonoOk) {
                vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Teléfono no tiene 9 dígitos");
                return false;
            }
        }

        if (vCRUDMonitor.CorreoInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Correo está vacío");
            return false;
        } else {
            String correo = vCRUDMonitor.CorreoInput.getText();
            boolean correoOk = false;
            if (correo.contains("@")) {
                String[] partes = correo.split("@");
                if (partes.length == 2 && partes[0].length() > 2 && partes[1].length() > 2) {
                    correoOk = true;
                }
            }
            if (!correoOk) {
                vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Correo no sigue el patrón xxx@xxx");
                return false;
            }
        }

        if (vCRUDMonitor.NickInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Nick está vacío");
            return false;
        } else if (vCRUDMonitor.NickInput.getText().length() > 5) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Nick es mas largo que 5 caracteres.");
            return false;
        }

        Date fechaEntrada = vCRUDMonitor.FEMonitor.getDate();
        if (fechaEntrada == null) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Fecha de Entrada está vacío");
            return false;
        } else if (fechaActual.before(fechaEntrada)) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "La fecha de entrada no puede ser posterior al día hoy");
            return false;
        }

        return true;
    }

    /**
     * Maneja los eventos de acción provenientes de las vistas.
     *
     * @param e evento que describe la acción disparada
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Transaction tr = null;

        switch (e.getActionCommand()) {
            case "Nuevo Monitor":
                monitor = null;
                abrirCrearMonitor();
                break;
            case "Baja de Monitor":
                monitor = obtenerMonitorSeleccionado();
                if (monitor != null) {
                    eliminarMonitor();
                    actualizarTablaMonitores();
                }
                break;
            case "Actualización de Monitor":
                monitor = obtenerMonitorSeleccionado();
                if (monitor != null) {
                    abrirActualizarMonitor();
                }
                break;
            case "Insertar o Actualizar Monitor":
                int tipo = (monitor == null) ? 1 : 2;

                if (validarDatos()) {

                    Date fecha = vCRUDMonitor.FEMonitor.getDate();

                    sesion = sessionFactory.openSession();
                    tr = sesion.beginTransaction();

                    try {
                        String fechaString = formatoFecha.format(fecha);

                        monitor = new Monitor(
                                vCRUDMonitor.CodigoInput.getText(),
                                vCRUDMonitor.NombreInput.getText(),
                                vCRUDMonitor.DNIInput.getText(),
                                vCRUDMonitor.TelefonoInput.getText(),
                                vCRUDMonitor.CorreoInput.getText(),
                                fechaString,
                                vCRUDMonitor.NickInput.getText()
                        );

                        switch (tipo) {
                            case 1: // Insertar
                                monitorDAO.insertaMonitor(sesion, monitor);
                                break;
                            case 2: // Actualizar
                                monitorDAO.actualizaMonitor(sesion, monitor);
                                break;
                        }

                        tr.commit();
                        actualizarTablaMonitores();

                    } catch (Exception ex) {
                        tr.rollback();
                        if (tipo == 1) {
                            vMensajes.Mensaje(vCRUDMonitor, "error", "Error en la inserción del monitor");
                        } else if (tipo == 2) {
                            vMensajes.Mensaje(vCRUDMonitor, "error", "Error en la actualización del monitor");
                        }
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                        vCRUDMonitor.setVisible(false);
                    }
                }
                break;

            case "Cancelar":
                vCRUDMonitor.setVisible(false);
                break;
        }
    }

    /**
     * Prepara la vista para crear un nuevo monitor:
     * <ul>
     * <li>Limpia todos los campos del formulario.</li>
     * <li>Genera el siguiente código disponible (p. ej. M001, M002...).</li>
     * <li>Abre el diálogo en modo "Insertar".</li>
     * </ul>
     */
    private void abrirCrearMonitor() {
        // Limpiamos los campos
        vCRUDMonitor.CodigoInput.setText("");
        vCRUDMonitor.TelefonoInput.setText("");
        vCRUDMonitor.DNIInput.setText("");
        vCRUDMonitor.CorreoInput.setText("");
        vCRUDMonitor.NickInput.setText("");
        vCRUDMonitor.NombreInput.setText("");
        vCRUDMonitor.FEMonitor.setDate(new Date()); // si no se indica nada la fecha de entrada es la de hoy
        

        sesion = sessionFactory.openSession();
        try {
            String nuevoCodigo;
            if (pideMonitores().isEmpty()) {
                nuevoCodigo = "M001";
            } else {
                nuevoCodigo = siguienteMonitor(monitorDAO.ultimoMonitor(sesion));
            }
            vCRUDMonitor.CodigoInput.setText(nuevoCodigo);

        } catch (Exception ex) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "Error al generar código de monitor");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDMonitor.BotonInsertaroActualizar.setText("Insertar");
        vCRUDMonitor.setVisible(true);
    }

    /**
     * Prepara la vista de CRUD para actualizar el {@link #monitor} actual,
     * cargando sus valores en los campos del formulario y abriendo el diálogo
     * en modo "Actualizar".
     */
    private void abrirActualizarMonitor() {
        // Rellenamos los campos con los datos del monitor
        vCRUDMonitor.CodigoInput.setText(monitor.getCodMonitor());
        vCRUDMonitor.NombreInput.setText(monitor.getNombre());
        vCRUDMonitor.DNIInput.setText(monitor.getDni());
        vCRUDMonitor.TelefonoInput.setText(monitor.getTelefono());
        vCRUDMonitor.CorreoInput.setText(monitor.getCorreo());
        vCRUDMonitor.NickInput.setText(monitor.getNick());

        try {
            vCRUDMonitor.FEMonitor.setDate(formatoFecha.parse(monitor.getFechaEntrada()));
        } catch (ParseException ex) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "Error en la fecha de entrada");
        }

        vCRUDMonitor.BotonInsertaroActualizar.setText("Actualizar");
        vCRUDMonitor.setVisible(true);
    }

    /**
     * Elimina (da de baja) el monitor seleccionado previa confirmación del
     * usuario.
     * <p>
     * Solo se permite la baja si no es responsable de ninguna actividad.</p>
     * <p>
     * La operación se realiza en una transacción; en caso de dependencia, se
     * cancela (rollback).</p>
     */
    private void eliminarMonitor() {
        int confirmar = JOptionPane.showConfirmDialog(vCRUDMonitor,
                "¿Seguro que quieres dar de baja al monitor " + monitor.getNombre() + "?",
                "Confirmación de baja", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            sesion = this.sessionFactory.openSession();
            Transaction tr = sesion.beginTransaction();
            int p2;
            try {
                // Recuperar objeto persistente
                monitor = monitorDAO.codMonitor(sesion, monitor.getCodMonitor());

                if (monitor.getActividadesResponsable().isEmpty()) {
                    monitorDAO.bajaMonitor(sesion, monitor);
                    p2 = 1; // Éxito
                } else {
                    p2 = 2; // Tiene actividades
                }

                if (p2 == 1) {
                    tr.commit();
                } else {
                    tr.rollback(); // Si tiene actividades no hacemos commit
                }

                if (p2 == 2) {
                    vMensajes.Mensaje(null, "error", "No se puede dar de baja porque es responsable de alguna actividad");
                }

            } catch (Exception ex) {
                if (tr.getStatus().toString().equals("ACTIVE")) {
                    tr.rollback();
                }
                vMensajes.Mensaje(null, "error", "Error en la baja del monitor");
            } finally {
                if (sesion != null && sesion.isOpen()) {
                    sesion.close();
                }
            }
        }
    }

    /**
     * Genera el siguiente código de monitor con formato "M" + 3 dígitos.
     * <p>
     * Ejemplos: M001 → M002; M099 → M100.</p>
     *
     * @param ultimoMonitor último código existente (p. ej., "M041")
     * @return el siguiente código en la secuencia (p. ej., "M042")
     * @throws NumberFormatException si la parte numérica no es válida
     * @throws StringIndexOutOfBoundsException si el código no tiene el formato
     * esperado
     */
    private String siguienteMonitor(String ultimoMonitor) {
        // Asume formato "M001". Quitamos la 'M'
        String parteNumerica = ultimoMonitor.substring(1);
        int num = Integer.parseInt(parteNumerica);
        num++;
        // Formatea con "M" + 3 dígitos (M001, M099, M100)
        return String.format("M%03d", num);
    }

    /**
     * Recupera el listado de monitores desde BD.
     *
     * @return lista de monitores (no nula)
     * @throws Exception si ocurre un error en el acceso al DAO
     */
    private List<Monitor> pideMonitores() throws Exception {
        return monitorDAO.listaMonitores(sesion);
    }

    /**
     * Obtiene el monitor seleccionado en la tabla de la vista principal,
     * consultándolo por su código en BD.
     *
     * @return el monitor seleccionado; {@code null} si no hay selección o si
     * ocurre un error.
     */
    private Monitor obtenerMonitorSeleccionado() {
        int fila = vMonitor.jTablaMonitores.getSelectedRow();
        if (fila == -1) {
            vMensajes.Mensaje(null, "error", "No se ha seleccionado ningún monitor");
            return null;
        }
        String codMonitor = (String) vMonitor.jTablaMonitores.getValueAt(fila, 0);
        Session s = sessionFactory.openSession();
        try {
            return monitorDAO.codMonitor(s, codMonitor);
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error al buscar al monitor");
            return null;
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    /**
     * Refresca el contenido de la tabla de monitores en la vista principal,
     * recargando todos los registros desde BD.
     */
    void actualizarTablaMonitores() {
        Session s = sessionFactory.openSession();
        try {
            List<Monitor> monitores = monitorDAO.listaMonitores(s);
            GestionTablasMonitor.vaciarTablaMonitores();
            GestionTablasMonitor.rellenarTablaMonitores(new ArrayList<>(monitores));
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error en la petición de monitores");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }
}
