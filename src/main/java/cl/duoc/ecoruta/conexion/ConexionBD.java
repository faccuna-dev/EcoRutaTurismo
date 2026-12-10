package cl.duoc.ecoruta.conexion;

import cl.duoc.ecoruta.dao.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilidad encargada de gestionar la conexión y el control transaccional con MySQL.
 */
public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/ecoruta_turismo";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    /**
     * Abre y retorna una nueva conexión hacia la base de datos.
     */
    public static Connection obtenerConexion() throws PersistenciaException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al conectar con la base de datos: " + ex.getMessage(), ex);
        }
    }

    /**
     * Cierra la conexión proporcionada de forma segura si no es nula.
     */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ex) {
                System.err.println("No se pudo cerrar la conexión: " + ex.getMessage());
            }
        }
    }

    /**
     * Revierte los cambios pendientes de una transacción activa.
     */
    public static void deshacer(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException ex) {
                System.err.println("No se pudo revertir la transacción: " + ex.getMessage());
            }
        }
    }
}