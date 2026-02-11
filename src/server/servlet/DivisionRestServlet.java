package servlet;

import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.DELETE;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;

import javax.ws.rs.Produces;
import javax.ws.rs.Consumes;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.MediaType;

import model.Division;
import stateless.DivisionService;

import javax.ejb.EJB;
import java.io.IOException;
import java.util.stream.Collectors;
import java.util.Collection;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

@Path("/divisiones")
public class DivisionRestServlet {
    @EJB
    private DivisionService service;
    private ObjectMapper mapper; // Transforma JSON en Objetos y viceversa.

    public DivisionRestServlet() {
        mapper = new ObjectMapper();
    }

    @GET
    @Path("/search/{search}")
    @Produces(MediaType.APPLICATION_JSON)
    public String search(@PathParam("search") String search) {

        // Se modifica este método para que utilice el servicio
        Collection<Division> divisiones = service.search(search);

        if (divisiones == null || divisiones.isEmpty()) {
            return ResponseMessage.message(505, "No existe división para la búsqueda indicada: " + search);
        }

        String data;
        try {

            data = mapper.writeValueAsString(divisiones);

        } catch (IOException e) {
            return ResponseMessage.message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }

        return ResponseMessage.message(200, "Se recuperaron las divisiones buscadas", data);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public String findAll() {
        Collection<Division> divisiones = service.findAll();

        String data;
        try {

            data = mapper.writeValueAsString(divisiones);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        }

        return ResponseMessage.message(
                200,
                "Divisiones recuperadas con éxito",
                data);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String create(String json) {

        Division division;
        String data;

        try {
            division = mapper.readValue(json, Division.class);

            division = service.create(division);

            data = mapper.writeValueAsString(division);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        } catch (IOException e) {
            return ResponseMessage
                    .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }

        return ResponseMessage.message(
                200,
                "Se cargó la división exitosamente",
                data);
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String update(String json) {

        Division division;
        String data;

        try {
            division = mapper.readValue(json, Division.class);

            division = service.update(division);

            data = mapper.writeValueAsString(division);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        } catch (IOException e) {
            return ResponseMessage
                    .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }

        return ResponseMessage.message(
                200,
                "Se modificó correctamente la división",
                data);
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String delete(@PathParam("id") int id) {
        Division division = service.delete(id);

        if (division == null)
            return ResponseMessage.message(
                    500,
                    "No se pudo eliminar la división " + id);

        return ResponseMessage.message(
                200,
                "división eliminada exitosamente",
                "{}");
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String find(@PathParam("id") int id) throws IOException {
        Division division = service.find(id);

        String data;
        try {

            data = mapper.writeValueAsString(division);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        }

        if (division != null)
            return ResponseMessage.message(
                    200,
                    "División recuperada exitosamente",
                    data);
        return ResponseMessage.message(
                500,
                "la división NO existe");

    }

    @GET
    @Path("/NUM_DIVISION/{numDivision}")
    @Produces(MediaType.APPLICATION_JSON)
    public String findByNumDivision(@PathParam("numDivision") int numDivision) throws IOException {

        Division division = service.findByNumDivision(numDivision);
        if (division != null)
            return ResponseMessage.message(
                    200,
                    "División recuperada exitosamente",
                    "{"
                            + "\"id\": " + division.getId() + ","
                            + "\"número de división\": " + division.getNumDivision() + ","
                            + "\"orientación\": " + division.getOrientacion() + ","
                            + "\"turno\": " + division.getTurno() + "}");
        return ResponseMessage.message(
                500,
                "la división NO existe");
    }
}
