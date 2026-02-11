package stateless;

import model.Licencia;
import model.Validacion;
import servlet.ResponseMessage;

public class Validacion36A implements ValidacionLicencia {
        private static final int DIAS_MAXIMO_MENSUALES = 2;

        private static final int DIAS_MAXIMO_ANUALES = 6;

        @Override
        public String validar(Licencia licencia, LicenciaService service, boolean editando) {
                String resultado = "";

                if (service.diasEntreLicenciasOtorgadasEnUnMes(licencia, editando) + service.diasPedidoLicencia(
                                licencia, editando) <= DIAS_MAXIMO_MENSUALES
                                && service.diasEntreLicenciasOtorgadasEnUnAnio(licencia, editando)
                                                + service.diasPedidoLicencia(
                                                                licencia, editando) <= DIAS_MAXIMO_ANUALES) {

                        licencia.setLicenciaValida(Validacion.VALIDA);
                        resultado = ResponseMessage.message(200,
                                        "Se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido());
                } else if (service.diasEntreLicenciasOtorgadasEnUnMes(licencia, editando) + service.diasPedidoLicencia(
                                licencia, editando) > DIAS_MAXIMO_MENSUALES) {

                        licencia.setLicenciaValida(Validacion.NO_VALIDA);
                        resultado = ResponseMessage.message(500,
                                        "NO se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido()
                                                        + " debido a que supera el tope de 2 días de licencia por mes");
                } else {

                        licencia.setLicenciaValida(Validacion.NO_VALIDA);
                        resultado = ResponseMessage.message(500,
                                        "NO se otorga Licencia artículo " + licencia.getArticuloLicencia().getArticulo()
                                                        + " a "
                                                        + licencia.getPersona().getNombre() + " "
                                                        + licencia.getPersona().getApellido()
                                                        + " debido a que supera el tope de 6 días de licencia por año");
                }
                return resultado;
        }

}