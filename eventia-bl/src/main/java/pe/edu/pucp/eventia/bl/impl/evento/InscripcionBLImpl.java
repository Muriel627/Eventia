package pe.edu.pucp.eventia.bl.impl.evento;

import pe.edu.pucp.eventia.dao.evento.InscripcionDAO;
import pe.edu.pucp.eventia.dao.impl.evento.InscripcionDAOImpl;
import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoInscripcion;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.bl.evento.InscripcionBL;

import java.time.LocalDateTime;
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

    @Override
    public Inscripcion registrarInscripcion(Asistente asistente, Evento evento) throws BusinessLogicException {
        if (asistente == null || evento == null) {
            throw new BusinessLogicException("El asistente y el evento son obligatorios para registrar una inscripción.");
        }

        // Regla 0 (RF-05): solo se puede inscribir en eventos APROBADOS
        if (evento.getTipoEstadoEvento() != TipoEstadoEvento.APROBADO) {
            throw new BusinessLogicException("El evento no esta aprobado (estado " + evento.getTipoEstadoEvento()
                    + "): todavia no acepta inscripciones.");
        }

        // Regla 1: no permitir inscripciones duplicadas (mismo asistente, evento activo)
        List<Inscripcion> inscripcionesDelEvento = inscripcionDAO.listarPorEvento(evento.getIdEvento());
        boolean yaInscrito = inscripcionesDelEvento.stream().anyMatch(i ->
                i.getAsistente().getIdAsistente() == asistente.getIdAsistente()
                        && i.getEstadoInscripcion() != TipoEstadoInscripcion.CANCELADA);
        if (yaInscrito) {
            throw new BusinessLogicException("El asistente ya se encuentra inscrito en este evento.");
        }

        // Regla 2: respetar el aforo máximo del evento (requiere Evento con Espacio cargado)
        // Se cuentan las inscripciones CONFIRMADAS guardadas en la BD (no el contador en memoria)
        long confirmadas = inscripcionesDelEvento.stream()
                .filter(i -> i.getEstadoInscripcion() == TipoEstadoInscripcion.CONFIRMADA).count();
        int aforo = evento.getEspacioEvento() != null ? evento.getEspacioEvento().getCapacidadMaxima() : 0;
        if (aforo > 0 && confirmadas >= aforo) {
            throw new BusinessLogicException("El evento ha alcanzado su aforo máximo, no hay cupos disponibles.");
        }

        Inscripcion nuevaInscripcion = new Inscripcion(new Date(), asistente, evento);
        nuevaInscripcion.setEstadoInscripcion(TipoEstadoInscripcion.CONFIRMADA);
        return inscripcionDAO.save(nuevaInscripcion);
    }

    @Override
    public boolean cancelarInscripcion(int idInscripcion) throws BusinessLogicException {
        Inscripcion inscripcion = inscripcionDAO.load(idInscripcion);
        if (inscripcion == null) {
            throw new BusinessLogicException("No existe una inscripción con id " + idInscripcion);
        }
        if (inscripcion.getEstadoInscripcion() == TipoEstadoInscripcion.CANCELADA) {
            throw new BusinessLogicException("La inscripción ya se encuentra cancelada.");
        }
        // REGLA DE NEGOCIO: Bloqueo de cancelación a menos de 24 hrs
        if (inscripcion.getEvento() != null) {
            LocalDateTime fechaHoraEvento = LocalDateTime.of(
                    inscripcion.getEvento().getFecha(),
                    inscripcion.getEvento().getHoraInicio()
            );

            // Calculamos cuál es la fecha y hora límite para cancelar
            LocalDateTime limiteCancelacion = fechaHoraEvento.minusHours(24);

            // Si el momento actual ya superó ese límite, bloqueamos
            if (LocalDateTime.now().isAfter(limiteCancelacion)) {
                throw new BusinessLogicException("No se puede cancelar: Faltan menos de 24 horas para el inicio del evento.");
            }
        }

        return inscripcionDAO.cancelar(idInscripcion);

    }

    @Override
    public boolean marcarAsistencia(int idInscripcion) throws BusinessLogicException {
        Inscripcion inscripcion = inscripcionDAO.load(idInscripcion);
        if (inscripcion == null) {
            throw new BusinessLogicException("No existe una inscripción con id " + idInscripcion);
        }
        if (inscripcion.getEstadoInscripcion() == TipoEstadoInscripcion.CANCELADA) {
            throw new BusinessLogicException("No se puede marcar asistencia de una inscripción cancelada.");
        }
        // (Opcional) Actualizar el modelo en memoria antes de persistir
        inscripcion.registrarAsistenciaEfectiva();

        return inscripcionDAO.marcarAsistencia(idInscripcion);
    }

    @Override
    public Inscripcion actualizar(Inscripcion inscripcion) throws BusinessLogicException {
        if (inscripcion == null || inscripcion.getIdInscripcion() <= 0) {
            throw new BusinessLogicException("La inscripción a actualizar no es válida.");
        }
        return inscripcionDAO.update(inscripcion);
    }

    @Override
    public boolean eliminar(int idInscripcion) {
        return inscripcionDAO.remove(idInscripcion);
    }

    @Override
    public Inscripcion obtenerPorId(int idInscripcion) {
        return inscripcionDAO.load(idInscripcion);
    }

    @Override
    public List<Inscripcion> listarPorEvento(String idEvento) {
        return inscripcionDAO.listarPorEvento(idEvento);
    }

    @Override
    public List<Inscripcion> listarTodas() {
        return inscripcionDAO.listAll();
    }
}