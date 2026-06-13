package Controlador; // El paquete al que pertenece esta clase (organización del proyecto)

import Config.HibernateUtil;          // Clase que contiene la configuración de Hibernate (crear SessionFactory)
import Vista.VistaConexion;           // Vista gráfica para introducir usuario y contraseña
import Vista.VistaMensajeTexto;
import java.awt.event.ActionEvent;    // Clase para representar un evento de acción (ej: clic en botón)
import java.awt.event.ActionListener; // Interfaz que se implementa para manejar eventos de acción
import org.hibernate.SessionFactory;  // Clase de Hibernate para gestionar las conexiones (fábrica de sesiones)

/**
 * Clase que gestiona las operaciones relacionadas con la conexión a la base de
 * datos mediante la interfaz gráfica. Implementa la interfaz ActionListener
 * para manejar eventos de acción en la interfaz de usuario
 */
public class ControladorConexion implements ActionListener {

    // Atributo que almacenará la fábrica de sesiones de Hibernate
    private SessionFactory sessionFactory = null;

    // Vista de la ventana de conexión (login)
    private final VistaConexion vConexion;
    // Vista para mostrar mensajes de alerta, error o información
    private final VistaMensajeTexto vMensaje;

    // Variables estáticas para almacenar las credenciales introducidas por el usuario
    public static String user;
    public static String pass;

    /**
     * Constructor de la clase: inicializa vistas y muestra la ventana de
     * conexión
     */
    public ControladorConexion() {
        vConexion = new VistaConexion();  // Se crea la vista de conexión (login)
        vMensaje = new VistaMensajeTexto();  // Se crea la vista de mensajes

        addListeners();                   // Se añaden los listeners a los botones

        vConexion.pack();
        vConexion.setLocationRelativeTo(null); // Centra la ventana en la pantalla
        vConexion.setResizable(false);
        vConexion.setVisible(true);            // Hace visible la ventana
    }

    /**
     * Método privado que registra este controlador como oyente de los botones
     */
    private void addListeners() {
        vConexion.BotonEntrar.addActionListener(this);   // El botón "BotonEntrar" será escuchado por este controlador
        vConexion.BotonCancelar.addActionListener(this); // El botón "BotonCancelar" también será escuchado
    }

    /**
     * Método que se ejecuta cuando ocurre un evento (por ejemplo, clic en un
     * botón)
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        // Dependiendo del comando del evento (texto asociado al botón) se decide qué hacer
        switch (e.getActionCommand()) {

            // Caso cuando se pulsa el botón "BotonEntrar"
            case "Entrar": {
                // Se recoge el usuario introducido en la vista
                user = vConexion.textoUsuario.getText().trim();
                // Se recoge la contraseña introducida y se convierte a String
                pass = new String(vConexion.textoPassword.getPassword());
                // Se intenta establecer la conexión con la base de datos
                try {
                    sessionFactory = conectarBD(user, pass);
                    // Si la conexión no se estableció correctamente
                    if (sessionFactory == null || sessionFactory.isClosed()) {
                        vMensaje.Mensaje(null, "Error al introducir las crendenciales", null, "error");
                    } else {
                        // Si la conexión fue correcta, se muestra mensaje informativo
                        vMensaje.Mensaje(null, "Conexión correcta con Hibernate \nVa a acceder a la aplicación", null, "info");
                        // Se cierra la ventana de conexión
                        vConexion.dispose();
                        // Se crea el controlador principal
                        new ControladorPrincipal(sessionFactory);
                    }
                } catch (Exception ex) {
                    HibernateUtil.close();
                    vMensaje.Mensaje(vConexion, "No se pudo conectar con la base d edatos. \nDetalle. " + ex.getMessage(), null, "error");
                }
            }

            break;
            // Caso cuando se pulsa el botón "BotonCancelar"
            case "Cancelar": {
                // Se muestra mensaje de salida
                vMensaje.Mensaje(vConexion, "Salida correcta de la aplicacion", null, "info");
                // Se cierra la ventana de conexión
                vConexion.dispose();
                // Se cierra completamente la aplicación
                System.exit(0);
            }

        }
    }

    /**
     * Método que intenta crear la SessionFactory utilizando la clase
     * HibernateUtil
     */
    public SessionFactory conectarBD(String user, String pass) {
        return HibernateUtil.buildSessionFactory(user, pass);
    }

}
