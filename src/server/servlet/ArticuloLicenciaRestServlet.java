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

import model.ArticuloLicencia;
import stateless.ArticuloLicenciaService;

import javax.ejb.EJB;
import java.io.IOException;
import java.util.stream.Collectors;
import java.util.Collection;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

@Path("/articulosLicencia")
public class ArticuloLicenciaRestServlet {
        @EJB
        private ArticuloLicenciaService service;
        private ObjectMapper mapper; // Transforma JSON en Objetos y viceversa.

        public ArticuloLicenciaRestServlet() {
                mapper = new ObjectMapper();
        }

        @GET
        @Path("/search/{search}")
        @Produces(MediaType.APPLICATION_JSON)
        public String search(@PathParam("search") String search) {

                // Se modifica este método para que utilice el servicio
                Collection<ArticuloLicencia> articulos = service.search(search);

                if (articulos == null || articulos.isEmpty()) {
                        return ResponseMessage.message(505,
                                        "No existe articulo licencia para la búsqueda indicada: " + search);
                }

                String data;
                try {

                        data = mapper.writeValueAsString(articulos);

                } catch (IOException e) {
                        return ResponseMessage.message(501, "Formato incorrecto en datos de entrada", e.getMessage());
                }

                return ResponseMessage.message(200, "Se recuperaron los articulo licencia buscados", data);
        }

}
