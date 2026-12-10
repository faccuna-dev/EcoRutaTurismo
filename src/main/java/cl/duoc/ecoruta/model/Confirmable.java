package cl.duoc.ecoruta.model;

import cl.duoc.ecoruta.validacion.ValidacionException;

/**
 * Contrato para entidades cuya inscripción puede validarse y confirmarse.
 */
public interface Confirmable {

    /**
     * Valida que los datos requeridos estén completos antes de confirmar la inscripción.
     */
    void confirmarInscripcion() throws ValidacionException;
}