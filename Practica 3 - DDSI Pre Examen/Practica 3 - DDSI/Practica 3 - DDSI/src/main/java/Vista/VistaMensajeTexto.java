package Vista;

import javax.swing.JOptionPane;

/**
 * Clase encargada de mostrar mensajes de texto al usuario mediante cuadros de
 * diálogo de Swing.
 *
 * <p>
 * Permite mostrar mensajes de información, error, advertencia y preguntas,
 * determinando el tipo mediante el parámetro {@code tipo}.
 * </p>
 */
public class VistaMensajeTexto {

    /**
     * Muestra un cuadro de diálogo con un mensaje, un título y un tipo de
     * mensaje.
     *
     * <p>
     * Los valores permitidos para {@code tipo} son:
     * </p>
     *
     * <ul>
     * <li>{@code "info"} para mensajes informativos.</li>
     * <li>{@code "error"} para mensajes de error.</li>
     * <li>{@code "warning"} para advertencias.</li>
     * <li>{@code "pregunta"} para cuadros de pregunta.</li>
     * </ul>
     *
     * <p>
     * Si el tipo no coincide con ninguno de los anteriores o es {@code null},
     * se utilizará {@code INFORMATION_MESSAGE} por defecto.
     * </p>
     *
     * @param parent el componente padre del cuadro de diálogo (puede ser
     * {@code null})
     * @param mensaje el texto que se mostrará al usuario
     * @param titulo el título de la ventana del mensaje
     * @param tipo el tipo de mensaje a mostrar: "info", "error", "warning" o
     * "pregunta"
     */
    public void Mensaje(java.awt.Component parent, String mensaje, String titulo, String tipo) {
        int messageType = JOptionPane.INFORMATION_MESSAGE; // por defecto

        if (tipo != null) {
            switch (tipo.toLowerCase()) {
                case "error":
                    messageType = JOptionPane.ERROR_MESSAGE;
                    break;
                case "warning":
                    messageType = JOptionPane.WARNING_MESSAGE;
                    break;
                case "pregunta":
                    messageType = JOptionPane.QUESTION_MESSAGE;
                    break;
                case "info":
                    messageType = JOptionPane.INFORMATION_MESSAGE;
                default:
                    messageType = JOptionPane.INFORMATION_MESSAGE;
                    break;
            }
        }

        JOptionPane.showMessageDialog(parent, mensaje, titulo, messageType);
    }
}
