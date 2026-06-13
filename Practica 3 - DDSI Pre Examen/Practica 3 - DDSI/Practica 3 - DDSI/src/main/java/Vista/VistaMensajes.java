package Vista;

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Clase encargada de gestionar la visualización de mensajes tanto en consola
 * como en cuadros de diálogo de Swing.
 *
 * <p>
 * Proporciona métodos para mostrar información, avisos y errores al usuario
 * mediante {@link JOptionPane}, además de métodos para imprimir mensajes
 * simples en la consola.
 * </p>
 */
public class VistaMensajes {

    /**
     * Muestra un mensaje simple en la consola.
     *
     * @param texto el texto a imprimir
     */
    public void mensajeConsola(String texto) {
        System.out.println(texto);
    }

    /**
     * Muestra un bloque de mensaje de error en la consola, delimitado
     * visualmente por líneas separadoras.
     *
     * @param texto el mensaje de error a imprimir
     */
    public void mensajeError(String texto) {
        System.out.println("\n*************************************");
        System.out.println(texto);
        System.out.println("*************************************");
    }

    /**
     * Muestra un cuadro de diálogo con un mensaje para el usuario.
     *
     * <p>
     * El tipo de mensaje se determina por el parámetro {@code tipoMensaje}, que
     * puede ser:
     * </p>
     *
     * <ul>
     * <li>{@code "info"} para mostrar un mensaje informativo.</li>
     * <li>{@code "error"} para mostrar un mensaje de error.</li>
     * <li>{@code "atencion"} para mostrar un mensaje de advertencia.</li>
     * </ul>
     *
     * @param C el componente padre del diálogo (puede ser {@code null})
     * @param tipoMensaje el tipo de mensaje a mostrar: "info", "error" o
     * "atencion"
     * @param texto el texto que se mostrará en el cuadro de diálogo
     */
    public void Mensaje(Component C, String tipoMensaje, String texto) {
        switch (tipoMensaje) {
            case "info":
                JOptionPane.showMessageDialog(C, texto, "Información", JOptionPane.INFORMATION_MESSAGE);
                break;

            case "error":
                JOptionPane.showMessageDialog(C, texto, "Error", JOptionPane.ERROR_MESSAGE);
                break;

            case "atencion":
                JOptionPane.showMessageDialog(C, texto, "Atención", JOptionPane.WARNING_MESSAGE);
                break;
        }
    }
}
