package pe.edu.pucp.eventia.bl.impl.auditoria;

import pe.edu.pucp.eventia.bl.auditoria.AuditoriaBL;
import pe.edu.pucp.eventia.dao.auditoria.RegistroAuditoriaDAO;
import pe.edu.pucp.eventia.dao.impl.auditoria.RegistroAuditoriaDAOImpl;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class AuditoriaBLImpl implements AuditoriaBL {

    private final RegistroAuditoriaDAO auditoriaDAO;

    public AuditoriaBLImpl() {
        this.auditoriaDAO = new RegistroAuditoriaDAOImpl();
    }

    public AuditoriaBLImpl(RegistroAuditoriaDAO auditoriaDAO) {
        this.auditoriaDAO = auditoriaDAO;
    }

    @Override
    public RegistroAuditoria registrarAuditoria(RegistroAuditoria auditoria) {
        if (auditoria == null) return null;
        if (auditoria.getFechaHora() == null) {
            auditoria.setFechaHora(LocalDateTime.now());
        }
        return auditoriaDAO.save(auditoria);
    }

    @Override
    public RegistroAuditoria registrarAccion(Usuario usuario, String accion, String entidad, int idEntidad,
                                             String estadoAnterior, String estadoNuevo, String motivo) {
        RegistroAuditoria aud = new RegistroAuditoria(0, usuario, accion, entidad, idEntidad,
                estadoAnterior, estadoNuevo, motivo, LocalDateTime.now());
        return registrarAuditoria(aud);
    }

    @Override
    public RegistroAuditoria registrarAccionDeAsistente(int idAsistente, String accion, String entidad, int idEntidad,
                                                        String estadoAnterior, String estadoNuevo, String motivo) {
        int idUsuario = idAsistente > 0 ? auditoriaDAO.idUsuarioDeAsistente(idAsistente) : AuditoriaBL.USUARIO_SISTEMA;
        return registrarAccion(idUsuario, accion, entidad, idEntidad, estadoAnterior, estadoNuevo, motivo);
    }

    @Override
    public RegistroAuditoria registrarAccionDeIdentificador(String identificador, String accion, String entidad,
                                                            int idEntidad, String estadoAnterior, String estadoNuevo,
                                                            String motivo) {
        int idUsuario = auditoriaDAO.idUsuarioDeIdentificador(identificador);
        return registrarAccion(idUsuario, accion, entidad, idEntidad, estadoAnterior, estadoNuevo, motivo);
    }

    @Override
    public void registrarAccionDeEvento(String identificador, String accion, String idEvento,
                                        String estadoAnterior, String estadoNuevo, String motivo) {
        try {
            int numero = 0;
            try {
                numero = Integer.parseInt(idEvento == null ? "" : idEvento.replaceAll("\\D", ""));
            } catch (NumberFormatException ignorada) {
                // sin numero: se guarda con id 0
            }
            if (registrarAccionDeIdentificador(identificador, accion, "EVENTO", numero,
                    estadoAnterior, estadoNuevo, motivo) == null) {
                System.err.println("No se pudo guardar la auditoria " + accion + " del evento " + idEvento);
            }
        } catch (RuntimeException ex) {
            System.err.println("Error al auditar " + accion + " del evento " + idEvento + ": " + ex.getMessage());
        }
    }

    @Override
    public RegistroAuditoria registrarAccion(int idUsuario, String accion, String entidad, int idEntidad,
                                             String estadoAnterior, String estadoNuevo, String motivo) {
        return registrarAuditoria(crear(idUsuario, accion, entidad, idEntidad, estadoAnterior, estadoNuevo, motivo));
    }

    @Override
    public RegistroAuditoria registrarAccion(int idUsuario, String accion, String entidad, int idEntidad,
                                             String estadoAnterior, String estadoNuevo, String motivo,
                                             Connection conn) throws SQLException {
        return auditoriaDAO.save(crear(idUsuario, accion, entidad, idEntidad, estadoAnterior, estadoNuevo, motivo), conn);
    }

    @Override
    public List<RegistroAuditoria> listarAuditorias() {
        return auditoriaDAO.listarAuditorias();
    }

    @Override
    public List<RegistroAuditoria> listarConFiltros(String texto, String accion, LocalDateTime desde, LocalDateTime hasta) {
        return auditoriaDAO.listarConFiltros(texto, accion, desde, hasta);
    }

    @Override
    public List<RegistroAuditoria> listarConFiltros(String texto, String accion, LocalDateTime desde,
                                                    LocalDateTime hasta, int limite) {
        return auditoriaDAO.listarConFiltros(texto, accion, desde, hasta, limite);
    }

    @Override
    public pe.edu.pucp.eventia.model.auditoria.VerificacionAuditoria verificarIntegridad() {
        return auditoriaDAO.verificarCadena();
    }

    @Override
    public RegistroAuditoria obtenerPorId(int idRegistro) {
        return auditoriaDAO.load(idRegistro);
    }

    private RegistroAuditoria crear(int idUsuario, String accion, String entidad, int idEntidad,
                                    String estadoAnterior, String estadoNuevo, String motivo) {
        RegistroAuditoria aud = new RegistroAuditoria();
        aud.setIdUsuario(idUsuario);
        aud.setAccionRealizada(accion);
        aud.setEntidadAfectada(entidad);
        aud.setIdEntidadAfectada(idEntidad);
        aud.setEstadoAnterior(estadoAnterior);
        aud.setEstadoNuevo(estadoNuevo);
        aud.setMotivo(motivo);
        aud.setFechaHora(LocalDateTime.now());
        return aud;
    }
}

