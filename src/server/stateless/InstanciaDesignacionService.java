package stateless;

import model.Designacion;
import model.InstanciaDesignacion;

import java.util.Calendar;
import java.util.Collection;

public interface InstanciaDesignacionService {
    public InstanciaDesignacion find(int id);

    public InstanciaDesignacion find(InstanciaDesignacion instancia);

    public InstanciaDesignacion instanciaEnElPeriodo(int id, Calendar fechaInicio, Calendar fechaFin);

    public Collection<InstanciaDesignacion> findAll();

    public InstanciaDesignacion delete(int id);

    public InstanciaDesignacion create(InstanciaDesignacion tnstanciaDesignacion);

    public InstanciaDesignacion update(InstanciaDesignacion instanciaDesignacion);

    public Collection<Designacion> designacionesDadaInstanciaDesignacion(int idInstanciaDesignacion);

    public Collection<InstanciaDesignacion> search(String num);
}
