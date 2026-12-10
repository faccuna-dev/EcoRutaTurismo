package cl.duoc.ecoruta.dao;

import cl.duoc.ecoruta.conexion.ConexionBD;
import cl.duoc.ecoruta.model.Cliente;
import cl.duoc.ecoruta.validacion.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de ClienteDAO para MySQL.
 */
public class ClienteDaoImpl implements ClienteDAO {

    private static final String SQL_INSERT =
            "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
    private static final String SQL_SELECT_POR_RUT =
            "SELECT rut, nombre_completo, telefono, correo FROM cliente WHERE rut = ?";
    private static final String SQL_SELECT_TODOS =
            "SELECT rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo";

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo insertar el cliente " + cliente.getRut() + ".");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al insertar el cliente: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT_POR_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException | ValidacionException ex) {
            throw new PersistenciaException("Error al buscar el cliente: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException | ValidacionException ex) {
            throw new PersistenciaException("Error al listar los clientes: " + ex.getMessage(), ex);
        }
        return clientes;
    }

    private Cliente mapear(ResultSet rs) throws SQLException, ValidacionException {
        return new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("telefono"), rs.getString("correo"));
    }
}