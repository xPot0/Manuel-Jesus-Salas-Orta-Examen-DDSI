package Controlador;

import Modelo.Actividad;
import Vista.VistaActividad;
import Vista.VistaModSoc;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Utilidad estática para gestionar la tabla de actividades en
 * {@link VistaActividad}.
 *
 * <p>
 * Proporciona operaciones para:</p>
 * <ul>
 * <li>Inicializar el {@link DefaultTableModel} de la tabla con celdas no
 * editables.</li>
 * <li>Dibujar/Configurar columnas, anchos preferidos y modo de autoajuste.</li>
 * <li>Rellenar la tabla a partir de una lista de {@link Actividad}.</li>
 * <li>Vaciar por completo el contenido del modelo.</li>
 * </ul>
 *
 * <p>
 * Notas de uso:</p>
 * <ul>
 * <li>Llamar primero a {@link #inicializarTablaActividades(VistaActividad)}
 * para asignar el modelo.</li>
 * <li>Después, invocar {@link #dibujarTablaActividades(VistaActividad)} para
 * configurar cabecera y columnas.</li>
 * <li>Para refrescar datos, usar {@link #vaciarTablaActividades()} y luego
 * {@link #rellenarTablaActividades(ArrayList)}.</li>
 * </ul>
 */
public class GestionTablasActividad {

    static DefaultTableModel modeloTablaActividades;
    static DefaultTableModel modeloTablaActualizacion;

    /**
     * Inicializa el modelo de la tabla de la vista con un
     * {@link DefaultTableModel} que marca todas las celdas como no editables.
     *
     * @param vActividad vista que contiene la tabla a inicializar
     */
    public static void inicializarTablaActividades(VistaActividad vActividad) {
        modeloTablaActividades = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vActividad.jTablaActividades.setModel(modeloTablaActividades);
    }
    
    public static void inicializarTablaActividadesSoc(VistaModSoc vsoc) {
        modeloTablaActividades = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vsoc.tabla.setModel(modeloTablaActividades);
    }

    /**
     * Configura cabeceras, anchos y política de autoajuste de columnas de la
     * tabla.
     *
     * <p>
     * Columnas:</p>
     * <ol>
     * <li>Código</li>
     * <li>Nombre</li>
     * <li>Día</li>
     * <li>Hora</li>
     * <li>Descripción</li>
     * <li>Precio</li>
     * <li>Monitor Responsable</li>
     * </ol>
     *
     * @param vActividad vista que contiene la tabla a configurar
     */
    public static void dibujarTablaActividades(VistaActividad vActividad) {

        String[] columnasTabla = {"Código", "Nombre", "Día", "Hora", "Descripción", "Precio", "Monitor Responsable"};
        modeloTablaActividades.setColumnIdentifiers(columnasTabla);

        vActividad.jTablaActividades.getTableHeader().setResizingAllowed(false);
        vActividad.jTablaActividades.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // ponemos AUTO_RESIZE_ALL_COLUMNS para que las columnas estén equilibradas

        vActividad.jTablaActividades.getColumnModel().getColumn(0).setPreferredWidth(60);
        vActividad.jTablaActividades.getColumnModel().getColumn(1).setPreferredWidth(175);
        vActividad.jTablaActividades.getColumnModel().getColumn(2).setPreferredWidth(70);
        vActividad.jTablaActividades.getColumnModel().getColumn(3).setPreferredWidth(40);
        vActividad.jTablaActividades.getColumnModel().getColumn(4).setPreferredWidth(300);
        vActividad.jTablaActividades.getColumnModel().getColumn(5).setPreferredWidth(40);
        vActividad.jTablaActividades.getColumnModel().getColumn(6).setPreferredWidth(240);

    }
    
    public static void dibujarTablaActividadesSoc(VistaModSoc vsoc) {

        String[] columnasTabla = {"Nombre", "Día", "Hora", "Precio"};
        modeloTablaActividades.setColumnIdentifiers(columnasTabla);

        vsoc.tabla.getTableHeader().setResizingAllowed(false);
        vsoc.tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // ponemos AUTO_RESIZE_ALL_COLUMNS para que las columnas estén equilibradas
        vsoc.tabla.getColumnModel().getColumn(0).setPreferredWidth(175);
        vsoc.tabla.getColumnModel().getColumn(1).setPreferredWidth(70);
        vsoc.tabla.getColumnModel().getColumn(2).setPreferredWidth(40);
        vsoc.tabla.getColumnModel().getColumn(3).setPreferredWidth(40);

    }

    /**
     * Rellena la tabla con una lista de actividades.
     *
     * <p>
     * Para cada actividad, inserta una fila con 7 columnas: id, nombre, día,
     * hora, descripción, precio base mes y nombre del monitor responsable (si
     * existe).</p>
     *
     * @param actividades lista de actividades a mostrar (no nula; si está
     * vacía, no se añade ninguna fila)
     */
    public static void rellenarTablaActividades(ArrayList<Actividad> actividades) {

        Object[] fila = new Object[7];
        for (Actividad actividad : actividades) {
            fila[0] = actividad.getIdActividad();
            fila[1] = actividad.getNombre();
            fila[2] = actividad.getDia();
            fila[3] = actividad.getHora();
            fila[4] = actividad.getDescripcion();
            fila[5] = actividad.getPrecioBaseMes();
            if (actividad.getMonitorResponsable() != null) {
                fila[6] = actividad.getMonitorResponsable().getNombre();
            } else {
                fila[6] = "";
            }

            modeloTablaActividades.addRow(fila);
        }
    }
    
    public static void rellenarTablaActividadesSoc(ArrayList<Actividad> actividades) {

        Object[] fila = new Object[7];
        for (Actividad actividad : actividades) {
            fila[0] = actividad.getNombre();
            fila[1] = actividad.getDia();
            fila[2] = actividad.getHora();
            fila[3] = actividad.getPrecioBaseMes();

            modeloTablaActividades.addRow(fila);
        }
    }

    /**
     * Elimina todas las filas del modelo de tabla de actividades.
     */
    public static void vaciarTablaActividades() {
        while (modeloTablaActividades.getRowCount() > 0) {
            modeloTablaActividades.removeRow(0);
        }
    }
}
