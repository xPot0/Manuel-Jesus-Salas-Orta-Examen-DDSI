package Modelo;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * DAO (Data Access Object) para la entidad {@link Socio}.
 *
 * <p>
 * Proporciona operaciones de persistencia y consulta relacionadas con
 * socios:</p>
 * <ul>
 * <li>CRUD básico: insertar, actualizar y eliminar.</li>
 * <li>Búsqueda por número de socio (clave primaria), DNI y nombre.</li>
 * <li>Gestión de inscripciones a actividades (ManyToMany bidireccional).</li>
 * <li>Listado completo mediante la {@code NamedQuery}
 * {@code Socio.findAll}.</li>
 * <li>Obtención del último identificador de socio existente.</li>
 * </ul>
 *
 * <p>
 * <b>Gestión de sesiones/transacciones:</b> las sesiones y transacciones de
 * Hibernate deben gestionarse externamente (apertura/cierre y demarcación de
 * transacciones), excepto en los métodos de inscripción/desinscripción, donde
 * se asume que se llaman dentro de una transacción activa.</p>
 */
public class SocioDAO {

    /**
     * Crea una nueva instancia del DAO de socios.
     */
    public SocioDAO() {
    }

    /**
     * Inserta un socio en la base de datos.
     *
     * @param sesion sesión de Hibernate abierta
     * @param socio entidad a persistir
     * @throws Exception si ocurre un error durante la operación
     */
    public void insertaSocio(Session sesion, Socio socio) throws Exception {
        sesion.persist(socio);
    }

    /**
     * Actualiza los datos de un socio existente.
     *
     * @param sesion sesión de Hibernate abierta
     * @param socio entidad con los cambios a aplicar
     * @throws Exception si ocurre un error durante la operación
     */
    public void actualizaSocio(Session sesion, Socio socio) throws Exception {
        sesion.merge(socio);
    }

    /**
     * Elimina (da de baja) a un socio existente.
     *
     * @param sesion sesión de Hibernate abierta
     * @param socio entidad gestionada a eliminar
     * @throws Exception si ocurre un error durante la operación
     */
    public void bajaSocio(Session sesion, Socio socio) throws Exception {
        sesion.remove(socio);
    }

    /**
     * Recupera un socio por su número de socio (clave primaria).
     *
     * @param sesion sesión de Hibernate abierta
     * @param numSocio identificador del socio (p. ej., {@code "S001"})
     * @return el socio si existe; {@code null} en caso contrario
     * @throws Exception si ocurre un error de lectura
     */
    public Socio numSocio(Session sesion, String numSocio) throws Exception {
        return sesion.get(Socio.class, numSocio);
    }

    /**
     * Inscribe a un socio en una actividad (relación ManyToMany bidireccional).
     *
     * <p>
     * Este método añade la actividad al conjunto del socio y el socio al
     * conjunto de la actividad, y posteriormente hace {@code merge(s)} para
     * persistir el cambio. Debe ejecutarse dentro de una transacción
     * activa.</p>
     *
     * @param sesion sesión de Hibernate abierta y con transacción activa
     * @param s socio a inscribir
     * @param a actividad objetivo
     */
    public void inscribirSocio(org.hibernate.Session sesion, Modelo.Socio s, Modelo.Actividad a) {
        s.getActividades().add(a); // Añadimos la actividad al socio
        a.getSocios().add(s);      // Añadimos el socio a la actividad (bidireccional)
        sesion.merge(s);           // Guardamos el cambio
    }

    /**
     * Desinscribe a un socio de una actividad (relación ManyToMany
     * bidireccional).
     *
     * <p>
     * Este método elimina la actividad del conjunto del socio y el socio del
     * conjunto de la actividad, y posteriormente hace {@code merge(s)} para
     * persistir el cambio. Debe ejecutarse dentro de una transacción
     * activa.</p>
     *
     * @param sesion sesión de Hibernate abierta y con transacción activa
     * @param s socio a desinscribir
     * @param a actividad objetivo
     */
    public void desinscribirSocio(org.hibernate.Session sesion, Modelo.Socio s, Modelo.Actividad a) {
        s.getActividades().remove(a);
        a.getSocios().remove(s);
        sesion.merge(s);
    }

    /**
     * Busca un socio por su DNI.
     *
     * <p>
     * Utiliza {@code getSingleResult()}, que lanza excepción si no hay
     * resultados o hay más de uno. Si prefieres un comportamiento que devuelva
     * {@code null} cuando no existe, puedes cambiar a
     * {@code uniqueResultOptional().orElse(null)} en tu entorno.</p>
     *
     * @param sesion sesión de Hibernate abierta
     * @param dni DNI a buscar
     * @return el socio encontrado
     * @throws Exception si no existe, hay duplicados o falla la consulta
     */
    public Socio dniSocio(Session sesion, String dni) throws Exception {
        Query consulta = sesion.createQuery("FROM Socio s WHERE s.dni = :dni", Socio.class).setParameter("dni", dni);
        return ((Socio) consulta.getSingleResult());
    }

    /**
     * Busca un socio por su nombre (exacto).
     *
     * <p>
     * Utiliza {@code getSingleResult()}, que lanza excepción si no hay
     * resultados o hay más de uno. Si existe la posibilidad de duplicados,
     * considera usar {@code getResultList()} y manejar la lista resultante.</p>
     *
     * @param sesion sesión de Hibernate abierta
     * @param nombre nombre exacto a buscar
     * @return el socio encontrado
     * @throws Exception si no existe, hay duplicados o falla la consulta
     */
    public Socio nombreSocio(Session sesion, String nombre) throws Exception {
        Query consulta = sesion.createQuery("FROM Socio s WHERE s.nombre = :nombre", Socio.class).setParameter("nombre", nombre);
        return ((Socio) consulta.getSingleResult());
    }

    /**
     * Devuelve el listado completo de socios.
     *
     * <p>
     * Usa la {@code NamedQuery} {@code Socio.findAll} definida en la
     * entidad.</p>
     *
     * @param sesion sesión de Hibernate abierta
     * @return lista de socios (posiblemente vacía, nunca nula)
     * @throws Exception si ocurre un error durante la consulta
     */
    public List<Socio> listaSocios(Session sesion) throws Exception {
        Query consulta = sesion.createNamedQuery("Socio.findAll", Socio.class);
        return ((ArrayList<Socio>) consulta.getResultList());
    }

    /**
     * Obtiene el mayor número de socio existente (máximo lexicográfico del
     * código).
     *
     * <p>
     * Ejemplo: si existen {@code S001}, {@code S015} y {@code S010}, devuelve
     * {@code S015}.
     *
     * <p>
     * <b>Nota:</b> si la tabla estuviera vacía, {@code getSingleResult()}
     * podría devolver {@code null}. Si quieres cubrir ese caso, puedes adaptar
     * el retorno, por ejemplo:
     *
     * <pre>{@code
     * Object r = consulta.getSingleResult();
     * return r != null ? r.toString() : "S000";
     * }</pre>
     *
     * @param sesion sesión de Hibernate abierta
     * @return el código más alto encontrado como cadena
     * @throws Exception si ocurre un error durante la consulta
     */
    public String ultimoSocio(Session sesion) throws Exception {
        Query consulta = sesion.createNativeQuery("SELECT MAX(s.numeroSocio) FROM SOCIO s");
        return consulta.getSingleResult().toString();
    }
    
    public Socio socioID(Session sesion, String numeroSocio) throws Exception {
       Query consulta = sesion.createNamedQuery("Socio.findByNumeroSocio", Socio.class).setParameter("numeroSocio", numeroSocio);
        return  (Socio) consulta.getSingleResult();
    }

}
