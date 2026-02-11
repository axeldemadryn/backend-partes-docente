package stateless;

import model.Licencia;
import servlet.ResponseMessage;
import javax.ejb.Stateless;
import model.Validacion;

import javax.ejb.EJB;

@Stateless
public class ValidarLicenciaServiceBean implements ValidarLicenciaService {
    @EJB
    private PersonaService personaService;
    @EJB
    private LicenciaService service;

    @Override
    public String validarLicencia(Licencia licencia, boolean editando) {
        boolean valido = true;
        String resultado = "";

        if (personaService.cargosDadaPersonaEnElPeriodo(licencia.getPersona().getId(), licencia.getPedidoDesde(),
                licencia.getPedidoHasta()).size() == 0) {
            valido = false;
            licencia.setLicenciaValida(Validacion.NO_VALIDA);
            resultado = ResponseMessage.message(500,
                    "NO se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo() + " a "
                            + licencia.getPersona().getNombre() + " " + licencia.getPersona().getApellido()
                            + " debido a que el agente no posee designación ese día en la institución");
        } else if (service.licenciasEnElMismoPeriodo(licencia, editando).size() > 0) {
            valido = false;
            licencia.setLicenciaValida(Validacion.NO_VALIDA);
            resultado = ResponseMessage.message(500,
                    "NO se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo() + " a "
                            + licencia.getPersona().getNombre() + " " + licencia.getPersona().getApellido()
                            + " debido a que ya posee una licencia en el mismo período");
        }

        if (valido) {
            ValidacionLicencia validacion = ValidacionLicenciaFactory
                    .factory(licencia.getArticuloLicencia().getArticulo());
            if (validacion != null)
                resultado = validacion.validar(licencia, service, editando);
            else {
                licencia.setLicenciaValida(Validacion.NO_VALIDA);
                resultado = ResponseMessage.message(500, "Licencia inválida");
            }
        }
        if (!editando || (editando && licencia.getLicenciaValida().equals(Validacion.VALIDA)))
            service.update(licencia);
        return resultado;
    }

}
