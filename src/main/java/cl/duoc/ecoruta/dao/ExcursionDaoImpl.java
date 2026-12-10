package cl.duoc.ecoruta.dao;

import cl.duoc.ecoruta.conexion.ConexionBD;
import cl.duoc.ecoruta.model.Cliente;
import cl.duoc.ecoruta.model.Dificultad;
import cl.duoc.ecoruta.model.EstadoExcursion;
import cl.duoc.ecoruta.model.Excursion;
import cl.duoc.ecoruta.model.Kayak;
import cl.duoc.ecoruta.model.Modalidad;
import cl.duoc.ecoruta.model.ObservacionAstronomica;
import cl.duoc.ecoruta.model.Senderismo;
import cl.duoc.ecoruta.model.Temporada;
import cl.duoc.ecoruta.model.TipoExcursion;
import cl.duoc.ecoruta.model.TipoObservacion;
import cl.duoc.ecoruta.validacion.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación JDBC de ExcursionDAO para MySQL con soporte transaccional.
 */
public class ExcursionDaoImpl implements ExcursionDAO {

    private static final String SQL_INSERT = "INSERT INTO excursion (codigo, nombre, destino, "
            + "duracion_horas, cantidad_participantes, temporada, estado, tipo, rut_cliente) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_SENDERISMO =
            "INSERT INTO senderismo (codigo, dificultad, desnivel_positivo) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_KAYAK =
            "INSERT INTO kayak (codigo, modalidad, profundidad_maxima) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_ASTRONOMIA = "INSERT INTO observacion_astronomica "
            + "(codigo, cantidad_telescopios, tipo_observacion) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE = "UPDATE excursion SET nombre = ?, destino = ?, "
            + "duracion_horas = ?, cantidad_participantes = ?, temporada = ?, estado = ?, "
            + "rut_cliente = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_SENDERISMO =
            "UPDATE senderismo SET dificultad = ?, desnivel_positivo = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_KAYAK =
            "UPDATE kayak SET modalidad = ?, profundidad_maxima = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_ASTRONOMIA = "UPDATE observacion_astronomica SET "
            + "cantidad_telescopios = ?, tipo_observacion = ? WHERE codigo = ?";

    private static final String SQL_DELETE = "DELETE FROM excursion WHERE codigo = ?";

    private static final String SQL_SELECT = "SELECT e.codigo, e.nombre, e.destino, e.duracion_horas, "
            + "e.cantidad_participantes, e.temporada, e.estado, e.tipo, "
            + "c.rut, c.nombre_completo, c.telefono, c.correo, "
            + "s.dificultad, s.desnivel_positivo, k.modalidad, k.profundidad_maxima, "
            + "o.cantidad_telescopios, o.tipo_observacion "
            + "FROM excursion e "
            + "JOIN cliente c ON c.rut = e.rut_cliente "
            + "LEFT JOIN senderismo s ON s.codigo = e.codigo "
            + "LEFT JOIN kayak k ON k.codigo = e.codigo "
            + "LEFT JOIN observacion_astronomica o ON o.codigo = e.codigo";

    @Override
    public void insertar(Excursion excursion) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
                ps.setString(1, excursion.getCodigo());
                ps.setString(2, excursion.getNombre());
                ps.setString(3, excursion.getDestino());
                ps.setInt(4, excursion.getDuracionHoras());
                ps.setInt(5, excursion.getCantidadParticipantes());
                ps.setString(6, excursion.getTemporada().name());
                ps.setString(7, excursion.getEstado().name());
                ps.setString(8, excursion.getTipo().name());
                ps.setString(9, excursion.getCliente().getRut());
                verificarFilas(ps.executeUpdate(), "insertar la excursión " + excursion.getCodigo());
            }
            insertarDetalle(conexion, excursion);
            conexion.commit();
        } catch (SQLException ex) {
            ConexionBD.deshacer(conexion);
            throw new PersistenciaException("Error al insertar la excursión " + excursion.getCodigo()
                    + ": " + ex.getMessage(), ex);
        } catch (PersistenciaException ex) {
            ConexionBD.deshacer(conexion);
            throw ex;
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    private void insertarDetalle(Connection conexion, Excursion excursion)
            throws SQLException, PersistenciaException {
        switch (excursion.getTipo()) {
            case SENDERISMO -> {
                Senderismo s = (Senderismo) excursion;
                try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERT_SENDERISMO)) {
                    ps.setString(1, s.getCodigo());
                    ps.setString(2, s.getDificultad().name());
                    ps.setInt(3, s.getDesnivelPositivo());
                    verificarFilas(ps.executeUpdate(), "insertar el detalle de senderismo");
                }
            }
            case KAYAK -> {
                Kayak k = (Kayak) excursion;
                try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERT_KAYAK)) {
                    ps.setString(1, k.getCodigo());
                    ps.setString(2, k.getModalidad().name());
                    ps.setInt(3, k.getProfundidadMaxima());
                    verificarFilas(ps.executeUpdate(), "insertar el detalle de kayak");
                }
            }
            case OBSERVACION_ASTRONOMICA -> {
                ObservacionAstronomica o = (ObservacionAstronomica) excursion;
                try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERT_ASTRONOMIA)) {
                    ps.setString(1, o.getCodigo());
                    ps.setInt(2, o.getCantidadTelescopios());
                    ps.setString(3, o.getTipoObservacion().name());
                    verificarFilas(ps.executeUpdate(), "insertar el detalle de observación astronómica");
                }
            }
        }
    }
    @Override
    public void actualizar(Excursion excursion) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
                ps.setString(1, excursion.getNombre());
                ps.setString(2, excursion.getDestino());
                ps.setInt(3, excursion.getDuracionHoras());
                ps.setInt(4, excursion.getCantidadParticipantes());
                ps.setString(5, excursion.getTemporada().name());
                ps.setString(6, excursion.getEstado().name());
                ps.setString(7, excursion.getCliente().getRut());
                ps.setString(8, excursion.getCodigo());
                verificarFilas(ps.executeUpdate(), "actualizar la excursión " + excursion.getCodigo());
            }
            actualizarDetalle(conexion, excursion);
            conexion.commit();
        } catch (SQLException ex) {
            ConexionBD.deshacer(conexion);
            throw new PersistenciaException("Error al actualizar la excursión " + excursion.getCodigo()
                    + ": " + ex.getMessage(), ex);
        } catch (PersistenciaException ex) {
            ConexionBD.deshacer(conexion);
            throw ex;
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    private void actualizarDetalle(Connection conexion, Excursion excursion)
            throws SQLException, PersistenciaException {
        switch (excursion.getTipo()) {
            case SENDERISMO -> {
                Senderismo s = (Senderismo) excursion;
                try (PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE_SENDERISMO)) {
                    ps.setString(1, s.getDificultad().name());
                    ps.setInt(2, s.getDesnivelPositivo());
                    ps.setString(3, s.getCodigo());
                    verificarFilas(ps.executeUpdate(), "actualizar el detalle de senderismo");
                }
            }
            case KAYAK -> {
                Kayak k = (Kayak) excursion;
                try (PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE_KAYAK)) {
                    ps.setString(1, k.getModalidad().name());
                    ps.setInt(2, k.getProfundidadMaxima());
                    ps.setString(3, k.getCodigo());
                    verificarFilas(ps.executeUpdate(), "actualizar el detalle de kayak");
                }
            }
            case OBSERVACION_ASTRONOMICA -> {
                ObservacionAstronomica o = (ObservacionAstronomica) excursion;
                try (PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE_ASTRONOMIA)) {
                    ps.setInt(1, o.getCantidadTelescopios());
                    ps.setString(2, o.getTipoObservacion().name());
                    ps.setString(3, o.getCodigo());
                    verificarFilas(ps.executeUpdate(), "actualizar el detalle de observación astronómica");
                }
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
                ps.setString(1, codigo);
                verificarFilas(ps.executeUpdate(), "eliminar la excursión " + codigo);
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al eliminar la excursión " + codigo
                    + ": " + ex.getMessage(), ex);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public Excursion buscarPorCodigo(String codigo) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_SELECT + " WHERE e.codigo = ?")) {
                ps.setString(1, codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearFila(rs, new HashMap<>());
                    }
                    return null;
                }
            }
        } catch (SQLException | ValidacionException ex) {
            throw new PersistenciaException("Error al buscar la excursión " + codigo
                    + ": " + ex.getMessage(), ex);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public List<Excursion> listarTodas() throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_SELECT + " ORDER BY e.codigo");
                 ResultSet rs = ps.executeQuery()) {
                List<Excursion> lista = new ArrayList<>();
                Map<String, Cliente> cacheClientes = new HashMap<>();
                while (rs.next()) {
                    lista.add(mapearFila(rs, cacheClientes));
                }
                return lista;
            }
        } catch (SQLException | ValidacionException ex) {
            throw new PersistenciaException("Error al listar las excursiones: " + ex.getMessage(), ex);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    private Excursion mapearFila(ResultSet rs, Map<String, Cliente> cacheClientes)
            throws SQLException, ValidacionException {
        String rut = rs.getString("rut");
        Cliente cliente = cacheClientes.get(rut);
        if (cliente == null) {
            cliente = new Cliente(
                    rut,
                    rs.getString("nombre_completo"),
                    rs.getString("telefono"),
                    rs.getString("correo"));
            cacheClientes.put(rut, cliente);
        }

        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String destino = rs.getString("destino");
        int duracion = rs.getInt("duracion_horas");
        int participantes = rs.getInt("cantidad_participantes");
        Temporada temporada = Temporada.valueOf(rs.getString("temporada"));
        EstadoExcursion estado = EstadoExcursion.valueOf(rs.getString("estado"));
        TipoExcursion tipo = TipoExcursion.valueOf(rs.getString("tipo"));

        return switch (tipo) {
            case SENDERISMO -> new Senderismo(
                    codigo, nombre, destino, duracion, participantes, temporada, estado, cliente,
                    Dificultad.valueOf(rs.getString("dificultad")),
                    rs.getInt("desnivel_positivo"));
            case KAYAK -> new Kayak(
                    codigo, nombre, destino, duracion, participantes, temporada, estado, cliente,
                    Modalidad.valueOf(rs.getString("modalidad")),
                    rs.getInt("profundidad_maxima"));
            case OBSERVACION_ASTRONOMICA -> new ObservacionAstronomica(
                    codigo, nombre, destino, duracion, participantes, temporada, estado, cliente,
                    rs.getInt("cantidad_telescopios"),
                    TipoObservacion.valueOf(rs.getString("tipo_observacion")));
        };
    }

    private void verificarFilas(int filasAfectadas, String accion) throws PersistenciaException {
        if (filasAfectadas == 0) {
            throw new PersistenciaException("No se pudo " + accion
                    + ": ningún registro fue modificado en la base de datos.");
        }
    }
}
