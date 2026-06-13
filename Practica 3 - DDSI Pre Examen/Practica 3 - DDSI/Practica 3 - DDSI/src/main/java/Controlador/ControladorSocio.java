package Controlador;

import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaCRUDSocio;
import Vista.VistaMensajes;
import Vista.VistaSocio;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador para la gestión de entidades {@link Socio}.
 *
 * <p>
 * Responsabilidades principales:</p>
 * <ul>
 * <li>Escuchar y manejar los eventos de la UI en {@link VistaSocio} y
 * {@link VistaCRUDSocio}.</li>
 * <li>Coordinar las operaciones CRUD con {@link SocioDAO} usando sesiones de
 * Hibernate.</li>
 * <li>Validar las entradas del formulario y mostrar mensajes al usuario vía
 * {@link VistaMensajes}.</li>
 * <li>Gestionar la tabla de socios (carga inicial y refresco tras
 * operaciones).</li>
 * </ul>
 *
 * <h2>Acciones gestionadas</h2>
 * <ul>
 * <li>"Nuevo Socio"</li>
 * <li>"Baja de Socio"</li>
 * <li>"Actualización de Socio"</li>
 * <li>"Insertar o Actualizar Socio"</li>
 * <li>"Cancelar"</li>
 * </ul>
 *
 * Implementa {@link ActionListener} para centralizar el flujo de eventos desde
 * la interfaz.
 */
public class ControladorSocio implements ActionListener {

    private SessionFactory sessionFactory;
    private Session sesion;

    private final SocioDAO socioDAO;
    private Socio socio;

    private final VistaSocio vSocio;
    private final VistaCRUDSocio vCRUDSocio;
    private final VistaMensajes vMensajes;

    // Atributos específicos de Socio
    Character[] categorias = {'A', 'B', 'C', 'D', 'E'}; //Inicializo el ComboBox asi porque me da problemas ya que el combobox no me deja ponerle caracteres
    SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Crea el controlador de socios, inicializando vistas, DAO y tabla.
     *
     * <p>
     * Configura el diálogo CRUD, rellena el combo de categorías y registra
     * listeners.</p>
     *
     * @param sessionFactory fábrica de sesiones Hibernate (no nula)
     * @param vSocio vista principal de socios (no nula)
     */
    public ControladorSocio(SessionFactory sessionFactory, VistaSocio vSocio) {
        this.sessionFactory = sessionFactory;

        socioDAO = new SocioDAO();

        vMensajes = new VistaMensajes();

        this.vSocio = vSocio;

        vCRUDSocio = new VistaCRUDSocio();
        vCRUDSocio.setLocationRelativeTo(null);
        vCRUDSocio.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDSocio.setResizable(false);
        vCRUDSocio.NumeroInput.setEditable(false);

        // Rellenar el combo de categorías
        vCRUDSocio.CategoriaInput.removeAllItems();
        for (Character categoria : categorias) {
            vCRUDSocio.CategoriaInput.addItem(categoria);
        }

        addListeners();

        GestionTablasSocio.inicializarTablaSocios(vSocio);
        GestionTablasSocio.dibujarTablaSocios(vSocio);
    }

    /**
     * Registra los listeners de acción para los botones de las vistas.
     */
    private void addListeners() {
        vCRUDSocio.BotonInsertaroActualizar.addActionListener(this);
        vCRUDSocio.BotonCancelar.addActionListener(this);

        vSocio.BotonNuevoSocio.addActionListener(this);
        vSocio.BotonBajaSocio.addActionListener(this);
        vSocio.BotonActualizarSocio.addActionListener(this);
    }

    /**
     * Valida los datos introducidos en el formulario de CRUD para un
     * {@link Socio}.
     *
     * <p>
     * Comprueba:</p>
     * <ul>
     * <li>Nombre no vacío</li>
     * <li>DNI con 8 dígitos y 1 letra mayúscula</li>
     * <li>Categoría seleccionada</li>
     * <li>Teléfono con 9 dígitos</li>
     * <li>Correo con patrón básico <code>xxx@xxx</code></li>
     * <li>Fecha de entrada no futura</li>
     * <li>Fecha de nacimiento presente y edad mínima de 18 años</li>
     * <li>Fecha de entrada no anterior a la fecha de nacimiento</li>
     * </ul>
     *
     * @return {@code true} si todas las validaciones pasan; {@code false} en
     * caso contrario.
     */
    private boolean validarDatos() {
        Date fechaActual = new Date();

        if (vCRUDSocio.NombreInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Nombre está vacío");
            return false;
        }

        if (vCRUDSocio.DNIInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo DNI está vacío");
            return false;
        } else {
            String dni = vCRUDSocio.DNIInput.getText();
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
                vMensajes.Mensaje(vCRUDSocio, "error", "El campo DNI no tiene 8 dígitos y una letra mayúscula");
                return false;
            }
        }

        if (vCRUDSocio.CategoriaInput.getSelectedIndex() == -1) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Categoría está vacío");
            return false;
        }

        if (vCRUDSocio.TelefonoInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Teléfono está vacío");
            return false;
        } else {
            String telefono = vCRUDSocio.TelefonoInput.getText();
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
                vMensajes.Mensaje(vCRUDSocio, "error", "El campo Teléfono no tiene 9 dígitos");
                return false;
            }
        }

        if (vCRUDSocio.CorreoInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Correo está vacío");
            return false;
        } else {
            String correo = vCRUDSocio.CorreoInput.getText();
            boolean correoOk = false;
            if (correo.contains("@")) {
                String[] partes = correo.split("@");
                if (partes.length == 2 && partes[0].length() > 2 && partes[1].length() > 2) {
                    correoOk = true;
                }
            }
            if (!correoOk) {
                vMensajes.Mensaje(vCRUDSocio, "error", "El campo Correo no sigue el patrón xxx@xxx");
                return false;
            }
        }

        Date fechaEntrada = vCRUDSocio.fEntradaInput.getDate();
        if (fechaEntrada == null) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Fecha de Entrada está vacío");
            return false;
        } else if (fechaActual.before(fechaEntrada)) {
            vMensajes.Mensaje(vCRUDSocio, "error", "La fecha de entrada no puede ser posterior al día hoy");
            return false;
        }

        Date fechaNac = vCRUDSocio.fNacInput.getDate();
        if (fechaNac == null) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Fecha de Nacimiento es necesario");
            return false;
        } else {
            int edad = fechaActual.getYear() - fechaNac.getYear();
            if (fechaActual.getMonth() < fechaNac.getMonth()
                    || (fechaActual.getMonth() == fechaNac.getMonth() && fechaActual.getDate() < fechaNac.getDate())) {
                edad--;
            }
            if (edad < 18) {
                vMensajes.Mensaje(vCRUDSocio, "error", "El Socio debe ser mayor de 18 años");
                return false;
            }
        }

        if (fechaEntrada.before(fechaNac)) {
            vMensajes.Mensaje(vCRUDSocio, "error", "La fecha de entrada es anterior a la fecha de nacimiento");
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

            case "Nuevo Socio":
                socio = null;
                abrirCrearSocio();
                break;
            case "Baja de Socio":
                socio = obtenerSocioSeleccionado();
                if (socio != null) {
                    eliminarSocio();
                    actualizarTablaSocios();
                }
                break;
            case "Actualización de Socio":
                socio = obtenerSocioSeleccionado();
                if (socio != null) {
                    abrirActualizarSocio();
                }
                break;
            case "Insertar o Actualizar Socio":
                int tipo = (socio == null) ? 1 : 2;
                if (validarDatos()) {

                    Date fechaEntrada = vCRUDSocio.fEntradaInput.getDate();
                    Date fechaNac = vCRUDSocio.fNacInput.getDate();

                    sesion = sessionFactory.openSession();
                    tr = sesion.beginTransaction();

                    try {
                        String fechaStringE = formatoFecha.format(fechaEntrada);
                        String fechaStringN = formatoFecha.format(fechaNac);

                        socio = new Socio(
                                vCRUDSocio.NumeroInput.getText(),
                                vCRUDSocio.NombreInput.getText(),
                                vCRUDSocio.DNIInput.getText(),
                                fechaStringN,
                                vCRUDSocio.TelefonoInput.getText(),
                                vCRUDSocio.CorreoInput.getText(),
                                fechaStringE,
                                (Character) vCRUDSocio.CategoriaInput.getSelectedItem()
                        );

                        switch (tipo) {
                            case 1:
                                socioDAO.insertaSocio(sesion, socio);
                                break;
                            case 2:
                                socioDAO.actualizaSocio(sesion, socio);
                                break;
                        }

                        tr.commit();
                        actualizarTablaSocios();

                    } catch (Exception ex) {
                        tr.rollback();
                        if (tipo == 1) {
                            vMensajes.Mensaje(vCRUDSocio, "error", "Error en la inserción del socio");
                        } else if (tipo == 2) {
                            vMensajes.Mensaje(vCRUDSocio, "error", "Error en la actualización del socio");
                        }
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                        vCRUDSocio.setVisible(false);
                    }
                }
                break;

            case "Cancelar":
                vCRUDSocio.setVisible(false);
                break;
        }
    }

    /**
     * Prepara la vista para crear un nuevo socio:
     * <ul>
     * <li>Limpia todos los campos del formulario.</li>
     * <li>Genera el siguiente número disponible (p. ej., S001, S002...).</li>
     * <li>Abre el diálogo en modo "Insertar".</li>
     * </ul>
     */
    private void abrirCrearSocio() {
        // Limpiar campos
        vCRUDSocio.NumeroInput.setText("");
        vCRUDSocio.TelefonoInput.setText("");
        vCRUDSocio.DNIInput.setText("");
        vCRUDSocio.CorreoInput.setText("");
        vCRUDSocio.CategoriaInput.setSelectedIndex(-1);
        vCRUDSocio.NombreInput.setText("");
        vCRUDSocio.fEntradaInput.setDate(new Date()); // si no se indica fecha, la fecha es la de hoy
        vCRUDSocio.fNacInput.setDate(new Date());

        sesion = sessionFactory.openSession();
        try {
            String nuevoNum;
            if (pideSocios().isEmpty()) {
                nuevoNum = "S001";
            } else {
                nuevoNum = siguienteSocio(socioDAO.ultimoSocio(sesion));
            }
            vCRUDSocio.NumeroInput.setText(nuevoNum);

        } catch (Exception ex) {
            vMensajes.Mensaje(vCRUDSocio, "error", "Error al generar número de socio");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDSocio.BotonInsertaroActualizar.setText("Insertar");
        vCRUDSocio.setVisible(true);
    }

    /**
     * Prepara la vista de CRUD para actualizar el {@link #socio} actual,
     * cargando sus valores en los campos del formulario y abriendo el diálogo
     * en modo "Actualizar".
     */
    private void abrirActualizarSocio() {
        // Rellenar campos con datos del socio
        vCRUDSocio.NumeroInput.setText(socio.getNumeroSocio());
        vCRUDSocio.NombreInput.setText(socio.getNombre());
        vCRUDSocio.DNIInput.setText(socio.getDni());
        vCRUDSocio.TelefonoInput.setText(socio.getTelefono());
        vCRUDSocio.CorreoInput.setText(socio.getCorreo());
        vCRUDSocio.CategoriaInput.setSelectedItem(socio.getCategoria());

        try {
            vCRUDSocio.fEntradaInput.setDate(formatoFecha.parse(socio.getFechaEntrada()));
            vCRUDSocio.fNacInput.setDate(formatoFecha.parse(socio.getFechaNacimiento()));
        } catch (ParseException ex) {
            vMensajes.Mensaje(vCRUDSocio, "error", "Error al cargar las fechas");
        }

        vCRUDSocio.BotonInsertaroActualizar.setText("Actualizar");
        vCRUDSocio.setVisible(true);
    }

    /**
     * Elimina (da de baja) al socio seleccionado previa confirmación del
     * usuario.
     * <p>
     * La operación se realiza en una transacción; si hay error, se revierte
     * (rollback).</p>
     */
    private void eliminarSocio() {
        int confirmar = JOptionPane.showConfirmDialog(vCRUDSocio,
                "¿Seguro que quieres dar de baja al socio " + socio.getNombre() + "?",
                "Confirmación de baja", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            sesion = this.sessionFactory.openSession();
            Transaction tr = sesion.beginTransaction();
            try {
                socioDAO.bajaSocio(sesion, socio);
                tr.commit();
            } catch (Exception ex) {
                tr.rollback();
                vMensajes.Mensaje(null, "error", "Error en la baja del socio: " + ex.getMessage());
            } finally {
                if (sesion != null && sesion.isOpen()) {
                    sesion.close();
                }
            }
        }
    }

    /**
     * Genera el siguiente identificador de socio con formato "S" + 3 dígitos.
     * <p>
     * Ejemplos: S001 → S002; S099 → S100.</p>
     *
     * @param ultimoSocio último código existente (p. ej., "S041")
     * @return el siguiente código en la secuencia (p. ej., "S042")
     * @throws NumberFormatException si la parte numérica no es válida
     * @throws StringIndexOutOfBoundsException si el código no tiene el formato
     * esperado
     */
    private String siguienteSocio(String ultimoSocio) {
        // Asumimos formato S001. Quitamos la 'S' inicial.
        String parteNumerica = ultimoSocio.substring(1);
        int num = Integer.parseInt(parteNumerica);
        num++;

        // Formateamos: "S" + numero rellenado con ceros a la izquierda hasta 3 cifras (o más si crece)
        return String.format("S%03d", num);
    }

    /**
     * Recupera el listado de socios desde BD.
     *
     * @return lista de socios (no nula)
     * @throws Exception si ocurre un error en el acceso al DAO
     */
    private List<Socio> pideSocios() throws Exception {
        return socioDAO.listaSocios(sesion);
    }

    /**
     * Obtiene el socio seleccionado en la tabla de la vista principal,
     * consultándolo por su código en la base de datos.
     *
     * @return el socio seleccionado; {@code null} si no hay selección o si
     * ocurre un error
     */
    private Socio obtenerSocioSeleccionado() {
        int fila = vSocio.jTablaSocios.getSelectedRow();
        if (fila == -1) {
            vMensajes.Mensaje(null, "error", "No se ha seleccionado ningún socio");
            return null;
        }
        String codSocio = (String) vSocio.jTablaSocios.getValueAt(fila, 0);
        Session s = sessionFactory.openSession();
        try {
            return socioDAO.numSocio(s, codSocio);
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error al buscar al socio");
            return null;
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    /**
     * Refresca el contenido de la tabla de socios en la vista principal,
     * recargando todos los registros desde la base de datos.
     */
    void actualizarTablaSocios() {
        Session s = sessionFactory.openSession();
        try {
            List<Socio> socios = socioDAO.listaSocios(s);
            GestionTablasSocio.vaciarTablaSocios();
            GestionTablasSocio.rellenarTablaSocios(new ArrayList<>(socios));
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error en la petición de socios");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }
}
