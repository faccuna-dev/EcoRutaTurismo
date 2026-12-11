package cl.duoc.ecoruta;

/**
 * Lanzador alternativo que delega la ejecución en {@link App} para evitar conflictos
 * con la carga de módulos de JavaFX al iniciar la aplicación.
 */
public class Launcher {

    public static void main(String[] args) {
        App.main(args);
    }
}