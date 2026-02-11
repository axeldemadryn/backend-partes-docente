package stateless;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.ejb.EJB;
import javax.persistence.PersistenceContext;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.NoResultException;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import javax.persistence.Query;

import model.Designacion;
import model.Licencia;
import model.Persona;

@Stateless
public class PersonaServiceBean implements PersonaService {
   @PersistenceContext(unitName = "partesDocentesEscuela")
   protected EntityManager em;

   @EJB
   private DesignacionService designacionService;

   @Override
   public Persona create(Persona persona) {
      em.persist(persona);
      return persona;
   }

   @Override
   public Collection<Persona> search(String num) {
      return em.createQuery("select p from Persona p where CONCAT(p.dni, '') LIKE CONCAT('%',:dni,'%')", Persona.class)
            .setParameter("dni", num).getResultList();
   }

   @Override
   public Persona update(Persona persona) {
      em.merge(persona);
      return persona;
   }

   @Override
   public Persona delete(int id) {
      Persona persona = em.find(Persona.class, id);

      if (persona != null)
         em.remove(persona);
      return persona;
   }

   /**
    * Busca una persona dado id
    * 
    * @param int id Numero de ID de la persona buscada
    * @return Persona se retorna la persona encontrada o null si el id no
    *         corresponde con ninguna persona
    */
   public Persona findPersona(int id) {
      return em.find(Persona.class, id);
   }

   /**
    * Busca una persona por el dni (unique)
    * 
    * @param dni
    * @return persona encontrada o null si el dni no existe en la DB
    */
   public Persona findPersonaByDni(long dni) {
      try {
         return em.createNamedQuery("Persona.findPersonaByDni", Persona.class)
               .setParameter("dni", dni)
               .getSingleResult();

      } catch (NoResultException e) {
         return null;
      }

   }

   public Collection<Persona> findAllPersonas() {
      return em.createQuery(
            "select e from Persona e order by e.id", Persona.class)
            .getResultList();
   }

   @Override
   public Collection<Designacion> cargosDadoIdPersona(int id) {
      return em.createQuery(
            "select d from Designacion d where d.persona.id = :id", Designacion.class)
            .setParameter("id", id)
            .getResultList();
   }

   @Override
   public Collection<Designacion> cargosDadaPersonaEnElPeriodo(int id, Calendar pedidoDesde, Calendar pedidoHasta) {
      return em.createQuery(
            "select d from Designacion d where (d.persona.id = :id) and (:desde >= d.fechaInicio) AND (:hasta <= d.fechaFin or d.fechaFin is null)",
            Designacion.class)
            .setParameter("id", id)
            .setParameter("desde", pedidoDesde)
            .setParameter("hasta", pedidoHasta)
            .getResultList();
   }

   @Override
   public Collection<Licencia> licenciasDadoIdPersona(int id) {
      return em.createQuery(
            "select l from Licencia l where l.licenciaValida = model.Validacion.VALIDA and l.persona.id = :id order by l.pedidoDesde asc", Licencia.class)
            .setParameter("id", id)
            .getResultList();
   }

   @Override
   public ResultsPage<Persona> findByPage(Integer page, Integer cantPerPage) {
       // Cuento el total de resultados
       Query countQuery = em.createQuery("SELECT COUNT(e.id) FROM " + Persona.class.getSimpleName() + " e");
       // Pagino
       Query query = em.createQuery("FROM " + Persona.class.getSimpleName() + " e");
       query.setMaxResults(cantPerPage);
       query.setFirstResult((page - 1) * cantPerPage);
       Integer count = ((Long) countQuery.getSingleResult()).intValue();
       Integer lastPage = (int) Math.ceil((double) count / (double) cantPerPage);

       // Armo respuesta
       ResultsPage<Persona> resultPage = new ResultsPage<Persona>(page, count, page > 1 ? page - 1 : page,
               page > lastPage ? page + 1 : lastPage, lastPage, query.getResultList());
       return resultPage;
   }

}
