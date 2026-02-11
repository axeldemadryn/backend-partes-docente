package servlet;

import javax.ejb.EJB;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.DELETE;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.Produces;
import javax.ws.rs.Consumes;
import javax.ws.rs.core.MediaType;
import java.util.logging.Logger;
import model.Persona;
import stateless.PersonaService;
import java.io.IOException;
import java.util.stream.Collectors;
import java.util.Collection;
import stateless.ResultsPage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

@Path("/personas")
public class PersonaRestServlet {

  @EJB
  private PersonaService service;
  private ObjectMapper mapper; // Transforma JSON en Objetos y viceversa.

  public PersonaRestServlet() {
    mapper = new ObjectMapper();// Se contruye el resultado en base a lo recuperado desde la capa de negocio.
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  public String findAllPersonas() {
    Collection<Persona> personas = service.findAllPersonas();

    String data;
    try {

      data = mapper.writeValueAsString(personas);

    } catch (JsonProcessingException e) {
      return ResponseMessage
          .message(502, "No se pudo dar formato a la salida", e.getMessage());
    }

    return ResponseMessage.message(
        200,
        "Personas recuperadas con éxito",
        data);
  } 

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public String create(String json) {

    Persona persona;
    String data;

    try {
      persona = mapper.readValue(json, Persona.class);

      persona = service.create(persona);

      data = mapper.writeValueAsString(persona);

    } catch (JsonProcessingException e) {
      return ResponseMessage
          .message(502, "No se pudo dar formato a la salida", e.getMessage());
    } catch (IOException e) {
      return ResponseMessage
          .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
    }

    return ResponseMessage.message(
        200,
        "Se cargó la persona exitosamente",
        data);
  }

  @GET
  @Path("/paginacion")
  @Produces(MediaType.APPLICATION_JSON)
  public String findByPage(@DefaultValue("1") @QueryParam("page") Integer page,
      @DefaultValue("10") @QueryParam("cant") Integer cant) {
    String data;
    try {

      ResultsPage<Persona> resultsPage = service.findByPage(page, cant);
      data = mapper.writeValueAsString(resultsPage);
    } catch (IOException e) {
      return ResponseMessage.message(501, "Formato incorrecto en datos de entrada", e.getMessage());
    }

    return ResponseMessage.message(200, "Personas recuperadss con éxito", data);
  }

  @GET
  @Path("/search/{search}")
  @Produces(MediaType.APPLICATION_JSON)
  public String search(@PathParam("search") String search) {

    // Se modifica este método para que utilice el servicio
    Collection<Persona> personas = service.search(search);

    if (personas == null || personas.isEmpty()) {
      return ResponseMessage.message(505, "No existe persona para la búsqueda indicada: " + search);
    }

    String data;
    try {

      data = mapper.writeValueAsString(personas);

    } catch (IOException e) {
      return ResponseMessage.message(501, "Formato incorrecto en datos de entrada", e.getMessage());
    }

    return ResponseMessage.message(200, "Se recuperaron las divisiones buscadas", data);
  }

  @PUT
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public String update(String json) {

    Persona persona;
    String data;

    try {
      persona = mapper.readValue(json, Persona.class);

      persona = service.update(persona);

      data = mapper.writeValueAsString(persona);

    } catch (JsonProcessingException e) {
      return ResponseMessage
          .message(502, "No se pudo dar formato a la salida", e.getMessage());
    } catch (IOException e) {
      return ResponseMessage
          .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
    }

    return ResponseMessage.message(
        200,
        "Se modificó correctamente la persona",
        data);
  }

  @DELETE
  @Path("/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  public String delete(@PathParam("id") int id) {
    Persona persona = service.delete(id);

    if (persona == null)
      return ResponseMessage.message(
          503,
          "No se pudo eliminar la persona " + id);

    return ResponseMessage.message(
        200,
        "persona eliminada exitosamente",
        "{}");
  }

  @GET
  @Path("/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  public String findPersona(@PathParam("id") int id) throws IOException {
    Persona per = service.findPersona(id);

    String data;
    try {

      data = mapper.writeValueAsString(per);

    } catch (JsonProcessingException e) {
      return ResponseMessage
          .message(502, "No se pudo dar formato a la salida", e.getMessage());
    }

    if (per != null)
      return ResponseMessage.message(
          200,
          "Persona recuperada exitosamente",
          data);

    return ResponseMessage.message(
        500,
        "la persona NO existe");

  }

  @GET
  @Path("/DNI/{dni}")
  @Produces(MediaType.APPLICATION_JSON)
  public String findPersonaByDni(@PathParam("dni") long dni) throws IOException {

    Persona per = service.findPersonaByDni(dni);

    String data;
    try {

      data = mapper.writeValueAsString(per);

    } catch (JsonProcessingException e) {
      return ResponseMessage
          .message(502, "No se pudo dar formato a la salida", e.getMessage());
    }

    if (per != null)
      return ResponseMessage.message(
          200,
          "Persona recuperada exitosamente",
          data);

    return ResponseMessage.message(
        500,
        "la persona NO existe");
  }
}