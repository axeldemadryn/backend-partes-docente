package servlet;

import javax.ejb.EJB;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.DELETE;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;
import javax.ws.rs.Produces;
import javax.ws.rs.Consumes;
import javax.ws.rs.core.MediaType;

import java.io.IOException;
import java.net.InterfaceAddress;
import java.util.stream.Collectors;
import java.util.Calendar;
import java.util.Collection;

import model.Designacion;
import model.InstanciaDesignacion;
import stateless.DesignacionService;
import stateless.InstanciaDesignacionService;
import stateless.ValidarInstanciaDesignacionService;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

@Path("/instanciasDesignacion")
public class InstanciaDesignacionRestServlet {

   @EJB
   private ValidarInstanciaDesignacionService validarInstanciaService;
   @EJB
   private InstanciaDesignacionService service;
   private ObjectMapper mapper; // Transforma JSON en Objetos y viceversa.

   public InstanciaDesignacionRestServlet() {
      mapper = new ObjectMapper();
   }

   @POST
   @Path("/consultaDesignacionLibre")
   @Consumes(MediaType.APPLICATION_JSON)
   @Produces(MediaType.APPLICATION_JSON)
   public String consultaDesignacionLibre(String json) throws IOException {
      InstanciaDesignacion instanciaDesignacion;
      String data;
      String designacionesData = null;
      Collection<Designacion> designaciones = null;

      try {
         instanciaDesignacion = mapper.readValue(json, InstanciaDesignacion.class);

         instanciaDesignacion = service.find(instanciaDesignacion);

         if (instanciaDesignacion != null) {
            designaciones = service.designacionesDadaInstanciaDesignacion(instanciaDesignacion.getId());
            designacionesData = mapper.writeValueAsString(designaciones);
         }

         data = mapper.writeValueAsString(instanciaDesignacion);

      } catch (JsonProcessingException e) {
         return ResponseMessage
               .message(502, "No se pudo dar formato a la salida", e.getMessage());
      } catch (IOException e) {
         return ResponseMessage
               .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
      }

      if (instanciaDesignacion == null)
         return ResponseMessage.message(
               500,
               "la instancia de designación NO existe");

      return "{\"StatusCode\":" + 200 +
            ", \"StatusText\":\"" + "Instancia de designación y designaciones recuperadas con éxito" + "\"" +
            ", \"InstanciaDesignacion\":" + data +
            ", \"Designaciones\":" + designacionesData +
            "}";

   }

   @GET
   @Path("/{id}")
   @Produces(MediaType.APPLICATION_JSON)
   public String find(@PathParam("id") int id) {
      InstanciaDesignacion instanciaDesignacion = service.find(id);
      String data;
      try {

         data = mapper.writeValueAsString(instanciaDesignacion);

      } catch (JsonProcessingException e) {
         return ResponseMessage
               .message(502, "No se pudo dar formato a la salida", e.getMessage());
      }

      if (instanciaDesignacion == null)
         return ResponseMessage.message(501, "No se encontró la instancia de designación " + id);

      return ResponseMessage.message(
            200,
            "Instancia de designación recuperada con éxito",
            data);
   }

   @GET
   @Produces(MediaType.APPLICATION_JSON)
   public String findAll() {

      Collection<InstanciaDesignacion> instancias = service.findAll();

      String data;

      try {
         data = mapper.writeValueAsString(instancias);
      } catch (JsonProcessingException e) {
         return ResponseMessage
               .message(502, "No se pudo dar formato a la salida", e.getMessage());
      }

      return ResponseMessage.message(
            200,
            "Instancias de designación recuperadas con éxito",
            data);
   }

   @PUT
   @Consumes(MediaType.APPLICATION_JSON)
   @Produces(MediaType.APPLICATION_JSON)
   public String update(String json) {

      InstanciaDesignacion instanciaDesignacion;
      String data;

      try {
         instanciaDesignacion = mapper.readValue(json, InstanciaDesignacion.class);

         String mensaje = "";
         if (validarInstanciaService.validarInstanciaDesignacion(instanciaDesignacion) != null)
            mensaje = (String) validarInstanciaService.validarInstanciaDesignacion(instanciaDesignacion)
                  .get(1);

         if (validarInstanciaService.validarInstanciaDesignacion(instanciaDesignacion) != null
               && !((boolean) validarInstanciaService.validarInstanciaDesignacion(instanciaDesignacion)
                     .get(0))) {
            return mensaje;
         }

         instanciaDesignacion = service.update(instanciaDesignacion);

         data = mapper.writeValueAsString(instanciaDesignacion);

      } catch (JsonProcessingException e) {
         return ResponseMessage
               .message(502, "No se pudo dar formato a la salida", e.getMessage());
      } catch (IOException e) {
         return ResponseMessage
               .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
      }

      return ResponseMessage.message(
            200,
            "Se cargó la instancia de designación exitosamente",
            data);
   }

   @POST
   @Consumes(MediaType.APPLICATION_JSON)
   @Produces(MediaType.APPLICATION_JSON)
   public String create(String json) {

      InstanciaDesignacion instanciaDesignacion;
      String data;

      try {
         instanciaDesignacion = mapper.readValue(json, InstanciaDesignacion.class);

         String mensaje = "";
         if (validarInstanciaService.validarInstanciaDesignacion(instanciaDesignacion) != null)
            mensaje = (String) validarInstanciaService.validarInstanciaDesignacion(instanciaDesignacion)
                  .get(1);

         if (validarInstanciaService.validarInstanciaDesignacion(instanciaDesignacion) != null
               && !((boolean) validarInstanciaService.validarInstanciaDesignacion(instanciaDesignacion)
                     .get(0))) {
            return mensaje;
         }

         instanciaDesignacion = service.create(instanciaDesignacion);

         data = mapper.writeValueAsString(instanciaDesignacion);

      } catch (JsonProcessingException e) {
         return ResponseMessage
               .message(502, "No se pudo dar formato a la salida", e.getMessage());
      } catch (IOException e) {
         return ResponseMessage
               .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
      }

      return ResponseMessage.message(
            200,
            "Se cargó la instancia de designación exitosamente",
            data);
   }

   @DELETE
   @Path("/{id}")
   @Produces(MediaType.APPLICATION_JSON)
   public String delete(@PathParam("id") int id) {
      InstanciaDesignacion instanciaDesignacion = service.delete(id);

      if (instanciaDesignacion == null)
         return ResponseMessage.message(
               503,
               "No se pudo eliminar el la instancia de designación " + id);

      return ResponseMessage.message(
            200,
            "instancia de designación eliminada exitosamente",
            "{}");
   }

   @GET
   @Path("/search/{search}")
   @Produces(MediaType.APPLICATION_JSON)
   public String search(@PathParam("search") String search) {

      // Se modifica este método para que utilice el servicio
      Collection<InstanciaDesignacion> instancias = service.search(search);

      if (instancias == null || instancias.isEmpty()) {
         return ResponseMessage.message(505, "No existe instancia de designación para la búsqueda indicada: " + search);
      }

      String data;
      try {

         data = mapper.writeValueAsString(instancias);

      } catch (IOException e) {
         return ResponseMessage.message(501, "Formato incorrecto en datos de entrada", e.getMessage());
      }

      return ResponseMessage.message(200, "Se recuperaron las divisiones buscadas", data);
   }

}