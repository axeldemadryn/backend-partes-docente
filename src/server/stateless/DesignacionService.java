package stateless;

import model.Designacion;

import java.util.ArrayList;
import java.util.Collection;

public interface DesignacionService {

    public Designacion create(Designacion designacion);

    public Designacion delete(int id);

    public Designacion update(Designacion designacion); 

    public Designacion find(int id);

    public Designacion find(Designacion designacion);

    public Collection<Designacion> findAll();

    public boolean mismaDesignacion(Collection<Designacion> designaciones, Designacion designacion);

    public Collection<Designacion> designacionesDadaInstanciaDesignacionYRango(Designacion designacion, boolean editabdo);

    public ArrayList<Object> verificarOtorgamientoDesignacionConSolapamiento(
            Collection<Designacion> designacionesSolapadas, Designacion nuevaDesignacion);
}
