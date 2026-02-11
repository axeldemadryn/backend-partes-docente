package stateless;

import model.Licencia;

public interface ValidarLicenciaService {
    
    public String validarLicencia(Licencia licencia, boolean editando);
}
