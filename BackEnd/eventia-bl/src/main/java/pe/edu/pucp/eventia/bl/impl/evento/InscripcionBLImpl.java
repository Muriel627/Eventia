package pe.edu.pucp.eventia.bl.impl.evento;

import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.InscripcionBL;
import pe.edu.pucp.eventia.dao.evento.InscripcionDAO;
import pe.edu.pucp.eventia.dao.impl.evento.InscripcionDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoInscripcion;
import pe.edu.pucp.eventia.model.evento.CatalogoEvento;
import pe.edu.pucp.eventia.model.evento.Encuesta;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.evento.InscripcionResumen;
import pe.edu.pucp.eventia.model.evento.ResultadoInscripcion;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class InscripcionBLImpl implements InscripcionBL {

    private final InscripcionDAO inscripcionDAO;

    public InscripcionBLImpl() {
        this.inscripcionDAO = new InscripcionDAOImpl();
    }

    public InscripcionBLImpl(InscripcionDAO inscripcionDAO) {
        this.inscripcionDAO = inscripcionDAO;
    }

    // =========================================================================
    // Métodos tradicionales
    // =========================================================================

    @Override
    public Inscripcion registrarInscripcion(Asistente asistente, Evento evento) throws BusinessLogicException {
        if (asistente == null || evento == null) {
            throw new BusinessLogicException("El asistente y el evento son requeridos para la inscripcion.");
        }
        if (evento.getTipoEstadoEvento() != TipoEstadoEvento.APROBADO) {
            throw new BusinessLogicException("Solo se puede inscribir a eventos aprobados.");
        }
        Inscripcion inscripcion = new Inscripcion(new Date(), asistente, evento);
        Inscripcion registrada = inscripcionDAO.save(inscripcion);
        if (registrada == null) {
            throw new BusinessLogicException("No se pudo registrar la inscripcion en la base de datos.");
        }
        return registrada;
    }

    @Override
    public boolean cancelarInscripcion(int idInscripcion) throws BusinessLogicException {
        if (idInscripcion <= 0) {
            throw new BusinessLogicException("El ID de inscripcion debe ser mayor a 0.");
        }
        boolean cancelada = inscripcionDAO.cancelar(idInscripcion);
        if (!cancelada) {
            throw new BusinessLogicException("No se pudo cancelar la inscripcion con ID: " + idInscripcion);
        }
        return true;
    }

    @Override
    public boolean marcarAsistencia(int idInscripcion) throws BusinessLogicException {
        if (idInscripcion <= 0) {
            throw new BusinessLogicException("El ID de inscripcion debe ser mayor a 0.");
        }
        boolean marcada = inscripcionDAO.marcarAsistencia(idInscripcion);
        if (!marcada) {
            throw new BusinessLogicException("No se pudo marcar la asistencia para la inscripcion: " + idInscripcion);
        }
        return true;
    }

    @Override
    public Inscripcion actualizar(Inscripcion inscripcion) throws BusinessLogicException {
        if (inscripcion == null || inscripcion.getIdInscripcion() <= 0) {
            throw new BusinessLogicException("La inscripcion a actualizar debe tener un ID valido.");
        }
        Inscripcion actualizada = inscripcionDAO.update(inscripcion);
        if (actualizada == null) {
            throw new BusinessLogicException("No se pudo actualizar la inscripcion con ID: " + inscripcion.getIdInscripcion());
        }
        return actualizada;
    }

    @Override
    public boolean eliminar(int idInscripcion) {
        if (idInscripcion <= 0) {
            return false;
        }
        return inscripcionDAO.remove(idInscripcion);
    }

    @Override
    public Inscripcion obtenerPorId(int idInscripcion) {
        if (idInscripcion <= 0) {
            return null;
        }
        return inscripcionDAO.load(idInscripcion);
    }

    @Override
    public List<Inscripcion> listarPorEvento(String idEvento) {
        if (idEvento == null || idEvento.trim().isEmpty()) {
            return List.of();
        }
        return inscripcionDAO.listarPorEvento(idEvento.trim());
    }

    @Override
    public List<Inscripcion> listarTodas() {
        return inscripcionDAO.listAll();
    }

    // =========================================================================
    // Métodos para Integrante 6 (RF-06, RF-07)
    // =========================================================================

    @Override
    public List<CatalogoEvento> listarCatalogo(String organizador, String facultad, String lugar,
                                               String tipo, String modalidad, String texto) throws BLException {
        try {
            return inscripcionDAO.listarCatalogo(organizador, facultad, lugar, tipo, modalidad, texto);
        } catch (SQLException e) {
            throw mapearErrorSQL(e);
        }
    }

    @Override
    public List<CatalogoEvento> listarEventosPanel(String estado) throws BLException {
        try {
            return inscripcionDAO.listarEventosPanel(estado == null ? null : estado.trim().toUpperCase());
        } catch (SQLException e) {
            throw mapearErrorSQL(e);
        }
    }

    @Override
    public CatalogoEvento obtenerCatalogoPorId(String idEvento) throws BLException {
        if (idEvento == null || idEvento.trim().isEmpty()) {
            throw new ValidacionException("El codigo del evento es requerido.");
        }
        try {
            CatalogoEvento ev = inscripcionDAO.obtenerCatalogoPorId(idEvento.trim());
            if (ev == null) {
                throw new NoEncontradoException("No existe un evento con el codigo " + idEvento);
            }
            return ev;
        } catch (SQLException e) {
            throw mapearErrorSQL(e);
        }
    }

    @Override
    public ResultadoInscripcion inscribir(String identificador, String idEvento) throws BLException {
        if (identificador == null || identificador.trim().isEmpty()) {
            throw new ValidacionException("El identificador del usuario es requerido para inscribirse.");
        }
        if (idEvento == null || idEvento.trim().isEmpty()) {
            throw new ValidacionException("El codigo del evento es requerido.");
        }
        try {
            return inscripcionDAO.inscribir(identificador.trim(), idEvento.trim());
        } catch (SQLException e) {
            throw mapearErrorSQL(e);
        }
    }

    @Override
    public void anular(int idInscripcion, String identificador) throws BLException {
        if (idInscripcion <= 0) {
            throw new ValidacionException("El ID de la inscripcion debe ser un numero positivo.");
        }
        if (identificador == null || identificador.isBlank()) {
            throw new ValidacionException("El parametro 'usuario' es requerido para anular una inscripcion.");
        }
        try {
            inscripcionDAO.anular(idInscripcion, identificador.trim());
        } catch (SQLException e) {
            throw mapearErrorSQL(e);
        }
    }

    @Override
    public List<InscripcionResumen> listarMisInscripciones(String identificador) throws BLException {
        if (identificador == null || identificador.trim().isEmpty()) {
            throw new ValidacionException("El identificador del usuario es requerido.");
        }
        try {
            return inscripcionDAO.listarMisInscripciones(identificador.trim());
        } catch (SQLException e) {
            throw mapearErrorSQL(e);
        }
    }

    @Override
    public List<InscripcionResumen> listarEventosAsistidos(String identificador) throws BLException {
        if (identificador == null || identificador.trim().isEmpty()) {
            throw new ValidacionException("El identificador del usuario es requerido.");
        }
        try {
            return inscripcionDAO.listarEventosAsistidos(identificador.trim());
        } catch (SQLException e) {
            throw mapearErrorSQL(e);
        }
    }

    @Override
    public int registrarEncuesta(Encuesta encuesta, String identificador) throws BLException {
        if (encuesta == null) {
            throw new ValidacionException("Los datos de la encuesta son requeridos.");
        }
        if (encuesta.getIdInscripcion() <= 0) {
            throw new ValidacionException("La inscripcion asociada es requerida.");
        }
        if (encuesta.getPuntajeContenido() < 1 || encuesta.getPuntajeContenido() > 5 ||
            encuesta.getPuntajePonentes() < 1 || encuesta.getPuntajePonentes() > 5 ||
            encuesta.getPuntajeOrganizacion() < 1 || encuesta.getPuntajeOrganizacion() > 5 ||
            encuesta.getPuntajeEspacio() < 1 || encuesta.getPuntajeEspacio() > 5) {
            throw new ValidacionException("Debes asignar al menos 1 estrella (entre 1 y 5) en cada uno de los conceptos evaluados.");
        }
        try {
            return inscripcionDAO.registrarEncuesta(encuesta, identificador != null ? identificador.trim() : null);
        } catch (SQLException e) {
            throw mapearErrorSQL(e);
        }
    }

    private BLException mapearErrorSQL(SQLException e) {
        String msg = e.getMessage();
        if (msg != null && (msg.contains("no existe") || msg.contains("No se encontró"))) {
            return new NoEncontradoException(msg);
        }
        // 1062 / 23000: clave duplicada (UNIQUE idAsistente+idEvento) cuando dos peticiones del mismo usuario compiten.
        if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
            return new ValidacionException("Ya te encuentras inscrito en este evento.");
        }
        if ("45000".equals(e.getSQLState()) || e.getErrorCode() == 1644) {
            return new ValidacionException(msg);
        }
        return new BLException("Error en la base de datos: " + msg, e);
    }
}
