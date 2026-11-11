package pe.edu.pucp.eventia.dao.impl.evento;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.evento.EventoDAO;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.usuario.Organizador;
import pe.edu.pucp.eventia.model.enums.TipoEvento;
import pe.edu.pucp.eventia.model.enums.TipoModalidad;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class EventoDAOImpl implements EventoDAO {


    // METODOS DEL BaseDAO (CRUD)


    @Override
    public Evento save(Evento evento) {
        // Version normal: abre su propia conexion (autoCommit = true)
        try (Connection conn = DBManager.getInstance().getConnection()) {
            return save(evento, conn);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Evento save(Evento evento, Connection conn) throws SQLException {
        // Version transaccional: usa la conexion del TransaccionalContext y NO la cierra.
        // Si algo falla lanza la SQLException para que el BL haga rollback.
        String sqlEvento = "{call sp_insertar_evento(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        String sqlRequisito = "{call sp_insertar_requisito_evento(?, ?)}";

        try (CallableStatement cmd = conn.prepareCall(sqlEvento)) {
            cmd.setString(1, evento.getIdEvento());
            cmd.setString(2, evento.getNombre());
            cmd.setString(3, evento.getDescripcion());
            cmd.setString(4, evento.getTipoEvento().name());
            cmd.setString(5, evento.getTipoModalidad().name());
            cmd.setString(6, evento.getTipoEstadoEvento() != null ? evento.getTipoEstadoEvento().name() : "PENDIENTE");
            cmd.setDate(7, Date.valueOf(evento.getFecha()));
            cmd.setTime(8, Time.valueOf(evento.getHoraInicio()));
            cmd.setTime(9, Time.valueOf(evento.getHoraFin()));
            cmd.setInt(10, evento.getEspacioEvento().getIdEspacio());
            cmd.setInt(11, evento.getOrganizador().getIdAsistente());
            cmd.executeUpdate();
        }

        if (evento.getRequisitos() != null && !evento.getRequisitos().isEmpty()) {
            try (CallableStatement cmdReq = conn.prepareCall(sqlRequisito)) {
                for (String requisito : evento.getRequisitos()) {
                    cmdReq.setString(1, evento.getIdEvento());
                    cmdReq.setString(2, requisito);
                    cmdReq.executeUpdate();
                }
            }
        }
        return evento;
    }

    @Override
    public boolean cambiarEstado(String idEvento, TipoEstadoEvento estado, Connection conn) throws SQLException {
        try (CallableStatement cmd = conn.prepareCall("{call sp_actualizar_estado_evento(?, ?)}")) {
            cmd.setString(1, idEvento);
            cmd.setString(2, estado.name());
            return cmd.executeUpdate() > 0;
        }
    }

    @Override
    public Evento update(Evento evento) {
        String sqlEvento = "{call sp_modificar_evento(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        String sqlEliminarReq = "{call sp_eliminar_requisitos_por_evento(?)}";
        String sqlInsertarReq = "{call sp_insertar_requisito_evento(?, ?)}";

        try (Connection conn = DBManager.getInstance().getConnection()) {

            try (CallableStatement cmd = conn.prepareCall(sqlEvento)) {
                cmd.setString(1, evento.getIdEvento());
                cmd.setString(2, evento.getNombre());
                cmd.setString(3, evento.getDescripcion());
                cmd.setString(4, evento.getTipoEvento().name());
                cmd.setString(5, evento.getTipoModalidad().name());
                cmd.setString(6, evento.getTipoEstadoEvento().name());
                cmd.setDate(7, Date.valueOf(evento.getFecha()));
                cmd.setTime(8, Time.valueOf(evento.getHoraInicio()));
                cmd.setTime(9, Time.valueOf(evento.getHoraFin()));
                cmd.setInt(10, evento.getEspacioEvento().getIdEspacio());
                cmd.setInt(11, evento.getOrganizador().getIdAsistente());

                cmd.executeUpdate();
            }

            // Actualizar Requisitos
            try (CallableStatement cmdDel = conn.prepareCall(sqlEliminarReq)) {
                cmdDel.setString(1, evento.getIdEvento());
                cmdDel.executeUpdate();
            }

            if (evento.getRequisitos() != null && !evento.getRequisitos().isEmpty()) {
                try (CallableStatement cmdIns = conn.prepareCall(sqlInsertarReq)) {
                    for (String requisito : evento.getRequisitos()) {
                        cmdIns.setString(1, evento.getIdEvento());
                        cmdIns.setString(2, requisito);
                        cmdIns.executeUpdate();
                    }
                }
            }
            return evento;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean remove(String idEvento) {

        String sql = "{call sp_eliminar_evento(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cmd = conn.prepareCall(sql)) {
            cmd.setString(1, idEvento);
            return cmd.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Evento load(String idEvento) {
        String sql = "{call sp_obtener_evento_por_id(?)}";
        Evento evento = null;
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cmd = conn.prepareCall(sql)) {

            cmd.setString(1, idEvento);
            try (ResultSet rs = cmd.executeQuery()) {
                if (rs.next()) {
                    evento = mapearEvento(rs);
                }
            }
            // Cargar requisitos si se encontro el evento
            if (evento != null) {
                evento.setRequisitos(listarRequisitos(conn, evento.getIdEvento()));
            }
            return evento;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Evento> listAll() {
        String sql = "{call sp_listar_eventos()}";
        List<Evento> lista = new ArrayList<>();
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cmd = conn.prepareCall(sql);
             ResultSet rs = cmd.executeQuery()) {

            while (rs.next()) {
                Evento evento = mapearEvento(rs);
                evento.setRequisitos(listarRequisitos(conn, evento.getIdEvento()));
                lista.add(evento);
            }
            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }


    @Override
    public List<Evento> listByEstado(TipoEstadoEvento estado) {
        String sql = "{call sp_listar_eventos_por_estado(?)}";
        List<Evento> lista = new ArrayList<>();
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cmd = conn.prepareCall(sql)) {

            cmd.setString(1, estado.name());
            try (ResultSet rs = cmd.executeQuery()) {
                while (rs.next()) {
                    Evento evento = mapearEvento(rs);
                    evento.setRequisitos(listarRequisitos(conn, evento.getIdEvento()));
                    lista.add(evento);
                }
            }
            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Cambio de estado simple, sin reglas. Para cancelar con las reglas de negocio
     * (dueño, 48 h, inscripciones, aprobaciones) usar SolicitudDAO.cancelar.
     */
    @Override
    public boolean cancelar(String idEvento) {
        String sql = "{call sp_actualizar_estado_evento(?, 'CANCELADO')}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cmd = conn.prepareCall(sql)) {
            cmd.setString(1, idEvento);
            return cmd.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cambio de horario simple, sin reglas. Para reprogramar con las reglas de negocio
     * (dueño, espacio, mantenimiento, reinicio de aprobaciones) usar SolicitudDAO.reprogramar.
     */
    @Override
    public boolean reprogramar(String idEvento, LocalDate nuevaFecha, LocalTime nuevaHoraInicio, LocalTime nuevaHoraFin) {
        String sql = "{call sp_cambiar_horario_evento(?, ?, ?, ?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cmd = conn.prepareCall(sql)) {

            cmd.setString(1, idEvento);
            cmd.setDate(2, Date.valueOf(nuevaFecha));
            cmd.setTime(3, Time.valueOf(nuevaHoraInicio));
            cmd.setTime(4, Time.valueOf(nuevaHoraFin));

            return cmd.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // metodos privados

    private Evento mapearEvento(ResultSet rs) throws SQLException {
        // Inicializamos solo con el ID referencial
        Espacio espacio = new Espacio();
        espacio.setIdEspacio(rs.getInt("idEspacio"));

        Organizador organizador = new Organizador();
        organizador.setIdAsistente(rs.getInt("idOrganizador"));

        Evento evento = new Evento(
                rs.getString("idEvento"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                TipoEvento.valueOf(rs.getString("tipoEvento")),
                TipoModalidad.valueOf(rs.getString("tipoModalidad")),
                rs.getDate("fecha").toLocalDate(),
                rs.getTime("horaInicio").toLocalTime(),
                rs.getTime("horaFin").toLocalTime(),
                rs.getInt("cantidadInscritos"),
                new ArrayList<>(), // Se llena luego
                espacio,
                organizador
        );

        evento.setTipoEstadoEvento(TipoEstadoEvento.valueOf(rs.getString("tipoEstadoEvento")));
        return evento;
    }

    private List<String> listarRequisitos(Connection conn, String idEvento) throws SQLException {
        String sql = "{call sp_listar_requisitos_por_evento(?)}";
        List<String> reqs = new ArrayList<>();
        try (CallableStatement cmd = conn.prepareCall(sql)) {
            cmd.setString(1, idEvento);
            try (ResultSet rs = cmd.executeQuery()) {
                while (rs.next()) {
                    reqs.add(rs.getString("descripcion"));
                }
            }
        }
        return reqs;
    }
}