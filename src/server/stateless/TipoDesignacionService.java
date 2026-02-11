package stateless;

import model.TipoDesignacion;
import java.util.Collection;

public interface TipoDesignacionService {
    public TipoDesignacion find(int id);

    public TipoDesignacion findByNombre(String nombre);

    public Collection<TipoDesignacion> findAll();

    public TipoDesignacion delete(int id);

    public TipoDesignacion create(TipoDesignacion tipoDesignacion);

    public TipoDesignacion update(TipoDesignacion tipoDesignacion);

    public Collection<TipoDesignacion> search(String nombre);
}