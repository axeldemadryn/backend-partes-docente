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

import model.TipoDesignacion;
import stateless.TipoDesignacionService;

import javax.ejb.EJB;
import java.io.IOException;
import java.util.stream.Collectors;
import java.util.Collection;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

@Path("/tiposDesignacion")
public class TipoDesignacionRestServlet {

    @EJB
    private TipoDesignacionService service;

    private ObjectMapper mapper; // Transforma JSON en Objetos y viceversa.

    public TipoDesignacionRestServlet() {
        mapper = new ObjectMapper();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String create(String json) {

        TipoDesignacion tipo;
        String data;

        try {
            tipo = mapper.readValue(json, TipoDesignacion.class);

            tipo = service.create(tipo);

            data = mapper.writeValueAsString(tipo);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        } catch (IOException e) {
            return ResponseMessage
                    .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }

        return ResponseMessage.message(
                200,
                "Se cargó el tipo de designación exitosamente",
                data);
    }

    @GET
    @Path("/search/{search}")
    @Produces(MediaType.APPLICATION_JSON)
    public String search(@PathParam("search") String search) {

        // Se modifica este método para que utilice el servicio
        Collection<TipoDesignacion> tipos = service.search(search);

        if (tipos == null || tipos.isEmpty()) {
            return ResponseMessage.message(505, "No existe tipo de designación para la búsqueda indicada: " + search);
        }

        String data;
        try {

            data = mapper.writeValueAsString(tipos);

        } catch (IOException e) {
            return ResponseMessage.message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }

        return ResponseMessage.message(200, "Se recuperaron los tipos de designación buscados", data);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public String findAllTiposDesignacion() {
        Collection<TipoDesignacion> tipos = service.findAll();

        // Se contruye el resultado en base a lo recuperado desde la capa de negocio.
        String data = "[";

        data += tipos.stream()
                .map(
                        p -> "{\"id\":\"" + p.getId() + "\",\"nombre\":\"" + p.getNombre() + "\",\"tipo\":\""
                                + p.getTipo() + "\"}")
                .collect(Collectors.joining(","));

        data += "]";

        return ResponseMessage.message(
                200,
                "Tipos de designación recuperados con éxito",
                data);
    }

    @GET
    @Path("/NOMBRE/{nombre}")
    @Produces(MediaType.APPLICATION_JSON)
    public String findByNombre(@PathParam("nombre") String nombre) throws IOException {
        TipoDesignacion tipo = service.findByNombre(nombre);

        if (tipo != null)
            return ResponseMessage.message(
                    200,
                    "Tipo designación recuperado exitosamente",
                    "{"
                            + "\"id\": " + tipo.getId() + ","
                            + "\"nombre\": " + tipo.getNombre() + ","
                            + "\"tipo\": " + tipo.getTipo() + "}");
        else
            return ResponseMessage.message(
                    500,
                    "el tipo de designación NO existe");
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String findTipoDesignacion(@PathParam("id") int id) throws IOException {
        TipoDesignacion tipo = service.find(id);
        String data;

        try {

            data = mapper.writeValueAsString(tipo);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        }

        String json = "{\"id\":\"" + tipo.getId() + "\",\"nombre\":\"" + tipo.getNombre() + "\",\"tipo\":\""
                + tipo.getTipo() + "\"}";
        if (tipo != null)
            return ResponseMessage.message(
                    200,
                    "Tipo designación recuperado exitosamente",
                    json);

        return ResponseMessage.message(
                500,
                "el tipo de designación NO existe");
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String update(String json) {

        TipoDesignacion tipo;
        String data;

        try {
            tipo = mapper.readValue(json, TipoDesignacion.class);

            tipo = service.update(tipo);

            data = mapper.writeValueAsString(tipo);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        } catch (IOException e) {
            return ResponseMessage
                    .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }

        return ResponseMessage.message(
                200,
                "Se modificó correctamente el tipo de designación",
                data);
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String delete(@PathParam("id") int id) {
        TipoDesignacion tipo = service.delete(id);

        if (tipo == null)
            return ResponseMessage.message(
                    503,
                    "No se pudo eliminar el tipo de designación " + id);

        return ResponseMessage.message(
                200,
                "tipo de designación eliminado exitosamente",
                "{}");
    }

}