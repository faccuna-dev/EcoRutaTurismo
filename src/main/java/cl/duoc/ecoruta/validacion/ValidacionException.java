package cl.duoc.ecoruta.validacion;

/**
 * Excepción lanzada cuando los datos ingresados no cumplen las reglas de validación del dominio.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}