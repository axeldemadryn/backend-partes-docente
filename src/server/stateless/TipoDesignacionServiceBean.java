package stateless;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.NoResultException;

import model.TipoDesignacion;

import java.util.Collection;

@Stateless
public class TipoDesignacionServiceBean implements TipoDesignacionService {

    @PersistenceContext(unitName = "partesDocentesEscuela")
    protected EntityManager em;

    @Override
    public TipoDesignacion create(TipoDesignacion tipoDesignacion) {
        em.persist(tipoDesignacion);
        return tipoDesignacion;
    }

    @Override
    public Collection<TipoDesignacion> search(String nombre) {
        return em.createQuery("select t from TipoDesignacion t where UPPER(t.nombre) LIKE CONCAT('%',UPPER(:nombre),'%')", TipoDesignacion.class)
                .setParameter("nombre", nombre).getResultList();
    }

    public Collection<TipoDesignacion> findAll() {
        try {
            return em.createQuery(
                    "select e from TipoDesignacion e order by e.id", TipoDesignacion.class)
                    .getResultList();
        } catch (NoResultException e) {
            return null;
        }
    }

    public TipoDesignacion findByNombre(String nombre) {
        try {
            return em.createQuery(
                    "select e from TipoDesignacion e where e.nombre = :nombre", TipoDesignacion.class)
                    .setParameter("nombre", nombre)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public TipoDesignacion find(int id) {
        return em.find(TipoDesignacion.class, id);
    }

    @Override
    public TipoDesignacion delete(int id) {
        TipoDesignacion tipoDesignacion = em.find(TipoDesignacion.class, id);

        if (tipoDesignacion != null)
            em.remove(tipoDesignacion);
        return tipoDesignacion;
    }

    @Override
    public TipoDesignacion update(TipoDesignacion tipoDesignacion) {
        em.merge(tipoDesignacion);
        return tipoDesignacion;
    }

}
