package cl.duoc.ecoruta.model;

/**
 * Tipos de excursión disponibles en el sistema.
 */
public enum TipoExcursion {
    SENDERISMO("Senderismo"),
    KAYAK("Kayak"),
    OBSERVACION_ASTRONOMICA("Observación astronómica");

    private final String etiqueta;

    TipoExcursion(String etiqueta) {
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