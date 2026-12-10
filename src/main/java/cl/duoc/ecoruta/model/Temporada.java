package cl.duoc.ecoruta.model;

/**
 * Temporada de la excursión y su multiplicador de tarifa.
 */
public enum Temporada {
    BAJA("Baja", 1.00),
    MEDIA("Media", 1.15),
    ALTA("Alta", 1.30);

    private final String etiqueta;
    private final double multiplicador;

    Temporada(String etiqueta, double multiplicador) {
        this.etiqueta = etiqueta;
        this.multiplicador = multiplicador;
    }

    public double getMultiplicador() {
        return multiplicador;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}