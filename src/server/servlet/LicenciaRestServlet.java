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
import model.Licencia;
import stateless.LicenciaService;
import stateless.PersonaService;
import stateless.ValidarLicenciaService;

import java.io.IOException;
import java.util.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.stream.Collectors;
import java.util.Calendar;
import java.util.Collection;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

@Path("/licencias")
public class LicenciaRestServlet {
    @EJB
    private PersonaService personaService;
    @EJB
    private ValidarLicenciaService validarLicenciaService;
    @EJB
    private LicenciaService service;
    private ObjectMapper mapper; // Transforma JSON en Objetos y viceversa.

    public LicenciaRestServlet() {
        mapper = new ObjectMapper();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public String findAll() {
        Collection<Licencia> licencias = service.findAll();

        String data;

        try {
            data = mapper.writeValueAsString(licencias);
        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        }

        return ResponseMessage.message(
                200,
                "Licencias recuperadas con éxito",
                data);
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String find(@PathParam("id") int id) {
        Licencia licencia = service.find(id);
        String data;
        try {

            data = mapper.writeValueAsString(licencia);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        }

        if (licencia == null)
            return ResponseMessage.message(501, "No se encontró la licencia " + id);

        return ResponseMessage.message(
                200,
                "Licencia recuperada con éxito",
                data);
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String delete(@PathParam("id") int id) {
        Licencia licencia = service.delete(id);

        if (licencia == null)
            return ResponseMessage.message(
                    500,
                    "No se pudo eliminar la licencia " + id);

        return ResponseMessage.message(
                200,
                "licencia eliminada exitosamente",
                "{}");
    }

    @POST
    @Path("/consultaLicencia")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String consultaLicencia(String json) throws IOException {
        Licencia licencia;
        String data;

        try {
            licencia = mapper.readValue(json, Licencia.class);

            licencia = service.find(licencia, false);

            data = mapper.writeValueAsString(licencia);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        } catch (IOException e) {
            return ResponseMessage
                    .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }

        if (licencia == null)
            return ResponseMessage.message(
                    500,
                    "la licencia NO existe");

        return ResponseMessage.message(
                200,
                "Licencia recuperada con éxito",
                data);

    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String create(String json) {
        Licencia licencia;
        String data;

        try {
            licencia = mapper.readValue(json, Licencia.class);

            licencia = service.create(licencia);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        } catch (IOException e) {
            return ResponseMessage
                    .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }
        return validarLicenciaService.validarLicencia(licencia, false);
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String update(String json) {

        Licencia licencia;
        String data;

        try {
            licencia = mapper.readValue(json, Licencia.class);

            Licencia licenciaRegistro = service.find(licencia, true);

            if (licenciaRegistro == null)
                validarLicenciaService.validarLicencia(licencia, true);
            else
                service.update(licencia);

            data = mapper.writeValueAsString(licencia);

        } catch (JsonProcessingException e) {
            return ResponseMessage
                    .message(502, "No se pudo dar formato a la salida", e.getMessage());
        } catch (IOException e) {
            return ResponseMessage
                    .message(501, "Formato incorrecto en datos de entrada", e.getMessage());
        }

        return ResponseMessage.message(
                200,
                "Se modificó correctamente la licencia",
                data);
    }

    @GET
    @Path("/parteDiario/{fecha}")
    @Produces(MediaType.APPLICATION_JSON)
    public String parteDiario(@PathParam("fecha") String fecha) {
        Licencia[] licencias;

        String data = "";

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar cal = Calendar.getInstance();
            cal.setTime(sdf.parse(fecha));

            data = "{\"parteDiario\": {" +
                    "\"fecha\":\"" + fecha + "\"" +
                    ", \"docentes\": [";

            licencias = service.licenciasParaUnDia(cal).toArray(new Licencia[service.licenciasParaUnDia(cal).size()]);

            if (licencias.length > 0) {
                for (int i = 0; i < licencias.length; i++) {

                    data += "{"
                            + "\"dni\": " + licencias[i].getPersona().getDni() + ","
                            + "\"nombre\":\"" + licencias[i].getPersona().getNombre() + "\","
                            + "\"apellido\":\"" + licencias[i].getPersona().getApellido() + "\","
                            + "\"articulo\":\"" + licencias[i].getArticuloLicencia().getArticulo() + "\","
                            + "\"descripcion\":\"" + licencias[i].getArticuloLicencia().getDescripcion() + "\","
                            + "\"desde\":\"" + sdf.format(licencias[i].getPedidoDesde().getTime()) + "\","
                            + "\"hasta\":\"" + sdf.format(licencias[i].getPedidoHasta().getTime()) + "\"},";
                }
                data = data.substring(0, data.length() - 1);
            }

        } catch (ParseException e) {
            return ResponseMessage
                    .message(501, "Error al parsear el string a fecha", e.getMessage());
        }

        data += "]}}";

        return data;

    }

}
