package stateless;

import javax.ejb.Stateless;
import javax.ejb.EJB;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.NoResultException;

import java.util.Calendar;
import java.util.Collection;

import model.Designacion;
import model.InstanciaDesignacion;
import model.Tipo;

@Stateless
public class InstanciaDesignacionServiceBean implements InstanciaDesignacionService {
    @PersistenceContext(unitName = "partesDocentesEscuela")
    protected EntityManager em;

    // Inyecta el stateless de TipoDesignacion
    @EJB
    private TipoDesignacionService tipoDesignacionService;

    // Inyecta el stateless de Division
    @EJB
    private DivisionService divisionService;

    public Collection<Designacion> designacionesDadaInstanciaDesignacion(int idInstanciaDesignacion) {
        return em.createQuery(
                "SELECT d FROM Designacion d WHERE d.instanciaDesignacion.id = :idInstanciaDesignacion",
                Designacion.class)
                .setParameter("idInstanciaDesignacion", idInstanciaDesignacion)
                .getResultList();
    }

    public InstanciaDesignacion create(InstanciaDesignacion instanciaDesignacion) {

        // Aquí completa los datos faltantes de TipoDesignacion.
        instanciaDesignacion.setTipoDesignacion(
                tipoDesignacionService.findByNombre(instanciaDesignacion.getTipoDesignacion().getNombre()));

        if (instanciaDesignacion.getTipoDesignacion().getTipo().equals(Tipo.ESPACIO_CURRICULAR)) {
            // Aquí completa los datos faltantes de Division
            instanciaDesignacion.setDivision(
                    divisionService.findByNumDivision(instanciaDesignacion.getDivision().getNumDivision()));
        }

        em.persist(instanciaDesignacion);

        return instanciaDesignacion;

    }

    @Override
    public InstanciaDesignacion instanciaEnElPeriodo(int id, Calendar fechaInicio, Calendar fechaFin) {
        try {
            return em.createQuery(
                    "select i from InstanciaDesignacion i where (i.id = :id) and (:desde >= i.fechaInicio) AND (:hasta <= i.fechaFin or i.fechaFin is null)",
                    InstanciaDesignacion.class)
                    .setParameter("id", id)
                    .setParameter("desde", fechaInicio)
                    .setParameter("hasta", fechaFin)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public Collection<InstanciaDesignacion> search(String busqueda) {
        return em.createQuery(
                "select i from InstanciaDesignacion i where CONCAT(UPPER(i.tipoDesignacion.nombre), '') LIKE CONCAT('%',UPPER(:nombre),'%')",
                InstanciaDesignacion.class)
                .setParameter("nombre", busqueda)
                .getResultList();
    }

    public InstanciaDesignacion find(int id) {
        return em.find(InstanciaDesignacion.class, id);
    }

    public InstanciaDesignacion find(InstanciaDesignacion instancia) {
        try {
            return em.createQuery(
                    "select e from InstanciaDesignacion e where e.cargaHoraria = :cargaHoraria and e.tipoDesignacion.nombre = :nombre",
                    InstanciaDesignacion.class)
                    .setParameter("cargaHoraria", instancia.getCargaHoraria())
                    .setParameter("nombre", instancia.getTipoDesignacion().getNombre())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public Collection<InstanciaDesignacion> findAll() {
        try {
            return em.createQuery(
                    "select e from InstanciaDesignacion e", InstanciaDesignacion.class)
                    .getResultList();
        } catch (NoResultException e) {
            return null;
        }
    }

    public InstanciaDesignacion delete(int id) {
        InstanciaDesignacion instanciaDesignacion = em.find(InstanciaDesignacion.class, id);

        if (instanciaDesignacion != null)
            em.remove(instanciaDesignacion);
        return instanciaDesignacion;
    }

    public InstanciaDesignacion update(InstanciaDesignacion instanciaDesignacion) {
        em.merge(instanciaDesignacion);
        return instanciaDesignacion;
    }
}
