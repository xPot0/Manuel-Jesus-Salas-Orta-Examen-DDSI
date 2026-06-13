package Aplicacion;

import Controlador.ControladorConexion;
import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.UIManager;

/**
 * Punto de entrada principal de la aplicación.
 *
 * <p>
 * La clase {@code Practica3} contiene el método {@code main}, encargado de
 * iniciar el flujo de ejecución de la aplicación. Su única función es crear una
 * instancia de {@link ControladorConexion}, que a su vez inicializa la conexión
 * y el resto de componentes necesarios para arrancar el sistema.</p>
 */
public class Practica3 {

    /**
     * Método principal de la aplicación.
     *
     * <p>
     * Es invocado por la JVM al ejecutar el programa. Inicializa el controlador
     * responsable de establecer la conexión inicial con el sistema (por
     * ejemplo, conexión a la base de datos o carga de configuración).</p>
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        try 
        {
            UIManager.setLookAndFeel(new FlatDarculaLaf()); //Aplica un tema visual oscuro a toda la aplicación
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
        }
        
        
        new ControladorConexion();
    }
}
