package stateless;

import model.Licencia;

public interface ValidacionLicencia {

    public String validar(Licencia licencia, LicenciaService service, boolean editando);
}