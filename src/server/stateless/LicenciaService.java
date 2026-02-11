package stateless;

import model.Licencia;

import java.util.Calendar;
import java.util.Collection;

public interface LicenciaService {

    public Licencia create(Licencia licencia);

    public Licencia update(Licencia licencia);

    public Integer diasPedidoLicencia(Licencia licencia, boolean editando);

    public Collection<Licencia> licenciasEnElMismoPeriodo(Licencia licencia, boolean editando);

    public Integer diasEntreLicenciasOtorgadasEnUnAnio(Licencia licencia, boolean editando);

    public Integer diasEntreLicenciasOtorgadasEnUnMes(Licencia licencia, boolean editando);

    public Integer diasEntreLicenciasOtorgadas(Licencia licencia, boolean editando);

    public Collection<Licencia> licenciasParaUnDia(Calendar fecha);

    public Collection<Licencia> findAll();

    public Licencia delete(int id);

    public Licencia find(int id);

    public Licencia find(Licencia licencia, boolean editando);
}
