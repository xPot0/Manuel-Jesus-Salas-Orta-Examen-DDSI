package Modelo;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * DAO (Data Access Object) para la entidad {@link Monitor}.
 *
 * <p>
 * Proporciona operaciones de persistencia y consulta relacionadas con
 * monitores:</p>
 * <ul>
 * <li>CRUD básico: insertar, actualizar y eliminar.</li>
 * <li>Búsqueda por código (clave primaria).</li>
 * <li>Listado completo usando la {@code NamedQuery}
 * {@code Monitor.findAll}.</li>
 * <li>Obtención del último código de monitor existente.</li>
 * </ul>
 *
 * <p>
 * <b>Gestión de sesiones/transacciones:</b> las sesiones y transacciones de
 * Hibernate deben gestionarse externamente (abrir/cerrar sesión y delimitar
 * transacciones), a menos que se indique lo contrario en el método.</p>
 */
public class MonitorDAO {

    /**
     * Crea una nueva instancia del DAO de monitores.
     */
    public MonitorDAO() {
    }

    /**
     * Inserta un monitor en la base de datos.
     *
     * @param sesion sesión de Hibernate abierta
     * @param monitor entidad a persistir
     * @throws Exception si ocurre un error durante la operación
     */
    public void insertaMonitor(Session sesion, Monitor monitor) throws Exception {
        sesion.persist(monitor);
    }

    /**
     * Actualiza los datos de un monitor existente.
     *
     * @param sesion sesión de Hibernate abierta
     * @param monitor entidad con los cambios a aplicar
     * @throws Exception si ocurre un error durante la operación
     */
    public void actualizaMonitor(Session sesion, Monitor monitor) throws Exception {
        sesion.merge(monitor);
    }

    /**
     * Elimina un monitor existente.
     *
     * @param sesion sesión de Hibernate abierta
     * @param monitor entidad gestionada a eliminar
     * @throws Exception si ocurre un error durante la operación
     */
    public void bajaMonitor(Session sesion, Monitor monitor) throws Exception {
        sesion.remove(monitor);
    }

    /**
     * Recupera un monitor por su código (clave primaria).
     *
     * @param sesion sesión de Hibernate abierta
     * @param cod código del monitor (por ejemplo, {@code "M001"})
     * @return el monitor si existe; {@code null} en caso contrario
     * @throws Exception si ocurre un error durante la lectura
     */
    public Monitor codMonitor(Session sesion, String cod) throws Exception {
        return sesion.get(Monitor.class, cod);
    }

    /**
     * Devuelve el listado completo de monitores.
     *
     * <p>
     * Usa la {@code NamedQuery} {@code Monitor.findAll} definida en la
     * entidad.</p>
     *
     * @param sesion sesión de Hibernate abierta
     * @return lista de monitores (posiblemente vacía, nunca nula)
     * @throws Exception si ocurre un error durante la consulta
     */
    public List<Monitor> listaMonitores(Session sesion) throws Exception {
        Query consulta = sesion.createNamedQuery("Monitor.findAll", Monitor.class);
        return ((ArrayList<Monitor>) consulta.getResultList());
    }

    /**
     * Obtiene el mayor código de monitor existente en la tabla.
     *
     * <p>
     * Ejemplo: si existen {@code M001}, {@code M015} y {@code M010}, devuelve
     * {@code M015}.
     *
     * <p>
     * <b>Nota:</b> si la tabla estuviera vacía, {@code getSingleResult()}
     * podría devolver {@code null}. Si quieres cubrir ese caso, puedes adaptar
     * el retorno, por ejemplo:
     *
     * <pre>{@code
     * Object r = consulta.getSingleResult();
     * return r != null ? r.toString() : "M000";
     * }</pre>
     *
     * @param sesion sesión de Hibernate abierta
     * @return el código más alto encontrado (como cadena)
     * @throws Exception si ocurre un error durante la consulta
     */
    public String ultimoMonitor(Session sesion) throws Exception {
        Query consulta = sesion.createNativeQuery("SELECT MAX(m.codMonitor) FROM MONITOR m"); 
        return consulta.getSingleResult().toString();
    }

    public Monitor nombreMonitro(Session sesion, String dni) throws Exception {
       Query consulta = sesion.createNamedQuery("Monitor.findByDni", Monitor.class).setParameter("dni", dni);
        return  (Monitor) consulta.getSingleResult();
    }
    
        

}
