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
import java.util.stream.Collectors;

import model.Licencia;

@Stateless
public class LicenciaServiceBean implements LicenciaService {
    @PersistenceContext(unitName = "partesDocentesEscuela")
    protected EntityManager em;

    @EJB
    private ArticuloLicenciaService articuloService;
    @EJB
    private PersonaService personaService;

    public Licencia create(Licencia licencia) {
        // Aquí completa los datos faltantes de ArticuloLicencia.
        licencia.setArticuloLicencia(
                articuloService.findByArticulo(licencia.getArticuloLicencia().getArticulo()));

        // Aquí completa los datos faltantes de Persona.
        licencia.setPersona(
                personaService.findPersonaByDni(licencia.getPersona().getDni()));

        licencia.setDesignaciones(
                licencia.getPersona().getDesignaciones());

        em.persist(licencia);

        return licencia;
    }

    public Licencia find(int id) {
        return em.find(Licencia.class, id);
    }

    public Licencia find(Licencia licencia, boolean editando) {
        try {
            if (editando) {
                return em.createQuery(
                        "select e from Licencia e where e.articuloLicencia.articulo = :articuloLicencia and e.persona.dni = :dni and "
                                + "e.pedidoDesde = :pedidoDesde and e.pedidoHasta = :pedidoHasta",
                        Licencia.class)
                        .setParameter("articuloLicencia", licencia.getArticuloLicencia().getArticulo())
                        .setParameter("dni", licencia.getPersona().getDni())
                        .setParameter("pedidoDesde", licencia.getPedidoDesde())
                        .setParameter("pedidoHasta", licencia.getPedidoHasta())
                        .getSingleResult();
            }
            return em.createQuery(
                    "select e from Licencia e where e.licenciaValida = model.Validacion.VALIDA and e.articuloLicencia.articulo = :articuloLicencia and e.persona.dni = :dni and "
                            + "e.pedidoDesde = :pedidoDesde and e.pedidoHasta = :pedidoHasta",
                    Licencia.class)
                    .setParameter("articuloLicencia", licencia.getArticuloLicencia().getArticulo())
                    .setParameter("dni", licencia.getPersona().getDni())
                    .setParameter("pedidoDesde", licencia.getPedidoDesde())
                    .setParameter("pedidoHasta", licencia.getPedidoHasta())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public Integer diasPedidoLicencia(Licencia licencia, boolean editando) {
        try {
            if (editando) {
                int dias = (int) ((Math
                        .abs(licencia.getPedidoHasta().getTimeInMillis() - licencia.getPedidoDesde().getTimeInMillis()))
                        / (86400000));
                dias++;
                return dias;
            }

            return (int) (long) em.createQuery(
                    "SELECT SUM((l.pedidoHasta - l.pedidoDesde) + 1) FROM Licencia l " +
                            "WHERE l.id = :id",
                    Long.class)
                    .setParameter("id", licencia.getId())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (NullPointerException e) {
            return 0;
        }
    }

    @Override
    public Licencia update(Licencia licencia) {
        em.merge(licencia);
        return licencia;
    }

    @Override
    public Collection<Licencia> licenciasParaUnDia(Calendar fecha) {
        return em.createQuery(
                "SELECT l FROM Licencia l WHERE (l.licenciaValida = model.Validacion.VALIDA) AND (l.pedidoDesde <= :fecha) AND (l.pedidoHasta >= :fecha) ORDER BY l.persona.dni ASC",
                Licencia.class)
                .setParameter("fecha", fecha)
                .getResultList();
    }

    @Override
    public Collection<Licencia> licenciasEnElMismoPeriodo(Licencia licencia, boolean editando) {
        if (editando) {
            return em.createQuery(
                    "SELECT l FROM Licencia l WHERE (l.id != :id) AND (l.licenciaValida = model.Validacion.VALIDA) AND (:desde <= l.pedidoHasta) AND (:hasta >= l.pedidoDesde) AND (l.persona.id = :idPersona)",
                    Licencia.class)
                    .setParameter("desde", licencia.getPedidoDesde())
                    .setParameter("hasta", licencia.getPedidoHasta())
                    .setParameter("idPersona", licencia.getPersona().getId())
                    .setParameter("id", licencia.getId())
                    .getResultList();
        }

        return em.createQuery(
                "SELECT l FROM Licencia l WHERE (l.licenciaValida = model.Validacion.VALIDA) AND (:desde <= l.pedidoHasta) AND (:hasta >= l.pedidoDesde) AND (l.persona.id = :idPersona)",
                Licencia.class)
                .setParameter("desde", licencia.getPedidoDesde())
                .setParameter("hasta", licencia.getPedidoHasta())
                .setParameter("idPersona", licencia.getPersona().getId())
                .getResultList();
    }

    @Override
    public Integer diasEntreLicenciasOtorgadasEnUnAnio(Licencia licencia, boolean editando) {
        try {
            if (editando) {
                return (int) (long) em.createQuery(
                        "SELECT SUM((l.pedidoHasta - l.pedidoDesde) + 1) FROM Licencia l " +
                                "WHERE (l.id != :idLicencia) AND l.licenciaValida = model.Validacion.VALIDA AND extract (year from l.pedidoDesde) = :anio "
                                +
                                "AND l.persona.dni = :dni AND l.articuloLicencia.id = :id",
                        Long.class)
                        .setParameter("anio", licencia.getPedidoDesde().get(Calendar.YEAR))
                        .setParameter("dni", licencia.getPersona().getDni())
                        .setParameter("id", licencia.getArticuloLicencia().getId())
                        .setParameter("idLicencia", licencia.getId())
                        .getSingleResult();
            }

            return (int) (long) em.createQuery(
                    "SELECT SUM((l.pedidoHasta - l.pedidoDesde) + 1) FROM Licencia l " +
                            "WHERE l.licenciaValida = model.Validacion.VALIDA AND extract (year from l.pedidoDesde) = :anio "
                            +
                            "AND l.persona.dni = :dni AND l.articuloLicencia.id = :id",
                    Long.class)
                    .setParameter("anio", licencia.getPedidoDesde().get(Calendar.YEAR))
                    .setParameter("dni", licencia.getPersona().getDni())
                    .setParameter("id", licencia.getArticuloLicencia().getId())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (NullPointerException e) {
            return 0;
        }
    }

    @Override
    public Integer diasEntreLicenciasOtorgadas(Licencia licencia, boolean editando) {
        try {
            if (editando) {
                return (int) (long) em.createQuery(
                        "SELECT SUM((l.pedidoHasta - l.pedidoDesde) + 1) FROM Licencia l " +
                                "WHERE (l.id != :idLicencia) AND l.licenciaValida = model.Validacion.VALIDA " +
                                "AND l.persona.dni = :dni AND l.articuloLicencia.id = :id",
                        Long.class)
                        .setParameter("dni", licencia.getPersona().getDni())
                        .setParameter("id", licencia.getArticuloLicencia().getId())
                        .setParameter("idLicencia", licencia.getId())
                        .getSingleResult();
            }

            return (int) (long) em.createQuery(
                    "SELECT SUM((l.pedidoHasta - l.pedidoDesde) + 1) FROM Licencia l " +
                            "WHERE l.licenciaValida = model.Validacion.VALIDA " +
                            "AND l.persona.dni = :dni AND l.articuloLicencia.id = :id",
                    Long.class)
                    .setParameter("dni", licencia.getPersona().getDni())
                    .setParameter("id", licencia.getArticuloLicencia().getId())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (NullPointerException e) {
            return 0;
        }
    }

    @Override
    public Integer diasEntreLicenciasOtorgadasEnUnMes(Licencia licencia, boolean editando) {
        try {
            if (editando) {
                return (int) (long) em.createQuery(
                        "SELECT SUM((l.pedidoHasta - l.pedidoDesde) + 1) FROM Licencia l " +
                                "WHERE (l.id != :idLicencia) AND l.licenciaValida = model.Validacion.VALIDA AND extract (month from l.pedidoDesde) = :mes "
                                +
                                "AND extract (year from l.pedidoDesde) = :anio AND l.persona.dni = :dni AND l.articuloLicencia.id = :id",
                        Long.class)
                        .setParameter("mes", licencia.getPedidoDesde().get(Calendar.MONTH) + 1)
                        .setParameter("anio", licencia.getPedidoDesde().get(Calendar.YEAR))
                        .setParameter("dni", licencia.getPersona().getDni())
                        .setParameter("id", licencia.getArticuloLicencia().getId())
                        .setParameter("idLicencia", licencia.getId())
                        .getSingleResult();
            }

            return (int) (long) em.createQuery(
                    "SELECT SUM((l.pedidoHasta - l.pedidoDesde) + 1) FROM Licencia l " +
                            "WHERE l.licenciaValida = model.Validacion.VALIDA AND extract (month from l.pedidoDesde) = :mes "
                            +
                            "AND extract (year from l.pedidoDesde) = :anio AND l.persona.dni = :dni AND l.articuloLicencia.id = :id",
                    Long.class)
                    .setParameter("mes", licencia.getPedidoDesde().get(Calendar.MONTH) + 1)
                    .setParameter("anio", licencia.getPedidoDesde().get(Calendar.YEAR))
                    .setParameter("dni", licencia.getPersona().getDni())
                    .setParameter("id", licencia.getArticuloLicencia().getId())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (NullPointerException e) {
            return 0;
        }
    }

    @Override
    public Collection<Licencia> findAll() {
        return em.createQuery(
                "select e from Licencia e order by e.id desc", Licencia.class)
                .getResultList();
    }

    @Override
    public Licencia delete(int id) {
        Licencia licencia = em.find(Licencia.class, id);

        if (licencia != null)
            em.remove(licencia);
        return licencia;
    }

}
