package stateless;

import model.Designacion;
import model.Horario;
import model.Tipo;
import model.Persona;
import servlet.ResponseMessage;
import javax.ejb.Stateless;

import java.util.ArrayList;

import javax.ejb.EJB;

@Stateless
public class ValidarDesignacionServiceBean implements ValidarDesignacionService {

        @EJB
        private DesignacionService service;
        @EJB
        private PersonaService personaService;
        @EJB
        private InstanciaDesignacionService instanciaService;

        @Override
        public ArrayList<Object> validarDesignacion(Designacion designacion, boolean editando) {
                ArrayList<Object> designarONo = new ArrayList<>();
                if (instanciaService.instanciaEnElPeriodo(designacion.getInstanciaDesignacion().getId(),
                                designacion.getFechaInicio(), designacion.getFechaFin()) == null) {
                        designarONo.add(false);
                        designarONo.add(ResponseMessage.message(
                                        500,
                                        "No se puede otorgar la designación debido a que la instancia de designación no está activa para el período"));

                        return designarONo;

                }
                if (designacion.getHorarios() != null) {
                        Horario[] horarios = designacion.getHorarios()
                                        .toArray(new Horario[designacion.getHorarios().size()]);
                        int cargaHoraria = 0;
                        for (int i = 0; i < horarios.length; i++) {
                                cargaHoraria += horarios[i].getHora();
                        }

                        if (cargaHoraria > designacion.getInstanciaDesignacion().getCargaHoraria()) {
                                designarONo.add(false);
                                designarONo.add(ResponseMessage.message(
                                                500,
                                                "No se puede otorgar la designación debido a que supera la carga horaria = "
                                                                + designacion.getInstanciaDesignacion()
                                                                                .getCargaHoraria()
                                                                + " de la instancia"));

                                return designarONo;
                        }
                }
                if (service
                                .designacionesDadaInstanciaDesignacionYRango(designacion, editando)
                                .size() > 0
                                && instanciaService
                                                .find(designacion.getInstanciaDesignacion()
                                                                .getId())
                                                .getTipoDesignacion().getTipo().equals(Tipo.ESPACIO_CURRICULAR)) {

                        if (service.mismaDesignacion(service
                                        .designacionesDadaInstanciaDesignacionYRango(designacion, editando),
                                        designacion)) {
                                designarONo.add(false);
                                designarONo.add(ResponseMessage.message(
                                                200,
                                                personaService.findPersonaByDni(designacion.getPersona().getDni())
                                                                .getNombre()
                                                                + " "
                                                                + personaService.findPersonaByDni(
                                                                                designacion.getPersona().getDni())
                                                                                .getApellido()
                                                                + " NO ha sido designado/a debido a que ya ocupa la asignatura "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getTipoDesignacion().getNombre()
                                                                + " de la división "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getDivision()
                                                                                .getAnio()
                                                                + "º "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getDivision()
                                                                                .getNumDivision()
                                                                + "º turno "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getDivision()
                                                                                .getTurno()
                                                                + " para el período."));
                                return designarONo;
                        }

                        if ((boolean) service.verificarOtorgamientoDesignacionConSolapamiento(
                                        service.designacionesDadaInstanciaDesignacionYRango(designacion, editando),
                                        designacion)
                                        .get(0)) {
                                designarONo.add(true);
                                designarONo.add(ResponseMessage.message(
                                                200,
                                                personaService.findPersonaByDni(
                                                                designacion.getPersona().getDni()).getNombre() + " "
                                                                + personaService.findPersonaByDni(
                                                                                designacion.getPersona().getDni())
                                                                                .getApellido()
                                                                + " ha sido designado/a a la asignatura "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getTipoDesignacion()
                                                                                .getNombre()
                                                                + " a la división "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getDivision()
                                                                                .getAnio()
                                                                + "º "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getDivision()
                                                                                .getNumDivision()
                                                                + "º turno "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getDivision()
                                                                                .getTurno()
                                                                + " exitosamente, en reemplazo de "
                                                                + ((Persona) service
                                                                                .verificarOtorgamientoDesignacionConSolapamiento(
                                                                                                service.designacionesDadaInstanciaDesignacionYRango(
                                                                                                                designacion,
                                                                                                                editando),
                                                                                                designacion)
                                                                                .get(1))
                                                                                .getNombre()
                                                                + " "
                                                                + ((Persona) service
                                                                                .verificarOtorgamientoDesignacionConSolapamiento(
                                                                                                service.designacionesDadaInstanciaDesignacionYRango(
                                                                                                                designacion,
                                                                                                                editando),
                                                                                                designacion)
                                                                                .get(1))
                                                                                .getApellido()));
                                return designarONo;
                        }

                        designarONo.add(false);
                        designarONo.add(ResponseMessage.message(
                                        500,
                                        personaService.findPersonaByDni(designacion.getPersona().getDni()).getNombre()
                                                        + " "
                                                        + personaService.findPersonaByDni(
                                                                        designacion.getPersona().getDni()).getApellido()
                                                        + " NO ha sido designado/a debido a que la asignatura "
                                                        + instanciaService
                                                                        .find(designacion.getInstanciaDesignacion()
                                                                                        .getId())
                                                                        .getTipoDesignacion().getNombre()
                                                        + " de la división "
                                                        + instanciaService
                                                                        .find(designacion.getInstanciaDesignacion()
                                                                                        .getId())
                                                                        .getDivision()
                                                                        .getAnio()
                                                        + "º "
                                                        + instanciaService
                                                                        .find(designacion.getInstanciaDesignacion()
                                                                                        .getId())
                                                                        .getDivision()
                                                                        .getNumDivision()
                                                        + "º turno "
                                                        + instanciaService
                                                                        .find(designacion.getInstanciaDesignacion()
                                                                                        .getId())
                                                                        .getDivision()
                                                                        .getTurno()
                                                        + " lo ocupa "
                                                        + ((Persona) service
                                                                        .verificarOtorgamientoDesignacionConSolapamiento(
                                                                                        service.designacionesDadaInstanciaDesignacionYRango(
                                                                                                        designacion,
                                                                                                        editando),
                                                                                        designacion)
                                                                        .get(1))
                                                                        .getNombre()
                                                        + " "
                                                        + ((Persona) service
                                                                        .verificarOtorgamientoDesignacionConSolapamiento(
                                                                                        service.designacionesDadaInstanciaDesignacionYRango(
                                                                                                        designacion,
                                                                                                        editando),
                                                                                        designacion)
                                                                        .get(1))
                                                                        .getApellido()
                                                        + " para el período."));
                        return designarONo;
                }

                if (service
                                .designacionesDadaInstanciaDesignacionYRango(designacion, editando)
                                .size() > 0) {

                        if (service.mismaDesignacion(service
                                        .designacionesDadaInstanciaDesignacionYRango(designacion, editando),
                                        designacion)) {
                                designarONo.add(false);
                                designarONo.add(ResponseMessage.message(
                                                200,
                                                personaService.findPersonaByDni(designacion.getPersona().getDni())
                                                                .getNombre()
                                                                + " "
                                                                + personaService.findPersonaByDni(
                                                                                designacion.getPersona().getDni())
                                                                                .getApellido()
                                                                + " NO ha sido designado/a como "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getTipoDesignacion().getNombre()
                                                                + ". pues el cargo solicitado ya lo ocupa para el período"));
                                return designarONo;
                        }

                        if ((boolean) service.verificarOtorgamientoDesignacionConSolapamiento(
                                        service.designacionesDadaInstanciaDesignacionYRango(
                                                        designacion, editando),
                                        designacion)
                                        .get(0)) {
                                designarONo.add(true);
                                designarONo.add(ResponseMessage.message(
                                                200,
                                                personaService.findPersonaByDni(
                                                                designacion.getPersona().getDni()).getNombre() + " "
                                                                + personaService.findPersonaByDni(
                                                                                designacion.getPersona().getDni())
                                                                                .getApellido()
                                                                + " ha sido designado/a al cargo "
                                                                + instanciaService
                                                                                .find(designacion
                                                                                                .getInstanciaDesignacion()
                                                                                                .getId())
                                                                                .getTipoDesignacion().getNombre()
                                                                + " exitosamente, en reemplazo de "
                                                                + ((Persona) service
                                                                                .verificarOtorgamientoDesignacionConSolapamiento(
                                                                                                service.designacionesDadaInstanciaDesignacionYRango(
                                                                                                                designacion,
                                                                                                                editando),
                                                                                                designacion)
                                                                                .get(1))
                                                                                .getNombre()
                                                                + " "
                                                                + ((Persona) service
                                                                                .verificarOtorgamientoDesignacionConSolapamiento(
                                                                                                service.designacionesDadaInstanciaDesignacionYRango(
                                                                                                                designacion,
                                                                                                                editando),
                                                                                                designacion)
                                                                                .get(1))
                                                                                .getApellido()));
                                return designarONo;
                        }

                        designarONo.add(false);
                        designarONo.add(ResponseMessage.message(
                                        500,
                                        personaService.findPersonaByDni(designacion.getPersona().getDni()).getNombre()
                                                        + " "
                                                        + personaService.findPersonaByDni(
                                                                        designacion.getPersona().getDni()).getApellido()
                                                        + " NO ha sido designado/a como "
                                                        + instanciaService
                                                                        .find(designacion.getInstanciaDesignacion()
                                                                                        .getId())
                                                                        .getTipoDesignacion().getNombre()
                                                        + ". pues el cargo solicitado lo ocupa "
                                                        + ((Persona) service
                                                                        .verificarOtorgamientoDesignacionConSolapamiento(
                                                                                        service.designacionesDadaInstanciaDesignacionYRango(
                                                                                                        designacion,
                                                                                                        editando),
                                                                                        designacion)
                                                                        .get(1))
                                                                        .getNombre()
                                                        + " "
                                                        + ((Persona) service
                                                                        .verificarOtorgamientoDesignacionConSolapamiento(
                                                                                        service.designacionesDadaInstanciaDesignacionYRango(
                                                                                                        designacion,
                                                                                                        editando),
                                                                                        designacion)
                                                                        .get(1))
                                                                        .getApellido()
                                                        + " para el período"));
                        return designarONo;
                }

                return null;

        }

}
