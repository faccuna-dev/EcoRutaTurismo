package cl.duoc.ecoruta.model;

/** Tipo de observación de una Observación astronómica. Adicional en pesos POR PARTICIPANTE. */
public enum TipoObservacion {
    PLANETARIA("Planetaria", 2000),
    LUNAR("Lunar", 1000),
    CIELO_PROFUNDO("Cielo profundo", 5000);

    private final String etiqueta;
    private final int adicional;

    TipoObservacion(String etiqueta, int adicional) {
        this.etiqueta = etiqueta;
        this.adicional = adicional;
    }

    public int getAdicional() {
        return adicional;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
