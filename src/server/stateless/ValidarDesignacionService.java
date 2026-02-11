package stateless;

import java.util.ArrayList;

import model.Designacion;

public interface ValidarDesignacionService {

    public ArrayList<Object> validarDesignacion(Designacion designacion, boolean editando);
    
}
