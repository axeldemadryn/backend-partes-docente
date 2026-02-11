package stateless;

import model.InstanciaDesignacion;
import servlet.ResponseMessage;
import javax.ejb.Stateless;

import java.util.ArrayList;

import javax.ejb.EJB;

@Stateless
public class ValidarInstanciaDesignacionServiceBean implements ValidarInstanciaDesignacionService {

    @EJB
    private DivisionService divisionService;

    @Override
    public ArrayList<Object> validarInstanciaDesignacion(InstanciaDesignacion instancia) {
        ArrayList<Object> designarONo = new ArrayList<>();
        if (instancia.getDivision() != null && divisionService.divisionEnElPeriodo(instancia.getDivision().getNumDivision(),
                instancia.getFechaInicio(), instancia.getFechaFin()) == null) {
            designarONo.add(false);
            designarONo.add(ResponseMessage.message(
                    500,
                    "No se puede crear la instancia de designación debido a que la división no está activa para el período"));

            return designarONo;

        }
        return null;
    }

}