package cl.duoc.ecoruta.model;

import cl.duoc.ecoruta.validacion.ValidacionException;
import cl.duoc.ecoruta.validacion.Validador;

/** Excursión de tipo Kayak. Datos propios: modalidad y profundidad máxima. */
public class Kayak extends Excursion {

    public static final int VALOR_BASE = 12000;     // pesos por participante
    public static final int PROFUNDIDAD_MIN = 1;
    public static final int PROFUNDIDAD_MAX = 30;

    private Modalidad modalidad;
    private int profundidadMaxima;                  // metros

    public Kayak(String codigo, String nombre, String destino, int duracionHoras,
                 int cantidadParticipantes, Temporada temporada, EstadoExcursion estado,
                 Cliente cliente, Modalidad modalidad, int profundidadMaxima)
            throws ValidacionException {
        super(codigo, nombre, destino, duracionHoras, cantidadParticipantes, temporada, estado, cliente);
        setModalidad(modalidad);
        setProfundidadMaxima(profundidadMaxima);
    }

    public Kayak(String codigo, String nombre, String destino, int duracionHoras,
                 int cantidadParticipantes, Temporada temporada, Cliente cliente,
                 Modalidad modalidad, int profundidadMaxima) throws ValidacionException {
        this(codigo, nombre, destino, duracionHoras, cantidadParticipantes, temporada,
                EstadoExcursion.REGISTRADA, cliente, modalidad, profundidadMaxima);
    }

    @Override
    public TipoExcursion getTipo() {
        return TipoExcursion.KAYAK;
    }

    @Override
    public int getValorBasePorParticipante() {
        return VALOR_BASE;
    }

    /** Individual: sin adicional. Doble: 2.000 por participante. */
    @Override
    public int getAdicionalPorParticipante() {
        return modalidad.getAdicional();
    }

    @Override
    protected void validarAtributosPropios() throws ValidacionException {
        Validador.validarSeleccion(modalidad, "la modalidad");
        Validador.validarRango(profundidadMaxima, "profundidad máxima (m)",
                PROFUNDIDAD_MIN, PROFUNDIDAD_MAX);
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public int getProfundidadMaxima() {
        return profundidadMaxima;
    }

    public void setModalidad(Modalidad modalidad) throws ValidacionException {
        this.modalidad = Validador.validarSeleccion(modalidad, "la modalidad");
    }

    public void setProfundidadMaxima(int profundidadMaxima) throws ValidacionException {
        this.profundidadMaxima = Validador.validarRango(profundidadMaxima, "profundidad máxima (m)",
                PROFUNDIDAD_MIN, PROFUNDIDAD_MAX);
    }
}
