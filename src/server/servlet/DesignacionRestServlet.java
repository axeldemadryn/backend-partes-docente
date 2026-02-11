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

import model.Designacion;
import model.Tipo;
import stateless.DesignacionService;
import stateless.InstanciaDesignacionService;
import stateless.PersonaService;
import stateless.ValidarDesignacionService;

import javax.ejb.EJB;
import java.io.IOException;
import java.util.stream.Collectors;
import java.util.Collection;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

@Path("/designaciones")
public class DesignacionRestServlet {
        @EJB
        private DesignacionService service;
        @EJB
        private ValidarDesignacionService validarDesignacionService;
        private ObjectMapper mapper; // Transforma JSON en Objetos y viceversa.

        public DesignacionRestServlet() {
                mapper = new ObjectMapper();
        }

        @GET
        @Produces(MediaType.APPLICATION_JSON)
        public String findAll() {
                Collection<Designacion> designaciones = service.findAll();

                String data;

                try {
                        data = mapper.writeValueAsString(designaciones);
                } catch (JsonProcessingException e) {
                        return ResponseMessage
                                        .message(502, "No se pudo dar formato a la salida", e.getMessage());
                }

                return ResponseMessage.message(
                                200,
                                "Designaciones recuperadas con éxito",
                                data);
        }

        @GET
        @Path("/{id}")
        @Produces(MediaType.APPLICATION_JSON)
        public String find(@PathParam("id") int id) throws IOException {
                Designacion designacion = service.find(id);

                String data;
                try {

                        data = mapper.writeValueAsString(designacion);

                } catch (JsonProcessingException e) {
                        return ResponseMessage
                                        .message(502, "No se pudo dar formato a la salida", e.getMessage());
                }

                if (designacion != null)
                        return ResponseMessage.message(
                                        200,
                                        "Designación recuperada exitosamente",
                                        data);
                return ResponseMessage.message(
                                500,
                                "la designación NO existe");

        }

        @DELETE
        @Path("/{id}")
        @Produces(MediaType.APPLICATION_JSON)
        public String delete(@PathParam("id") int id) {
                Designacion designacion = service.delete(id);

                if (designacion == null)
                        return ResponseMessage.message(
                                        500,
                                        "No se pudo eliminar la designación " + id);

                return ResponseMessage.message(
                                200,
                                "designación eliminada exitosamente",
                                "{}");
        }

        @PUT
        @Consumes(MediaType.APPLICATION_JSON)
        @Produces(MediaType.APPLICATION_JSON)
        public String update(String json) {

                Designacion designacion;
                String data;

                try {
                        designacion = mapper.readValue(json, Designacion.class);

                        String mensaje = "";
                        if (validarDesignacionService.validarDesignacion(designacion, true) != null)
                                mensaje = (String) validarDesignacionService
                                                .validarDesignacion(designacion, true)
                                                .get(1);
                        if (validarDesignacionService.validarDesignacion(designacion, true) != null
                                        && (boolean) validarDesignacionService
                                                        .validarDesignacion(designacion, true)
                                                        .get(0)) {
                                designacion = service.update(designacion);
                                return mensaje;
                        } else if (validarDesignacionService.validarDesignacion(designacion, true) != null
                                        && !((boolean) validarDesignacionService
                                                        .validarDesignacion(designacion, true)
                                                        .get(0))) {
                                return mensaje;
                        }

                        designacion = service.update(designacion);

                        data = mapper.writeValueAsString(designacion);

                } catch (JsonProcessingException e) {
                        return ResponseMessage
                                        .message(502, "No se pudo dar formato a la salida", e.getMessage());
                } catch (IOException e) {
                        return ResponseMessage
                                        .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
                }

                return ResponseMessage.message(
                                200,
                                "Se modificó correctamente la designación",
                                data);
        }

        @POST
        @Consumes(MediaType.APPLICATION_JSON)
        @Produces(MediaType.APPLICATION_JSON)
        public String create(String json) {

                Designacion designacion;

                try {
                        designacion = mapper.readValue(json, Designacion.class);

                        String mensaje = "";
                        if (validarDesignacionService.validarDesignacion(designacion, false) != null)
                                mensaje = (String) validarDesignacionService.validarDesignacion(designacion, false)
                                                .get(1);
                        if (validarDesignacionService.validarDesignacion(designacion, false) != null
                                        && (boolean) validarDesignacionService.validarDesignacion(designacion, false)
                                                        .get(0)) {
                                designacion = service.create(designacion);
                                return mensaje;
                        } else if (validarDesignacionService.validarDesignacion(designacion, false) != null
                                        && !((boolean) validarDesignacionService.validarDesignacion(designacion, false)
                                                        .get(0))) {
                                return mensaje;
                        }

                        designacion = service.create(designacion);

                } catch (JsonProcessingException e) {
                        return ResponseMessage
                                        .message(502, "No se pudo dar formato a la salida", e.getMessage());
                } catch (IOException e) {
                        return ResponseMessage
                                        .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
                }

                if (designacion.getInstanciaDesignacion().getTipoDesignacion().getTipo()
                                .equals(Tipo.ESPACIO_CURRICULAR))
                        return ResponseMessage.message(
                                        200,
                                        designacion.getPersona().getNombre() + " "
                                                        + designacion.getPersona().getApellido()
                                                        + " ha sido designado/a a la asignatura "
                                                        + designacion.getInstanciaDesignacion().getTipoDesignacion()
                                                                        .getNombre()
                                                        + " a la división "
                                                        + designacion.getInstanciaDesignacion().getDivision().getAnio()
                                                        + "º "
                                                        + designacion.getInstanciaDesignacion().getDivision()
                                                                        .getNumDivision()
                                                        + "º turno "
                                                        + designacion.getInstanciaDesignacion().getDivision().getTurno()
                                                        + " exitosamente");

                return ResponseMessage.message(
                                200,
                                designacion.getPersona().getNombre() + " " + designacion.getPersona().getApellido()
                                                + " ha sido designado/a como "
                                                + designacion.getInstanciaDesignacion().getTipoDesignacion().getNombre()
                                                + " exitosamente");
        }
}
