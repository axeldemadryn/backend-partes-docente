package stateless;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.NoResultException;

import java.util.Calendar;
import java.util.Collection;

import model.Division;

@Stateless
public class DivisionServiceBean implements DivisionService {
    @PersistenceContext(unitName = "partesDocentesEscuela")
    protected EntityManager em;

    @Override
    public Division create(Division division) {
        em.persist(division);
        return division;
    }

    @Override
    public Collection<Division> search(String num) {
        return em
                .createQuery("select d from Division d where CONCAT(d.anio, '') LIKE CONCAT('%',:numero,'%')",
                        Division.class)
                .setParameter("numero", num).getResultList();
    }

    @Override
    public Division update(Division division) {
        em.merge(division);
        return division;
    }

    @Override
    public Division delete(int id) {
        Division division = em.find(Division.class, id);

        if (division != null)
            em.remove(division);
        return division;
    }

    public Division find(int id) {
        return em.find(Division.class, id);
    }

    public Division findByNumDivision(int numDivision) {
        try {
            return em.createQuery(
                    "select e from Division e where e.numDivision = :numDivision", Division.class)
                    .setParameter("numDivision", numDivision)
                    .getSingleResult();

        } catch (NoResultException e) {
            return null;
        }

    }

    public Collection<Division> findAll() {
        try {
            return em.createQuery(
                    "select e from Division e order by e.id", Division.class)
                    .getResultList();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public Division divisionEnElPeriodo(int numDivision, Calendar fechaInicio, Calendar fechaFin) {
        try {
            return em.createQuery(
                    "select d from Division d where (d.numDivision = :numDivision) and (:desde >= d.fechaInicio) AND (:hasta <= d.fechaFin or d.fechaFin is null)",
                    Division.class)
                    .setParameter("numDivision", numDivision)
                    .setParameter("desde", fechaInicio)
                    .setParameter("hasta", fechaFin)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
