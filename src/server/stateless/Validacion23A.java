package stateless;

import model.Licencia;
import model.Validacion;
import servlet.ResponseMessage;

public class Validacion23A implements ValidacionLicencia {

        private static final int DIAS_MAXIMO_ANUALES = 20;

        private static final int DIAS_MAXIMO = 120;

        private static final int DIAS_PRORROGACION = 60;

        @Override
        public String validar(Licencia licencia, LicenciaService service, boolean editando) {
                String resultado = "";

                if (service.diasEntreLicenciasOtorgadasEnUnAnio(licencia, editando) + service.diasPedidoLicencia(
                                licencia, editando) <= DIAS_MAXIMO_ANUALES
                                && service.diasEntreLicenciasOtorgadas(licencia, editando) + service.diasPedidoLicencia(
                                                licencia, editando) <= DIAS_MAXIMO) {

                        licencia.setLicenciaValida(Validacion.VALIDA);
                        resultado = ResponseMessage.message(200,
                                        "Se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido());
                } else if (service.diasEntreLicenciasOtorgadas(licencia, editando) + service.diasPedidoLicencia(
                                licencia, editando) > DIAS_MAXIMO
                                && service.diasEntreLicenciasOtorgadas(licencia, editando) == DIAS_MAXIMO
                                && service.diasPedidoLicencia(
                                                licencia, editando) == DIAS_PRORROGACION) {

                        licencia.setLicenciaValida(Validacion.VALIDA);
                        resultado = ResponseMessage.message(200,
                                        "Se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido());
                } else if (service.diasEntreLicenciasOtorgadas(licencia, editando) + service.diasPedidoLicencia(
                                licencia, editando) > DIAS_MAXIMO) {

                        licencia.setLicenciaValida(Validacion.NO_VALIDA);
                        resultado = ResponseMessage.message(500,
                                        "NO se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido()
                                                        + " debido a que supera el tope de 120 días de licencia en toda su carrera");
                } else {

                        licencia.setLicenciaValida(Validacion.NO_VALIDA);
                        resultado = ResponseMessage.message(500,
                                        "NO se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido()
                                                        + " debido a que supera el tope de 20 días de licencia");
                }
                return resultado;
        }

}
