package stateless;

import model.ArticuloLicencia;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.NoResultException;
import java.util.Collection;

@Stateless
public class ArticuloLicenciaServiceBean implements ArticuloLicenciaService {
    @PersistenceContext(unitName = "partesDocentesEscuela")
    protected EntityManager em;

    @Override
    public ArticuloLicencia findByArticulo(String articulo) {
        try {
            return em.createQuery(
                    "select e from ArticuloLicencia e where e.articulo = :articulo", ArticuloLicencia.class)
                    .setParameter("articulo", articulo)
                    .getSingleResult();

        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public Collection<ArticuloLicencia> search(String articulo) {
        return em.createQuery(
                "select a from ArticuloLicencia a where UPPER(a.articulo) LIKE CONCAT('%',UPPER(:articulo),'%')",
                ArticuloLicencia.class)
                .setParameter("articulo", articulo).getResultList();
    }

}
