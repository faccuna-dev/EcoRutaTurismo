package cl.duoc.ecoruta.model;

import cl.duoc.ecoruta.validacion.ValidacionException;
import cl.duoc.ecoruta.validacion.Validador;

/**
 * Excursión de tipo Senderismo.
 */
public class Senderismo extends Excursion {

    public static final int VALOR_BASE = 8000;
    public static final int DESNIVEL_MIN = 50;
    public static final int DESNIVEL_MAX = 2000;

    private Dificultad dificultad;
    private int desnivelPositivo;

    public Senderismo(String codigo, String nombre, String destino, int duracionHoras,
                      int cantidadParticipantes, Temporada temporada, EstadoExcursion estado,
                      Cliente cliente, Dificultad dificultad, int desnivelPositivo)
            throws ValidacionException {
        super(codigo, nombre, destino, duracionHoras, cantidadParticipantes, temporada, estado, cliente);
        setDificultad(dificultad);
        setDesnivelPositivo(desnivelPositivo);
    }

    public Senderismo(String codigo, String nombre, String destino, int duracionHoras,
                      int cantidadParticipantes, Temporada temporada, Cliente cliente,
                      Dificultad dificultad, int desnivelPositivo) throws ValidacionException {
        this(codigo, nombre, destino, duracionHoras, cantidadParticipantes, temporada,
                EstadoExcursion.REGISTRADA, cliente, dificultad, desnivelPositivo);
    }

    @Override
    public TipoExcursion getTipo() {
        return TipoExcursion.SENDERISMO;
    }

    @Override
    public int getValorBasePorParticipante() {
        return VALOR_BASE;
    }

    @Override
    public int getAdicionalPorParticipante() {
        return dificultad.getAdicional();
    }

    @Override
    protected void validarAtributosPropios() throws ValidacionException {
        Validador.validarSeleccion(dificultad, "la dificultad");
        Validador.validarRango(desnivelPositivo, "desnivel positivo (m)", DESNIVEL_MIN, DESNIVEL_MAX);
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public int getDesnivelPositivo() {
        return desnivelPositivo;
    }

    public void setDificultad(Dificultad dificultad) throws ValidacionException {
        this.dificultad = Validador.validarSeleccion(dificultad, "la dificultad");
    }

    public void setDesnivelPositivo(int desnivelPositivo) throws ValidacionException {
        this.desnivelPositivo = Validador.validarRango(desnivelPositivo, "desnivel positivo (m)",
                DESNIVEL_MIN, DESNIVEL_MAX);
    }
}