package stateless;

import model.Division;

import java.util.Calendar;
import java.util.Collection;

public interface DivisionService {
    public Division find(int id);

    public Division findByNumDivision(int numDivision);

    public Collection<Division> findAll();

    public Division delete(int id);

    public Division create(Division division);

    public Division update(Division division); 

    public Collection<Division> search(String search);

    public Division divisionEnElPeriodo(int id, Calendar fechaInicio, Calendar fechaFin);
}
