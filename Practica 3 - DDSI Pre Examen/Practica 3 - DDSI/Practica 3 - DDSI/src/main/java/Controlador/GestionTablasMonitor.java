package Controlador;

import Modelo.Monitor;
import Vista.VistaMonitor;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Utilidad estática para gestionar la tabla de monitores en la vista
 * {@link VistaMonitor}.
 *
 * <p>
 * Proporciona operaciones para:</p>
 * <ul>
 * <li>Inicializar el modelo de tabla con celdas no editables.</li>
 * <li>Configurar las columnas: cabeceras, tamaños y política de
 * autoajuste.</li>
 * <li>Rellenar la tabla con datos de objetos {@link Monitor}.</li>
 * <li>Vaciar completamente el contenido del modelo.</li>
 * </ul>
 *
 * <p>
 * Notas de uso:</p>
 * <ul>
 * <li>Llamar a {@link #inicializarTablaMonitores(VistaMonitor)} antes de
 * cualquier otra operación.</li>
 * <li>Configurar columnas mediante
 * {@link #dibujarTablaMonitores(VistaMonitor)}.</li>
 * <li>Actualizar datos usando {@link #vaciarTablaMonitores()} y luego
 * {@link #rellenarTablaMonitores(ArrayList)}.</li>
 * </ul>
 */
public class GestionTablasMonitor {

    static DefaultTableModel modeloTablaMonitores;

    /**
     * Inicializa el modelo de la tabla de monitores con un
     * {@link DefaultTableModel} en el que todas las celdas son no editables.
     *
     * @param vMonitor vista que contiene la tabla de monitores
     */
    public static void inicializarTablaMonitores(VistaMonitor vMonitor) {
        modeloTablaMonitores = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vMonitor.jTablaMonitores.setModel(modeloTablaMonitores);
    }

    /**
     * Configura la cabecera y las columnas de la tabla de monitores:
     * <ul>
     * <li>Define las cabeceras.</li>
     * <li>Activa AUTO_RESIZE_ALL_COLUMNS para equilibrar las columnas.</li>
     * <li>Establece anchos recomendados para cada columna.</li>
     * </ul>
     *
     * Columnas configuradas:
     * <ol>
     * <li>Código</li>
     * <li>Nombre</li>
     * <li>DNI</li>
     * <li>Teléfono</li>
     * <li>Correo</li>
     * <li>Fecha Incorporación</li>
     * <li>Nick</li>
     * </ol>
     *
     * @param vMonitor vista que contiene la tabla a configurar
     */
    public static void dibujarTablaMonitores(VistaMonitor vMonitor) {

        String[] columnasTabla = {"Código", "Nombre", "DNI", "Teléfono", "Correo", "Fecha Incorporación", "Nick"};
        modeloTablaMonitores.setColumnIdentifiers(columnasTabla);

        vMonitor.jTablaMonitores.getTableHeader().setResizingAllowed(false);
        vMonitor.jTablaMonitores.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // ponemos AUTO_RESIZE_ALL_COLUMNS para que las columnas estén equilibradas

        vMonitor.jTablaMonitores.getColumnModel().getColumn(0).setPreferredWidth(60);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(1).setPreferredWidth(220);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(2).setPreferredWidth(70);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(3).setPreferredWidth(70);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(4).setPreferredWidth(200);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(5).setPreferredWidth(150);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(6).setPreferredWidth(60);

    }

    /**
     * Rellena la tabla de monitores con los datos proporcionados.
     *
     * <p>
     * Inserta una fila por cada monitor, con las siguientes columnas: código,
     * nombre, DNI, teléfono, correo, fecha de entrada y nick.</p>
     *
     * @param monitores lista de monitores a añadir a la tabla
     */
    public static void rellenarTablaMonitores(ArrayList<Monitor> monitores) {

        Object[] fila = new Object[7];
        for (Monitor monitor : monitores) {
            fila[0] = monitor.getCodMonitor();
            fila[1] = monitor.getNombre();
            fila[2] = monitor.getDni();
            fila[3] = monitor.getTelefono();
            fila[4] = monitor.getCorreo();
            fila[5] = monitor.getFechaEntrada();
            fila[6] = monitor.getNick();

            modeloTablaMonitores.addRow(fila);
        }
    }

    /**
     * Elimina todas las filas del modelo de la tabla de monitores.
     * <p>
     * Se utiliza normalmente antes de un refresco de datos.</p>
     */
    public static void vaciarTablaMonitores() {
        while (modeloTablaMonitores.getRowCount() > 0) {
            modeloTablaMonitores.removeRow(0);
        }
    }

}
