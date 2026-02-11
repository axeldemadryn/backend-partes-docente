package stateless;

import model.Licencia;
import model.Validacion;
import servlet.ResponseMessage;

public class Validacion5A implements ValidacionLicencia {

        private static final int DIAS_MAXIMO_CON_GOCE = 30;

        private static final int DIAS_MAXIMO = 60;

        @Override
        public String validar(Licencia licencia, LicenciaService service, boolean editando) {
                String resultado = "";

                if (!licencia.isCertificadoMedico()) {
                        licencia.setLicenciaValida(Validacion.NO_VALIDA);
                        resultado = ResponseMessage.message(500,
                                        "NO se otorga Licencia artículo " +
                                                        licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido()
                                                        + " debido a que no tiene certificado médico");
                } else if (service.diasPedidoLicencia(
                                licencia, editando) == DIAS_MAXIMO_CON_GOCE
                                && (service.diasEntreLicenciasOtorgadasEnUnAnio(licencia, editando)
                                                + service.diasPedidoLicencia(
                                                                licencia, editando) == DIAS_MAXIMO_CON_GOCE
                                                || service.diasEntreLicenciasOtorgadasEnUnAnio(licencia,
                                                                editando)
                                                                + service.diasPedidoLicencia(
                                                                                licencia,
                                                                                editando) == DIAS_MAXIMO)) {

                        licencia.setLicenciaValida(Validacion.VALIDA);
                        resultado = ResponseMessage.message(200,
                                        "Se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido());
                } else if (service.diasEntreLicenciasOtorgadasEnUnAnio(licencia, editando)
                                + service.diasPedidoLicencia(
                                                licencia, editando) <= DIAS_MAXIMO_CON_GOCE) {

                        licencia.setLicenciaValida(Validacion.VALIDA);
                        resultado = ResponseMessage.message(200,
                                        "Se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido());
                } else {

                        licencia.setLicenciaValida(Validacion.NO_VALIDA);
                        resultado = ResponseMessage.message(500,
                                        "NO se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido()
                                                        + " debido a que supera el tope de 30 días de licencia");
                }
                return resultado;
        }

}
