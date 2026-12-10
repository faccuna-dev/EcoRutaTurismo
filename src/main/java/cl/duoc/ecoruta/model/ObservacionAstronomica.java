package cl.duoc.ecoruta.model;

import cl.duoc.ecoruta.validacion.ValidacionException;
import cl.duoc.ecoruta.validacion.Validador;

/** Excursión de Observación astronómica. Datos propios: cantidad de telescopios y tipo de observación. */
public class ObservacionAstronomica extends Excursion {

    public static final int VALOR_BASE = 10000;     // pesos por participante
    public static final int TELESCOPIOS_MIN = 1;
    public static final int TELESCOPIOS_MAX = 10;

    private int cantidadTelescopios;
    private TipoObservacion tipoObservacion;

    public ObservacionAstronomica(String codigo, String nombre, String destino, int duracionHoras,
                                  int cantidadParticipantes, Temporada temporada,
                                  EstadoExcursion estado, Cliente cliente,
                                  int cantidadTelescopios, TipoObservacion tipoObservacion)
            throws ValidacionException {
        super(codigo, nombre, destino, duracionHoras, cantidadParticipantes, temporada, estado, cliente);
        setCantidadTelescopios(cantidadTelescopios);
        setTipoObservacion(tipoObservacion);
    }

    public ObservacionAstronomica(String codigo, String nombre, String destino, int duracionHoras,
                                  int cantidadParticipantes, Temporada temporada, Cliente cliente,
                                  int cantidadTelescopios, TipoObservacion tipoObservacion)
            throws ValidacionException {
        this(codigo, nombre, destino, duracionHoras, cantidadParticipantes, temporada,
                EstadoExcursion.REGISTRADA, cliente, cantidadTelescopios, tipoObservacion);
    }

    @Override
    public TipoExcursion getTipo() {
        return TipoExcursion.OBSERVACION_ASTRONOMICA;
    }

    @Override
    public int getValorBasePorParticipante() {
        return VALOR_BASE;
    }

    /** Planetaria 2.000, Lunar 1.000, Cielo profundo 5.000 por participante. */
    @Override
    public int getAdicionalPorParticipante() {
        return tipoObservacion.getAdicional();
    }

    @Override
    protected void validarAtributosPropios() throws ValidacionException {
        Validador.validarRango(cantidadTelescopios, "cantidad de telescopios",
                TELESCOPIOS_MIN, TELESCOPIOS_MAX);
        Validador.validarSeleccion(tipoObservacion, "el tipo de observación");
    }

    public int getCantidadTelescopios() {
        return cantidadTelescopios;
    }

    public TipoObservacion getTipoObservacion() {
        return tipoObservacion;
    }

    public void setCantidadTelescopios(int cantidadTelescopios) throws ValidacionException {
        this.cantidadTelescopios = Validador.validarRango(cantidadTelescopios,
                "cantidad de telescopios", TELESCOPIOS_MIN, TELESCOPIOS_MAX);
    }

    public void setTipoObservacion(TipoObservacion tipoObservacion) throws ValidacionException {
        this.tipoObservacion = Validador.validarSeleccion(tipoObservacion, "el tipo de observación");
    }
}
