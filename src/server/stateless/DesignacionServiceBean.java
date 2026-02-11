package stateless;

import javax.ejb.Stateless;
import javax.ejb.EJB;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.NoResultException;
import javax.persistence.TemporalType;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import model.Designacion;
import model.Licencia;

@Stateless
public class DesignacionServiceBean implements DesignacionService {
        @PersistenceContext(unitName = "partesDocentesEscuela")
        protected EntityManager em;

        // Inyecta el stateless de InstanciaDesignacion
        @EJB
        private InstanciaDesignacionService instanciaDesignacionService;

        // Inyecta el stateless de Persona
        @EJB
        private PersonaService personaService;

        public Designacion find(int id) {
                return em.find(Designacion.class, id);
        }

        public Collection<Designacion> findAll() {
                return em.createQuery(
                                "select e from Designacion e order by e.id desc", Designacion.class)
                                .getResultList();
        }

        @Override
        public Designacion update(Designacion designacion) {
                em.merge(designacion);
                return designacion;
        }

        public Designacion create(Designacion designacion) {

                // Aquí completa los datos faltantes de InstanciaDesignacion.
                designacion.setInstanciaDesignacion(
                                instanciaDesignacionService.find(designacion.getInstanciaDesignacion().getId()));

                // Aquí completa los datos faltantes de Persona.
                designacion.setPersona(
                                personaService.findPersonaByDni(designacion.getPersona().getDni()));

                em.persist(designacion);

                return designacion;

        }

        @Override
        public Designacion delete(int id) {
                Designacion designacion = em.find(Designacion.class, id);

                if (designacion != null)
                        em.remove(designacion);
                return designacion;
        }

        public boolean mismaDesignacion(Collection<Designacion> designaciones, Designacion designacion) {
                Designacion[] designacionesArray = designaciones.toArray(new Designacion[designaciones.size()]);

                for (int i = 0; i < designacionesArray.length; i++) {
                        if (designacionesArray[i].getPersona().getId() == designacion.getPersona().getId())
                                return true;
                }
                return false;
        }

        public Collection<Designacion> designacionesDadaInstanciaDesignacionYRango(Designacion designacion,
                        boolean editando) {
                if (editando) {
                        if (designacion.getFechaFin() == null)
                                return em.createQuery(
                                                "SELECT d FROM Designacion d WHERE ((d.fechaFin IS NULL) OR (:desde <= d.fechaFin)) AND "
                                                                + "(d.instanciaDesignacion.id = :idInstanciaDesignacion) and (d.id != :id) ORDER BY d.id DESC",
                                                Designacion.class)
                                                .setParameter("idInstanciaDesignacion",
                                                                designacion.getInstanciaDesignacion().getId())
                                                .setParameter("desde", designacion.getFechaInicio())
                                                .setParameter("id", designacion.getId())
                                                .getResultList();

                        return em.createQuery(
                                        "SELECT d FROM Designacion d WHERE ((d.fechaFin IS NULL) OR (:desde <= d.fechaFin)) AND "
                                                        + "(:hasta >= d.fechaInicio) AND "
                                                        + "(d.instanciaDesignacion.id = :idInstanciaDesignacion) and (d.id != :id) ORDER BY d.id DESC",
                                        Designacion.class)
                                        .setParameter("idInstanciaDesignacion",
                                                        designacion.getInstanciaDesignacion().getId())
                                        .setParameter("desde", designacion.getFechaInicio())
                                        .setParameter("hasta", designacion.getFechaFin())
                                        .setParameter("id", designacion.getId())
                                        .getResultList();
                }
                if (designacion.getFechaFin() == null)
                        return em.createQuery(
                                        "SELECT d FROM Designacion d WHERE ((d.fechaFin IS NULL) OR (:desde <= d.fechaFin)) AND "
                                                        + "(d.instanciaDesignacion.id = :idInstanciaDesignacion) ORDER BY d.id DESC",
                                        Designacion.class)
                                        .setParameter("idInstanciaDesignacion",
                                                        designacion.getInstanciaDesignacion().getId())
                                        .setParameter("desde", designacion.getFechaInicio())
                                        .getResultList();

                return em.createQuery(
                                "SELECT d FROM Designacion d WHERE ((d.fechaFin IS NULL) OR (:desde <= d.fechaFin)) AND "
                                                + "(:hasta >= d.fechaInicio) AND "
                                                + "(d.instanciaDesignacion.id = :idInstanciaDesignacion) ORDER BY d.id DESC",
                                Designacion.class)
                                .setParameter("idInstanciaDesignacion", designacion.getInstanciaDesignacion().getId())
                                .setParameter("desde", designacion.getFechaInicio())
                                .setParameter("hasta", designacion.getFechaFin())
                                .getResultList();

        }

        @Override
        public ArrayList<Object> verificarOtorgamientoDesignacionConSolapamiento(
                        Collection<Designacion> designacionesSolapadas,
                        Designacion nuevaDesignacion) {

                ArrayList<Object> otorgarONo = new ArrayList<>();
                Designacion[] arrayDesignacionesSolapadas = (Designacion[]) designacionesSolapadas
                                .toArray(new Designacion[designacionesSolapadas.size()]);

                for (int i = 0; i < arrayDesignacionesSolapadas.length; i++) {
                        Collection<Licencia> licenciasSolapadas = null;

                        licenciasSolapadas = em.createQuery(
                                        "select l from Licencia l where (l.licenciaValida = model.Validacion.VALIDA) and (l.persona.id = :id) and "
                                                        +
                                                        "(((l.pedidoDesde <= :desde1) or (l.pedidoDesde <= :desde)) and ((l.pedidoHasta >= :hasta1) or (l.pedidoHasta >= :hasta)))",
                                        Licencia.class)
                                        .setParameter("id",
                                                        arrayDesignacionesSolapadas[i].getPersona()
                                                                        .getId())
                                        .setParameter("desde", nuevaDesignacion.getFechaInicio())
                                        .setParameter("hasta", nuevaDesignacion.getFechaFin())
                                        .setParameter("desde1",
                                                        arrayDesignacionesSolapadas[i].getFechaInicio())
                                        .setParameter("hasta1",
                                                        arrayDesignacionesSolapadas[i].getFechaFin())
                                        .getResultList();

                        if (licenciasSolapadas.size() == 0) {
                                otorgarONo.add(false);
                                otorgarONo.add(arrayDesignacionesSolapadas[i].getPersona());
                                return otorgarONo;
                        }

                }
                otorgarONo.add(true);
                otorgarONo.add(arrayDesignacionesSolapadas[0].getPersona());
                return otorgarONo;
        }

        @Override
        public Designacion find(Designacion designacion) {
                try {
                        if (designacion.getFechaFin() != null)
                                return em.createQuery(
                                                "select e from Designacion e where e.fechaInicio = :fechaInicio and e.fechaFin = :fechaFin and e.persona.dni = :dni and "
                                                                + "e.instanciaDesignacion.id = :idInstancia",
                                                Designacion.class)
                                                .setParameter("fechaInicio", designacion.getFechaInicio())
                                                .setParameter("fechaFin", designacion.getFechaFin())
                                                .setParameter("idInstancia",
                                                                designacion.getInstanciaDesignacion().getId())
                                                .setParameter("dni", designacion.getPersona().getDni())
                                                .getSingleResult();

                        return em.createQuery(
                                        "select e from Designacion e where e.fechaInicio = :fechaInicio and e.persona.dni = :dni and "
                                                        + "e.instanciaDesignacion.id = :idInstancia",
                                        Designacion.class)
                                        .setParameter("fechaInicio", designacion.getFechaInicio())
                                        .setParameter("idInstancia", designacion.getInstanciaDesignacion().getId())
                                        .setParameter("dni", designacion.getPersona().getDni())
                                        .getSingleResult();
                } catch (NoResultException e) {
                        return null;
                }
        }

}
