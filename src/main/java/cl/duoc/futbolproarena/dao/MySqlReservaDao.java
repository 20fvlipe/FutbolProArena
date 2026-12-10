package cl.duoc.futbolproarena.dao;

import cl.duoc.futbolproarena.exception.PersistenciaException;
import cl.duoc.futbolproarena.model.CategoriaFutbol11;
import cl.duoc.futbolproarena.model.Cliente;
import cl.duoc.futbolproarena.model.EstadoReserva;
import cl.duoc.futbolproarena.model.Reserva;
import cl.duoc.futbolproarena.model.ReservaFutbol11;
import cl.duoc.futbolproarena.model.ReservaFutbolito;
import cl.duoc.futbolproarena.model.TipoHorario;
import cl.duoc.futbolproarena.model.TipoSuperficie;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalTime;

public class MySqlReservaDao implements ReservaDao {

    private static final String SELECT_BASE = """
            SELECT r.codigo, r.rut_cliente, c.nombre_completo, c.telefono,
                   r.tipo_reserva, r.nombre_equipo, r.fecha_partido, r.hora_inicio,
                   r.horario, r.numero_cancha, r.estado,
                   rf.duracion_minutos, rf.cantidad_petos,
                   r11.categoria, r11.tipo_superficie, r11.incluye_arbitro, r11.cantidad_camarines
            FROM reserva r
            INNER JOIN cliente c ON r.rut_cliente = c.rut
            LEFT JOIN reserva_futbolito rf ON r.codigo = rf.codigo_reserva
            LEFT JOIN reserva_futbol11 r11 ON r.codigo = r11.codigo_reserva
            """;

    @Override
    public List<Reserva> listarTodas() throws PersistenciaException {
        String sql = SELECT_BASE + " ORDER BY r.fecha_partido ASC, r.hora_inicio ASC, r.codigo ASC";
        List<Reserva> lista = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar reservas desde MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarRecursos(rs, ps, conn);
        }
    }

    @Override
    public Optional<Reserva> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SELECT_BASE + " WHERE r.codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapearReserva(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar reserva por código: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarRecursos(rs, ps, conn);
        }
    }

    @Override
    public void insertar(Reserva reserva) throws PersistenciaException {
        String sqlPadre = """
                INSERT INTO reserva (codigo, rut_cliente, tipo_reserva, nombre_equipo,
                                     fecha_partido, hora_inicio, horario, numero_cancha, estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        Connection conn = null;
        PreparedStatement psPadre = null;

        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            psPadre = conn.prepareStatement(sqlPadre);
            psPadre.setString(1, reserva.getCodigo());
            psPadre.setString(2, reserva.getCliente().getRut());
            psPadre.setString(3, (reserva instanceof ReservaFutbolito) ? "FUTBOLITO" : "FUTBOL11");
            psPadre.setString(4, reserva.getNombreEquipo());
            psPadre.setDate(5, Date.valueOf(reserva.getFechaPartido()));
            psPadre.setTime(6, Time.valueOf(reserva.getHoraInicio()));
            psPadre.setString(7, reserva.getHorario().name());
            psPadre.setInt(8, reserva.getNumeroCancha());
            psPadre.setString(9, reserva.getEstado().name());

            int filasPadre = psPadre.executeUpdate();
            if (filasPadre == 0) {
                throw new PersistenciaException("No se insertó el registro principal de la reserva.");
            }

            insertarDetalleHijo(conn, reserva);
            conn.commit();
        } catch (SQLException | PersistenciaException e) {
            rollbackSilencioso(conn);
            if (e instanceof PersistenciaException pe) throw pe;
            throw new PersistenciaException("Error al insertar reserva en MySQL: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn);
            ConexionBD.cerrarRecursos(null, psPadre, conn);
        }
    }

    @Override
    public void actualizar(Reserva reserva) throws PersistenciaException {
        String sqlPadre = """
                UPDATE reserva
                SET rut_cliente = ?, tipo_reserva = ?, nombre_equipo = ?,
                    fecha_partido = ?, hora_inicio = ?, horario = ?, numero_cancha = ?, estado = ?
                WHERE codigo = ?
                """;
        Connection conn = null;
        PreparedStatement psPadre = null;

        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            psPadre = conn.prepareStatement(sqlPadre);
            psPadre.setString(1, reserva.getCliente().getRut());
            psPadre.setString(2, (reserva instanceof ReservaFutbolito) ? "FUTBOLITO" : "FUTBOL11");
            psPadre.setString(3, reserva.getNombreEquipo());
            psPadre.setDate(4, Date.valueOf(reserva.getFechaPartido()));
            psPadre.setTime(5, Time.valueOf(reserva.getHoraInicio()));
            psPadre.setString(6, reserva.getHorario().name());
            psPadre.setInt(7, reserva.getNumeroCancha());
            psPadre.setString(8, reserva.getEstado().name());
            psPadre.setString(9, reserva.getCodigo());

            int filasPadre = psPadre.executeUpdate();
            if (filasPadre == 0) {
                throw new PersistenciaException("No se encontró la reserva " + reserva.getCodigo() + " para actualizar.");
            }

            eliminarDetallesHijos(conn, reserva.getCodigo());
            insertarDetalleHijo(conn, reserva);
            conn.commit();
        } catch (SQLException | PersistenciaException e) {
            rollbackSilencioso(conn);
            if (e instanceof PersistenciaException pe) throw pe;
            throw new PersistenciaException("Error al actualizar reserva en MySQL: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn);
            ConexionBD.cerrarRecursos(null, psPadre, conn);
        }
    }

    @Override
    public void actualizarEstado(String codigo, EstadoReserva nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE reserva SET estado = ? WHERE codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, nuevoEstado.name());
            ps.setString(2, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la reserva " + codigo + " para cambiar de estado.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar estado de reserva: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarRecursos(null, ps, conn);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM reserva WHERE codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la reserva " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar reserva: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarRecursos(null, ps, conn);
        }
    }

    private void insertarDetalleHijo(Connection conn, Reserva reserva) throws SQLException, PersistenciaException {
        if (reserva instanceof ReservaFutbolito rf) {
            String sql = "INSERT INTO reserva_futbolito (codigo_reserva, duracion_minutos, cantidad_petos) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rf.getCodigo());
                ps.setInt(2, rf.getDuracionMinutos());
                ps.setInt(3, rf.getCantidadPetos());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle de Futbolito.");
                }
            }
        } else if (reserva instanceof ReservaFutbol11 r11) {
            String sql = """
                    INSERT INTO reserva_futbol11 (codigo_reserva, categoria, tipo_superficie, incluye_arbitro, cantidad_camarines)
                    VALUES (?, ?, ?, ?, ?)
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, r11.getCodigo());
                ps.setString(2, r11.getCategoria().name());
                ps.setString(3, r11.getTipoSuperficie().name());
                ps.setBoolean(4, r11.isIncluyeArbitro());
                ps.setInt(5, r11.getCantidadCamarines());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle de Fútbol 11.");
                }
            }
        }
    }

    private void eliminarDetallesHijos(Connection conn, String codigo) throws SQLException {
        try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM reserva_futbolito WHERE codigo_reserva = ?");
             PreparedStatement ps2 = conn.prepareStatement("DELETE FROM reserva_futbol11 WHERE codigo_reserva = ?")) {
            ps1.setString(1, codigo);
            ps1.executeUpdate();
            ps2.setString(1, codigo);
            ps2.executeUpdate();
        }
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut_cliente"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_reserva");
        String equipo = rs.getString("nombre_equipo");
        LocalDate fecha = rs.getDate("fecha_partido").toLocalDate();
        LocalTime hora = rs.getTime("hora_inicio").toLocalTime();
        TipoHorario horario = TipoHorario.valueOf(rs.getString("horario"));
        int cancha = rs.getInt("numero_cancha");
        EstadoReserva estado = EstadoReserva.valueOf(rs.getString("estado"));

        if ("FUTBOLITO".equals(tipo)) {
            int duracion = rs.getInt("duracion_minutos");
            int petos = rs.getInt("cantidad_petos");
            return new ReservaFutbolito(codigo, cliente, equipo, fecha, hora, horario, cancha, estado, duracion, petos);
        } else {
            CategoriaFutbol11 categoria = CategoriaFutbol11.valueOf(rs.getString("categoria"));
            TipoSuperficie superficie = TipoSuperficie.valueOf(rs.getString("tipo_superficie"));
            boolean arbitro = rs.getBoolean("incluye_arbitro");
            int camarines = rs.getInt("cantidad_camarines");
            return new ReservaFutbol11(codigo, cliente, equipo, fecha, hora, horario, cancha, estado,
                    categoria, superficie, arbitro, camarines);
        }
    }

    private void rollbackSilencioso(Connection conn) {
        if (conn != null) {
            try { conn.rollback(); } catch (SQLException ignored) {}
        }
    }

    private void restaurarAutoCommit(Connection conn) {
        if (conn != null) {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }
}
