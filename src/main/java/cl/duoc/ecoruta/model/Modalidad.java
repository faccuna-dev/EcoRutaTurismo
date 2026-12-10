package cl.duoc.ecoruta.model;

/** Modalidad de un Kayak. El adicional es en pesos POR PARTICIPANTE. */
public enum Modalidad {
    INDIVIDUAL("Individual", 0),
    DOBLE("Doble", 2000);

    private final String etiqueta;
    private final int adicional;

    Modalidad(String etiqueta, int adicional) {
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
