package cl.duoc.ecoruta.model;

import cl.duoc.ecoruta.validacion.ValidacionException;
import cl.duoc.ecoruta.validacion.Validador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa a un cliente que contrata excursiones en EcoRuta Turismo.
 */
public class Cliente {

    public static final int NOMBRE_MIN = 5;
    public static final int NOMBRE_MAX = 60;

    private final String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;
    private final List<Excursion> excursiones = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String telefono, String correo)
            throws ValidacionException {
        this.rut = Validador.validarRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public List<Excursion> getExcursiones() {
        return Collections.unmodifiableList(excursiones);
    }

    public int getCantidadExcursiones() {
        return excursiones.size();
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        this.nombreCompleto = Validador.validarTexto(nombreCompleto, "nombre completo", NOMBRE_MIN, NOMBRE_MAX);
    }

    public void setTelefono(String telefono) throws ValidacionException {
        this.telefono = Validador.validarTelefono(telefono);
    }

    public void setCorreo(String correo) throws ValidacionException {
        this.correo = Validador.validarCorreo(correo);
    }

    public void agregarExcursion(Excursion excursion) {
        excursiones.add(excursion);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}