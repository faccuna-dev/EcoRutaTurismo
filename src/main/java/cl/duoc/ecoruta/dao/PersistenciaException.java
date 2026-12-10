package cl.duoc.ecoruta.dao;

/**
 * Excepción personalizada para errores en la capa de persistencia.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}