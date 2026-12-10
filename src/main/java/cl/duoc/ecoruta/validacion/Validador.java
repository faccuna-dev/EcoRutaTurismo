package cl.duoc.ecoruta.validacion;

import java.util.regex.Pattern;

/**
 * Utilidad con reglas de validación y normalización de datos de entrada.
 */
public final class Validador {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^EX-\\d{4}$");
    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{7,8}-[0-9K]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^9\\d{8}$");
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");

    private Validador() {
    }

    /**
     * Valida que una cadena no sea nula ni esté vacía y elimina espacios extremos.
     */
    public static String validarTexto(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    /**
     * Valida que una cadena no esté vacía y que su longitud esté dentro del rango indicado.
     */
    public static String validarTexto(String valor, String campo, int min, int max)
            throws ValidacionException {
        String limpio = validarTexto(valor, campo);
        if (limpio.length() < min || limpio.length() > max) {
            throw new ValidacionException("El campo " + campo + " debe tener entre " + min
                    + " y " + max + " caracteres (ahora tiene " + limpio.length() + ").");
        }
        return limpio;
    }

    /**
     * Valida que un número entero se encuentre dentro del rango inclusivo especificado.
     */
    public static int validarRango(int valor, String campo, int min, int max)
            throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo " + campo + " debe estar entre " + min
                    + " y " + max + ".");
        }
        return valor;
    }

    /**
     * Valida que se haya seleccionado un elemento no nulo.
     */
    public static <T> T validarSeleccion(T valor, String campo) throws ValidacionException {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar " + campo + ".");
        }
        return valor;
    }

    /**
     * Valida y normaliza el código de excursión con formato EX-0000.
     */
    public static String validarCodigo(String codigo) throws ValidacionException {
        String limpio = validarTexto(codigo, "código").toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException(
                    "El código debe tener el formato EX-0000 (EX, guion y cuatro dígitos). Ejemplo: EX-0025.");
        }
        return limpio;
    }

    /**
     * Valida un RUT chileno mediante módulo 11 y lo normaliza al formato 12345678-5.
     */
    public static String validarRut(String rut) throws ValidacionException {
        String limpio = validarTexto(rut, "RUT").replace(".", "").replace(" ", "").toUpperCase();
        if (!PATRON_RUT.matcher(limpio).matches()) {
            throw new ValidacionException(
                    "El RUT debe tener el formato 12345678-5 (con guion y dígito verificador).");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 2);
        char digitoIngresado = limpio.charAt(limpio.length() - 1);

        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char digitoCorrecto;
        if (resto == 11) {
            digitoCorrecto = '0';
        } else if (resto == 10) {
            digitoCorrecto = 'K';
        } else {
            digitoCorrecto = (char) ('0' + resto);
        }
        if (digitoIngresado != digitoCorrecto) {
            throw new ValidacionException("El dígito verificador del RUT no es válido.");
        }
        return limpio;
    }

    /**
     * Valida un número de teléfono móvil chileno de 9 dígitos iniciado en 9.
     */
    public static String validarTelefono(String telefono) throws ValidacionException {
        String limpio = validarTexto(telefono, "teléfono").replace(" ", "");
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("El teléfono debe tener 9 dígitos y comenzar con 9.");
        }
        return limpio;
    }

    /**
     * Valida el formato y longitud máxima de un correo electrónico.
     */
    public static String validarCorreo(String correo) throws ValidacionException {
        String limpio = validarTexto(correo, "correo electrónico", 5, 100);
        if (!PATRON_CORREO.matcher(limpio).matches()) {
            throw new ValidacionException(
                    "El correo electrónico no tiene un formato válido. Ejemplo: nombre@dominio.cl");
        }
        return limpio;
    }
}