package cl.duoc.ecoruta.model;

/**
 * Estados ordenados del ciclo de vida de una excursión.
 */
public enum EstadoExcursion {
    REGISTRADA("Registrada"),
    CONFIRMADA("Confirmada"),
    EN_EJECUCION("En ejecución"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoExcursion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}