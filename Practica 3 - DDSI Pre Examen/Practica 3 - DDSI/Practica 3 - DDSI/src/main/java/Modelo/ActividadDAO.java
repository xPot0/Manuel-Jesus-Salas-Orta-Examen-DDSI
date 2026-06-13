package Modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import javax.swing.JOptionPane;

/**
 * DAO (Data Access Object) para la entidad {@link Actividad}.
 *
 * <p>
 * Proporciona operaciones de acceso y manipulación de datos, incluyendo:</p>
 * <ul>
 * <li>CRUD básico (insertar, actualizar, eliminar, buscar por id y por
 * nombre).</li>
 * <li>Consultas específicas (por día, por monitor responsable, todas las
 * actividades).</li>
 * <li>Obtención de socios inscritos en una actividad (relación
 * ManyToMany).</li>
 * <li>Ejecución de procedimiento almacenado para estadísticas.</li>
 * <li>Utilidades como obtener el último identificador y el intercambio de horas
 * entre actividades.</li>
 * </ul>
 *
 * <p>
 * <b>Nota:</b> Este DAO asume que la sesión de Hibernate se gestiona fuera del
 * método (apertura/cierre y transacciones), salvo allí donde se indica
 * explícitamente.</p>
 */
public class ActividadDAO {

    /**
     * Crea una nueva instancia del DAO de Actividad.
     */
    public ActividadDAO() {
    }

    /**
     * Devuelve la lista de socios inscritos en una actividad.
     *
     * <p>
     * La relación se obtiene a través del ManyToMany definido en la entidad
     * {@link Actividad}.</p>
     *
     * @param sesion sesión de Hibernate abierta
     * @param idActividad identificador de la actividad (p. ej., "AC01")
     * @return lista de socios inscritos (puede estar vacía, nunca nula)
     * @throws Exception si la actividad no existe o si se produce un error de
     * acceso
     */
    public ArrayList<Socio> sociosInscritosEnActividad(Session sesion, String idActividad) throws Exception {
        try {
            // Buscar la actividad
            Actividad actividad = idActividad(sesion, idActividad);

            if (actividad == null) {
                throw new Exception("Actividad no encontrada");
            }

            // Como tenemos una relación ManyToMany, los socios están en la colección
            Set<Socio> sociosSet = actividad.getSocios();

            if (sociosSet == null) {
                return new ArrayList<>(); // Devolvemos la lista vacía si no hay socios
            }

            // Convertir Set a ArrayList
            return new ArrayList<>(sociosSet);

        } catch (Exception ex) {
            throw new Exception("Error al obtener socios inscritos: " + ex.getMessage());
        }
    }

    /**
     * Ejecuta el procedimiento almacenado {@code EstadisticasActividad} y
     * muestra el resultado en una ventana modal con {@link JOptionPane}.
     *
     * <p>
     * Parámetros del SP:</p>
     * <ul>
     * <li>Entrada: {@code p_idActividad} (String)</li>
     * <li>Salida: {@code p_numSocios} (Integer), {@code p_edadMedia} (Double),
     * {@code p_catFrecuente} (Character), {@code p_ingresos} (Double)</li>
     * </ul>
     *
     * @param session sesión de Hibernate abierta
     * @param idActividad identificador de la actividad objetivo
     * @throws Exception si falla la ejecución o lectura de resultados
     */
    public void verEstadisticas(Session session, String idActividad) throws Exception {
        // Creamos la query para el procedimiento almacenado
        StoredProcedureQuery query = session.createStoredProcedureQuery("EstadisticasActividad");

        // Registramos los parámetros (1 de entrada y 4 de salida)
        query.registerStoredProcedureParameter("p_idActividad", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("p_numSocios", Integer.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("p_edadMedia", Double.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("p_catFrecuente", Character.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("p_ingresos", Double.class, ParameterMode.OUT);

        // Pasamos el valor de entrada (el código de la actividad seleccionada)
        query.setParameter("p_idActividad", idActividad);

        query.execute();

        // Leemos los resultados
        Integer numSocios = (Integer) query.getOutputParameterValue("p_numSocios");
        Double edadMedia = (Double) query.getOutputParameterValue("p_edadMedia");
        Character catFrecuente = (Character) query.getOutputParameterValue("p_catFrecuente");
        Double ingresos = (Double) query.getOutputParameterValue("p_ingresos");

        // Preparamos el mensaje para la ventana
        String categoriaTexto = (catFrecuente != null) ? catFrecuente.toString() : "Ninguna";

        String mensaje = String.format("""
                     ESTADÍSTICAS DE LA ACTIVIDAD: %s
                     --------------------------------------------------
                     Socios inscritos:     %d
                     Edad media:           %.0f años
                     Categoría frecuente:  %s
                     Ingresos mensuales:   %.2f €
                     """,
                idActividad, numSocios, edadMedia, categoriaTexto, ingresos);

        // Mostramos la ventana modal
        JOptionPane.showMessageDialog(null, mensaje, "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Inserta una actividad nueva en la base de datos.
     *
     * @param sesion sesión de Hibernate abierta (transacción gestionada
     * externamente)
     * @param actividad entidad a persistir
     * @throws Exception si falla la operación de persistencia
     */
    public void insertaActividad(Session sesion, Actividad actividad) throws Exception {
        sesion.persist(actividad);
    }

    /**
     * Actualiza los datos de una actividad existente.
     *
     * @param sesion sesión de Hibernate abierta (transacción gestionada
     * externamente)
     * @param actividad entidad con los cambios a guardar
     * @throws Exception si falla la operación de actualización
     */
    public void actualizaActividad(Session sesion, Actividad actividad) throws Exception {
        sesion.merge(actividad);
    }

    /**
     * Elimina una actividad existente.
     *
     * @param sesion sesión de Hibernate abierta (transacción gestionada
     * externamente)
     * @param actividad entidad gestionada a eliminar
     * @throws Exception si falla la operación de eliminación
     */
    public void eliminaActividad(Session sesion, Actividad actividad) throws Exception {
        sesion.remove(actividad);
    }

    /**
     * Recupera una actividad por su identificador.
     *
     * @param sesion sesión de Hibernate abierta
     * @param idAct identificador (p. ej., "AC01")
     * @return la actividad encontrada o {@code null} si no existe
     * @throws Exception si ocurre un error durante la lectura
     */
    public Actividad idActividad(Session sesion, String idAct) throws Exception {
        return sesion.get(Actividad.class, idAct);
    }

    /**
     * Devuelve las actividades impartidas en un día concreto.
     *
     * @param sesion sesión de Hibernate abierta
     * @param dia nombre del día (p. ej., "Lunes")
     * @return lista de actividades del día indicado (puede estar vacía)
     * @throws Exception si ocurre un error de consulta
     */
    public ArrayList<Actividad> diaActividad(Session sesion, String dia) throws Exception {
        Query consulta = sesion.createQuery("FROM Actividad a WHERE a.dia = :dia", Actividad.class);
        consulta.setParameter("dia", dia);
        return (ArrayList<Actividad>) consulta.getResultList();
    }

    /**
     * Recupera una actividad por su nombre.
     *
     * <p>
     * Usa {@code uniqueResult()} para devolver {@code null} si no existe,
     * evitando lanzar excepción por ausencia de resultados.</p>
     *
     * @param sesion sesión de Hibernate abierta
     * @param nombre nombre exacto de la actividad
     * @return actividad encontrada o {@code null} si no existe
     */
    public Actividad nombreActividad(Session sesion, String nombre) throws Exception {
        try {
            Query consulta = sesion.createQuery("FROM Actividad a WHERE a.nombre = :nombre", Actividad.class);
            consulta.setParameter("nombre", nombre);
            return (Actividad) consulta.uniqueResult(); // Cambiado de getSingleResult() a uniqueResult()
        } catch (Exception ex) {
            // Si no se encuentra la actividad, uniqueResult() retorna null en lugar de lanzar excepción
            return null;
        }
    }

    /**
     * Obtiene una lista de actividades cuyo nombre coincide exactamente con el
     * nombre proporcionado.
     *
     * <p>
     * Realiza una consulta HQL filtrando por el nombre de la actividad.
     * Devuelve una lista con todas las coincidencias encontradas.
     * </p>
     *
     * @param sesion la sesión de Hibernate utilizada para ejecutar la consulta
     * @param nombre el nombre de la actividad a buscar
     * @return una lista de actividades con el nombre indicado; o {@code null}
     * si ocurre una excepción durante la consulta
     * @throws Exception si se produce un error inesperado durante la ejecución
     * de la consulta
     */
    public List<Actividad> nombreActividadLista(Session sesion, String nombre) throws Exception {
        try {
            Query consulta = sesion.createQuery("FROM Actividad a WHERE a.nombre = :nombre", Actividad.class);
            consulta.setParameter("nombre", nombre);
            return consulta.getResultList();// Cambiado de getSingleResult() a uniqueResult()
        } catch (Exception ex) {
            // Si no se encuentra la actividad, uniqueResult() retorna null en lugar de lanzar excepción
            return null;
        }
    }

    /**
     * Devuelve el listado completo de actividades.
     *
     * @param sesion sesión de Hibernate abierta
     * @return lista de actividades (posiblemente vacía)
     * @throws Exception si ocurre un error de consulta
     */
    public List<Actividad> listaActividades(Session sesion) throws Exception {
        Query consulta = sesion.createNamedQuery("Actividad.findAll", Actividad.class);
        return ((ArrayList<Actividad>) consulta.getResultList());
    }

    /**
     * Devuelve las actividades de las que el monitor es responsable.
     *
     * <p>
     * Si la colección en el monitor es {@code null}, retorna una lista
     * vacía.</p>
     *
     * @param sesion sesión de Hibernate abierta (no utilizada aquí, pero
     * coherente con la firma)
     * @param m monitor a consultar
     * @return lista de actividades del monitor (nunca nula)
     * @throws Exception si ocurre un error de acceso
     */
    public List<Actividad> actividadesMonitorResponsable(Session sesion, Monitor m) throws Exception {
        // Verificamos si es null para evitar errores
        if (m.getActividadesResponsable() == null) {
            return new ArrayList<>();
        }
        // Creamos un ArrayList nuevo pasando la colección dentro del paréntesis
        return new ArrayList<>(m.getActividadesResponsable());
    }

    /**
     * Obtiene el mayor identificador de actividad existente.
     *
     * @param sesion sesión de Hibernate abierta
     * @return el id máximo encontrado (p. ej. "AC09") o "ACT000" si no hay
     * registros
     * @throws Exception si ocurre un error durante la consulta
     */
    public String ultimaActividad(Session sesion) throws Exception {
        Query consulta = sesion.createNativeQuery("SELECT MAX(a.idActividad) FROM ACTIVIDAD a");
        Object result = consulta.getSingleResult();
        return result != null ? result.toString() : "ACT000"; // Manejar el caso de cuando no hay actividades
    }

    /**
     * Intercambia la hora entre dos actividades, identificadas por su nombre.
     *
     * <p>
     * Inicia, valida y gestiona internamente la transacción. Si alguna
     * actividad no existe, lanza una excepción descriptiva, y realiza
     * rollback.</p>
     *
     * @param sesion sesión de Hibernate abierta
     * @param nombreActividad1 nombre de la primera actividad
     * @param nombreActividad2 nombre de la segunda actividad
     * @throws Exception si falla la validación, el merge o la transacción
     */
    public void intercambiarHorasPorNombres(Session sesion, String nombreActividad1, String nombreActividad2) throws Exception {
        Transaction tr = null;
        try {
            tr = sesion.beginTransaction();

            // Buscar actividades por nombre
            Actividad a1 = nombreActividad(sesion, nombreActividad1);
            Actividad a2 = nombreActividad(sesion, nombreActividad2);

            // Validar que se encontraron ambas actividades
            if (a1 == null && a2 == null) {
                throw new Exception("No se encontraron las actividades: " + nombreActividad1 + " y " + nombreActividad2);
            } else if (a1 == null) {
                throw new Exception("No se encontró la actividad: " + nombreActividad1);
            } else if (a2 == null) {
                throw new Exception("No se encontró la actividad: " + nombreActividad2);
            }

            // Intercambiar horas
            int horaTemp = a1.getHora();
            a1.setHora(a2.getHora());
            a2.setHora(horaTemp);

            sesion.merge(a1);
            sesion.merge(a2);

            tr.commit();

        } catch (Exception ex) {
            if (tr != null) {
                tr.rollback();
            }
            throw new Exception("Error intercambiando horas: " + ex.getMessage(), ex);
        }
    }
}
