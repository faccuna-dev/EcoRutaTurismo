package cl.duoc.ecoruta.model;

import cl.duoc.ecoruta.validacion.ValidacionException;
import cl.duoc.ecoruta.validacion.Validador;

/**
 * Clase base abstracta para las excursiones de EcoRuta Turismo.
 */
public abstract class Excursion implements Confirmable {

    public static final int NOMBRE_MIN = 5;
    public static final int NOMBRE_MAX = 50;
    public static final int DESTINO_MIN = 3;
    public static final int DESTINO_MAX = 60;
    public static final int DURACION_MIN = 1;
    public static final int DURACION_MAX = 24;
    public static final int PARTICIPANTES_MIN = 1;
    public static final int PARTICIPANTES_MAX = 20;

    private final String codigo;
    private String nombre;
    private String destino;
    private int duracionHoras;
    private int cantidadParticipantes;
    private Temporada temporada;
    private EstadoExcursion estado;
    private Cliente cliente;

    protected Excursion(String codigo, String nombre, String destino, int duracionHoras,
                        int cantidadParticipantes, Temporada temporada, EstadoExcursion estado,
                        Cliente cliente) throws ValidacionException {
        this.codigo = Validador.validarCodigo(codigo);
        setNombre(nombre);
        setDestino(destino);
        setDuracionHoras(duracionHoras);
        setCantidadParticipantes(cantidadParticipantes);
        setTemporada(temporada);
        setEstado(estado);
        setCliente(cliente);
    }

    protected Excursion(String codigo, String nombre, String destino, int duracionHoras,
                        int cantidadParticipantes, Temporada temporada, Cliente cliente)
            throws ValidacionException {
        this(codigo, nombre, destino, duracionHoras, cantidadParticipantes, temporada,
                EstadoExcursion.REGISTRADA, cliente);
    }

    public abstract TipoExcursion getTipo();

    public abstract int getValorBasePorParticipante();

    public abstract int getAdicionalPorParticipante();

    protected abstract void validarAtributosPropios() throws ValidacionException;

    public long calcularValor() {
        double total = (getValorBasePorParticipante() + getAdicionalPorParticipante())
                * cantidadParticipantes * temporada.getMultiplicador();
        return Math.round(total);
    }

    @Override
    public void confirmarInscripcion() throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("La excursión " + codigo + " no tiene un cliente asociado.");
        }
        Validador.validarRango(cantidadParticipantes, "cantidad de participantes",
                PARTICIPANTES_MIN, PARTICIPANTES_MAX);
        Validador.validarTexto(destino, "destino", DESTINO_MIN, DESTINO_MAX);
        validarAtributosPropios();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDestino() {
        return destino;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public int getCantidadParticipantes() {
        return cantidadParticipantes;
    }

    public Temporada getTemporada() {
        return temporada;
    }

    public EstadoExcursion getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validador.validarTexto(nombre, "nombre de la excursión", NOMBRE_MIN, NOMBRE_MAX);
    }

    public void setDestino(String destino) throws ValidacionException {
        this.destino = Validador.validarTexto(destino, "destino", DESTINO_MIN, DESTINO_MAX);
    }

    public void setDuracionHoras(int duracionHoras) throws ValidacionException {
        this.duracionHoras = Validador.validarRango(duracionHoras, "duración (horas)",
                DURACION_MIN, DURACION_MAX);
    }

    public void setCantidadParticipantes(int cantidadParticipantes) throws ValidacionException {
        this.cantidadParticipantes = Validador.validarRango(cantidadParticipantes,
                "cantidad de participantes", PARTICIPANTES_MIN, PARTICIPANTES_MAX);
    }

    public void setTemporada(Temporada temporada) throws ValidacionException {
        this.temporada = Validador.validarSeleccion(temporada, "la temporada");
    }

    public void setEstado(EstadoExcursion estado) throws ValidacionException {
        this.estado = Validador.validarSeleccion(estado, "el estado");
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        this.cliente = Validador.validarSeleccion(cliente, "un cliente para la excursión");
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}