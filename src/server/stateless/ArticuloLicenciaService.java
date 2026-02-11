package stateless;

import java.util.Collection;

import model.ArticuloLicencia;

public interface ArticuloLicenciaService {

    public ArticuloLicencia findByArticulo(String articulo);

    public Collection<ArticuloLicencia> search(String articulo);
}
