package cl.duoc.ecoruta.model;

/** Dificultad de un Senderismo. El adicional es en pesos POR PARTICIPANTE. */
public enum Dificultad {
    FACIL("Fácil", 0),
    MODERADA("Moderada", 3000),
    DIFICIL("Difícil", 6000);

    private final String etiqueta;
    private final int adicional;

    Dificultad(String etiqueta, int adicional) {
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
