package pe.edu.pucp.eventia.dao.impl.acta;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.acta.GestionActaDAO;
import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.model.acta.EventoParaActa;
import pe.edu.pucp.eventia.model.acta.FirmaActa;
import pe.edu.pucp.eventia.model.acta.ItemActa;
import pe.edu.pucp.eventia.model.acta.NuevaActa;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class GestionActaDAOImpl implements GestionActaDAO {

    @Override
    public List<EventoParaActa> listarEventosParaActa() throws SQLException {
        List<EventoParaActa> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_listar_eventos_para_acta()}");
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapEvento(rs));
            }
        }
        return lista;
    }

    @Override
    public EventoParaActa obtenerEventoParaActa(String idEvento) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_obtener_evento_para_acta(?)}")) {
            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? mapEvento(rs) : null;
            }
        }
    }

    @Override
    public List<ItemActa> listarInventarioDeEvento(String idEvento) throws SQLException {
        List<ItemActa> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_listar_inventario_de_evento(?)}")) {
            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    int cantidad = rs.getInt("cantidad");
                    lista.add(new ItemActa(rs.getInt("idArticulo"), rs.getString("nombreArticulo"),
                            cantidad, cantidad, "DISPONIBLE", null));
                }
            }
        }
        return lista;
    }

    @Override
    public List<ActaResumen> listarActas() throws SQLException {
        List<ActaResumen> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_listar_actas()}");
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapActa(rs));
            }
        }
        return lista;
    }

    @Override
    public ActaResumen obtenerActa(String idActa) throws SQLException {
        try (Connection con = conectar()) {
            ActaResumen acta;
            try (CallableStatement cs = con.prepareCall("{call sp_obtener_acta(?)}")) {
                cs.setString(1, idActa);
                try (ResultSet rs = cs.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    acta = mapActa(rs);
                }
            }
            List<ItemActa> items = new ArrayList<>();
            try (CallableStatement cs = con.prepareCall("{call sp_listar_items_acta(?)}")) {
                cs.setString(1, idActa);
                try (ResultSet rs = cs.executeQuery()) {
                    while (rs.next()) {
                        int idArticulo = rs.getInt("idArticulo");
                        items.add(new ItemActa(rs.wasNull() ? null : idArticulo, rs.getString("nombreArticulo"),
                                rs.getInt("cantidadEsperada"), rs.getInt("cantidadVerificada"),
                                rs.getString("estado"), rs.getString("observacion")));
                    }
                }
            }
            return acta.conItems(items);
        }
    }

    @Override
    public void registrar(String idActa, String tipoActa, NuevaActa datos,
                          int idAdministrador, String nombreAdministrador, String codigoFirma) throws SQLException {
        try (Connection con = conectar()) {
            con.setAutoCommit(false);
            try {
                if ("RECEPCION".equals(tipoActa)) {
                    try (CallableStatement cs = con.prepareCall("{call sp_insertar_acta_recepcion(?, ?, ?, ?, ?, ?, ?)}")) {
                        cs.setString(1, idActa);
                        cs.setString(2, datos.idEvento());
                        cs.setString(3, datos.estadoEspacio());
                        cs.setString(4, texto(datos.observaciones()));
                        cs.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
                        cs.setBoolean(6, datos.mobiliarioCompleto());
                        setTextoONull(cs, 7, datos.observacionesEntrega());
                        cs.execute();
                    }
                } else {
                    // sp_insertar_acta_salida ademas actualiza ORGANIZADOR.tieneOportunidad (visto bueno).
                    try (CallableStatement cs = con.prepareCall("{call sp_insertar_acta_salida(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
                        cs.setString(1, idActa);
                        cs.setString(2, datos.idEvento());
                        cs.setString(3, datos.estadoEspacio());
                        cs.setString(4, texto(datos.observaciones()));
                        cs.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
                        cs.setString(6, texto(datos.estadoEquipamientoFinal()));
                        cs.setBoolean(7, datos.huboDanios());
                        setTextoONull(cs, 8, datos.huboDanios() ? datos.detalleDanios() : null);
                        cs.setInt(9, datos.puntaje());
                        cs.setBoolean(10, datos.vistado());
                        cs.execute();
                    }
                }

                // Si ya existia un borrador (lo crea el sistema), se reemplaza su conteo por el definitivo.
                try (java.sql.PreparedStatement ps = con.prepareStatement("DELETE FROM ACTA_ITEM WHERE idActa = ?")) {
                    ps.setString(1, idActa);
                    ps.executeUpdate();
                }

                try (CallableStatement cs = con.prepareCall("{call sp_insertar_item_acta(?, ?, ?, ?, ?, ?, ?)}")) {
                    for (ItemActa item : datos.items()) {
                        cs.setString(1, idActa);
                        if (item.idArticulo() == null) {
                            cs.setNull(2, Types.INTEGER);
                        } else {
                            cs.setInt(2, item.idArticulo());
                        }
                        cs.setString(3, item.nombreArticulo());
                        cs.setInt(4, item.cantidadEsperada());
                        cs.setInt(5, item.cantidadVerificada());
                        cs.setString(6, item.estado());
                        setTextoONull(cs, 7, item.observacion());
                        cs.addBatch();
                    }
                    cs.executeBatch();
                }

                // Lo faltante o danado en la devolucion sale del inventario del espacio y se avisa a la Autoridad.
                if (!"RECEPCION".equals(tipoActa)) {
                    try (CallableStatement cs = con.prepareCall("{call sp_aplicar_salida_a_inventario(?)}")) {
                        cs.setString(1, idActa);
                        cs.execute();
                    }
                }

                firmar(con, idActa, "ADMINISTRADOR", idAdministrador, nombreAdministrador,
                        "Administrador del espacio", codigoFirma, null);
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    @Override
    public void generarBorradores(String idEvento) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_generar_borradores_actas(?)}")) {
            if (idEvento == null) {
                cs.setNull(1, Types.VARCHAR);
            } else {
                cs.setString(1, idEvento);
            }
            cs.execute();
        }
    }

    @Override
    public void firmar(String idActa, String rol, int idFirmante, String nombreFirmante, String cargo,
                       String codigoVerificacion, String observacion) throws SQLException {
        try (Connection con = conectar()) {
            firmar(con, idActa, rol, idFirmante, nombreFirmante, cargo, codigoVerificacion, observacion);
        }
    }

    private static void firmar(Connection con, String idActa, String rol, int idFirmante, String nombreFirmante,
                               String cargo, String codigoVerificacion, String observacion) throws SQLException {
        try (CallableStatement cs = con.prepareCall("{call sp_firmar_acta(?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setString(1, idActa);
            cs.setString(2, rol);
            cs.setInt(3, idFirmante);
            cs.setString(4, nombreFirmante);
            cs.setString(5, cargo);
            cs.setString(6, codigoVerificacion);
            setTextoONull(cs, 7, observacion);
            cs.execute();
        }
    }

    // ------------------------------------------------------------------
    // Mapeo de filas
    // ------------------------------------------------------------------
    private static EventoParaActa mapEvento(ResultSet rs) throws SQLException {
        return new EventoParaActa(
                rs.getString("idEvento"),
                rs.getString("nombre"),
                fecha(rs.getDate("fecha")),
                hora(rs.getTime("horaInicio")),
                hora(rs.getTime("horaFin")),
                rs.getString("estado"),
                rs.getInt("idEspacio"),
                rs.getString("espacio"),
                rs.getString("ubicacion"),
                rs.getInt("idOficina"),
                rs.getString("oficina"),
                rs.getInt("idOrganizador"),
                rs.getString("organizador"),
                rs.getInt("inscritos"),
                rs.getString("idActaRecepcion"),
                rs.getBoolean("recepcionFirmadaOrganizador"),
                rs.getString("idActaSalida"));
    }

    private static ActaResumen mapActa(ResultSet rs) throws SQLException {
        int adminId = rs.getInt("adminId");
        Integer idAdministrador = rs.wasNull() ? null : adminId;
        FirmaActa firmaAdmin = rs.getString("adminFirmante") == null ? null
                : new FirmaActa(rs.getString("adminFirmante"), rs.getString("adminCargo"),
                        fechaHora(rs.getTimestamp("adminFecha")), rs.getString("adminCodigo"), null);
        FirmaActa firmaOrg = rs.getString("orgFirmante") == null ? null
                : new FirmaActa(rs.getString("orgFirmante"), rs.getString("orgCargo"),
                        fechaHora(rs.getTimestamp("orgFecha")), rs.getString("orgCodigo"), rs.getString("orgObservacion"));
        return new ActaResumen(
                rs.getString("idActa"),
                rs.getString("tipoActa"),
                rs.getString("idEvento"),
                rs.getString("evento"),
                fecha(rs.getDate("fechaEvento")),
                hora(rs.getTime("horaInicio")),
                hora(rs.getTime("horaFin")),
                rs.getString("espacio"),
                rs.getString("ubicacion"),
                rs.getInt("idOficina"),
                rs.getInt("idOrganizador"),
                rs.getString("organizador"),
                rs.getString("estadoEspacio"),
                rs.getString("observaciones"),
                fechaHora(rs.getTimestamp("fechaHoraRegistro")),
                rs.getBoolean("mobiliarioCompleto"),
                rs.getString("observacionesEntrega"),
                rs.getString("estadoEquipamientoFinal"),
                rs.getBoolean("huboDanios"),
                rs.getString("detalleDanios"),
                rs.getInt("puntaje"),
                rs.getBoolean("vistado"),
                idAdministrador,
                firmaAdmin,
                firmaOrg,
                List.of());
    }

    private static java.time.LocalDate fecha(Date d) {
        return d == null ? null : d.toLocalDate();
    }

    private static java.time.LocalTime hora(Time t) {
        return t == null ? null : t.toLocalTime();
    }

    private static java.time.LocalDateTime fechaHora(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private static void setTextoONull(CallableStatement cs, int indice, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            cs.setNull(indice, Types.VARCHAR);
        } else {
            cs.setString(indice, valor.trim());
        }
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y los datos de db.properties.");
        }
        return con;
    }
}
