package stateless;

import model.Designacion;
import model.Licencia;
import model.Persona;
import java.util.Calendar;
import java.util.Collection;

public interface PersonaService {
    public Persona findPersona(int id);

    public Persona findPersonaByDni(long dni);

    public Collection<Persona> findAllPersonas();

    public Collection<Persona> search(String num);

    public Persona delete(int id);

    public Persona create(Persona persona);

    public Persona update(Persona persona);

    public ResultsPage<Persona> findByPage(Integer page, Integer cantPerPage);

    public Collection<Designacion> cargosDadoIdPersona(int id);

    public Collection<Licencia> licenciasDadoIdPersona(int id);

    public Collection<Designacion> cargosDadaPersonaEnElPeriodo(int id, Calendar pedidoDesde, Calendar pedidoHasta);

}