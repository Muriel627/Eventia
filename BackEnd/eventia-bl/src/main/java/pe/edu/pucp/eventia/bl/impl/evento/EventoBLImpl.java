package pe.edu.pucp.eventia.bl.impl.evento;

import pe.edu.pucp.eventia.service.TransaccionalContext;

import pe.edu.pucp.eventia.bl.evento.EventoBL;
import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.dao.evento.EventoDAO;
import pe.edu.pucp.eventia.dao.impl.evento.EventoDAOImpl;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class EventoBLImpl implements EventoBL {

    // Conexioooon con la capa de persistencia
    private final EventoDAO eventoDAO;

    public EventoBLImpl() {
        this.eventoDAO = new EventoDAOImpl();
    }

    @Override
    public void registrarEvento(Evento evento) throws BusinessLogicException {
        validarEvento(evento);

        // El organizador debe tener el visto bueno
        if (evento.getOrganizador() != null && !evento.getOrganizador().isTieneOportunidad()) {
            throw new BusinessLogicException("El organizador está penalizado y no tiene oportunidad de reservar.");
        }

        evento.setTipoEstadoEvento(TipoEstadoEvento.PENDIENTE);

        TransaccionalContext tx = new TransaccionalContext();
        try {
            tx.iniciarTransaccion();
            eventoDAO.save(evento, tx.getConexion());   // EVENTO + REQUISITO_EVENTO
            // aqui irian las demas escrituras del mismo flujo (aprobaciones, auditoria...)
            tx.confirmarTransaccion();                  // commit: se guarda todo
        } catch (Exception e) {
            tx.deshacerTransaccion();                   // rollback: no se guarda nada
            throw new BusinessLogicException("No se pudo registrar el evento: " + e.getMessage(), e);
        } finally {
            tx.cerrarConexion();
        }
    }

    @Override
    public void actualizarEvento(Evento evento) throws BusinessLogicException {
        validarEvento(evento);
        Evento actualizado = eventoDAO.update(evento);
        if (actualizado == null) {
            throw new BusinessLogicException("Error al actualizar el evento en la base de datos.");
        }
    }

    @Override
    public void eliminarEvento(String idEvento) throws BusinessLogicException {
        if (idEvento == null || idEvento.trim().isEmpty()) {
            throw new BusinessLogicException("El ID del evento no puede ser nulo.");
        }
        if (!eventoDAO.remove(idEvento)) {
            throw new BusinessLogicException("No se pudo dar de baja el evento.");
        }
    }

    @Override
    public Evento obtenerEventoPorId(String idEvento) throws BusinessLogicException {
        if (idEvento == null || idEvento.trim().isEmpty()) {
            throw new BusinessLogicException("El ID del evento es obligatorio.");
        }
        Evento evento = eventoDAO.load(idEvento);
        if (evento == null) {
            throw new BusinessLogicException("No se encontró ningún evento con el ID: " + idEvento);
        }
        return evento;
    }

    @Override
    public List<Evento> listarEventos() throws BusinessLogicException {
        return eventoDAO.listAll();
    }

    @Override
    public List<Evento> listarEventosPorEstado(TipoEstadoEvento estado) throws BusinessLogicException {
        if (estado == null) {
            throw new BusinessLogicException("Debe especificar un estado válido para filtrar.");
        }
        return eventoDAO.listByEstado(estado);
    }

    // REGLASSSSS MASS

    @Override
    public void cancelarEvento(String idEvento) throws BusinessLogicException {
        Evento evento = obtenerEventoPorId(idEvento);

        // REGLA ESTRICTA DE LAS 48 HORAS
        LocalDateTime fechaHoraInicioEvento = LocalDateTime.of(evento.getFecha(), evento.getHoraInicio());
        long horasRestantes = ChronoUnit.HOURS.between(LocalDateTime.now(), fechaHoraInicioEvento);

        if (horasRestantes < 48) {
            throw new BusinessLogicException("Prohibido: No se puede cancelar un evento con menos de 48 horas de anticipación.");
        }

        if (!eventoDAO.cancelar(idEvento)) {
            throw new BusinessLogicException("Error al intentar cancelar el evento en la base de datos.");
        }
    }

    @Override
    public void reprogramarEvento(String idEvento, LocalDate nuevaFecha, LocalTime nuevoInicio, LocalTime nuevoFin) throws BusinessLogicException {
        if (nuevaFecha == null || nuevoInicio == null || nuevoFin == null) {
            throw new BusinessLogicException("Las nuevas fechas y horas son obligatorias.");
        }
        if (nuevoInicio.isAfter(nuevoFin)) {
            throw new BusinessLogicException("La nueva hora de inicio no puede ser posterior a la hora de fin.");
        }

        if (!eventoDAO.reprogramar(idEvento, nuevaFecha, nuevoInicio, nuevoFin)) {
            throw new BusinessLogicException("Error al reprogramar el evento en la base de datos.");
        }
    }

    @Override
    public Evento resolverConflicto(Evento ev1, Evento ev2) throws BusinessLogicException {
        if (ev1 == null || ev2 == null) {
            throw new BusinessLogicException("Se requieren dos eventos para resolver un conflicto.");
        }

        // Desempate por Jerarquía
        int prioridad1 = ev1.getOrganizador().getCategoriaUsuario().getNivelPrioridad();
        int prioridad2 = ev2.getOrganizador().getCategoriaUsuario().getNivelPrioridad();

        if (prioridad1 < prioridad2) return ev1;
        if (prioridad2 < prioridad1) return ev2;

        // Desempate por Rating
        double rating1 = ev1.getOrganizador().getRating();
        double rating2 = ev2.getOrganizador().getRating();

        if (rating1 > rating2) return ev1;
        if (rating2 > rating1) return ev2;

        // Desempate por Timestamp (El que solicitó} primero gana)
        // Asumiendo que el ID se genera de forma secuencial
        if (ev1.getIdEvento().compareTo(ev2.getIdEvento()) < 0) {
            return ev1;
        }
        return ev2;
    }

    // AUXILIARES XD

    private void validarEvento(Evento evento) throws BusinessLogicException {
        if (evento == null) {
            throw new BusinessLogicException("El evento no puede ser nulo.");
        }
        if (evento.getNombre() == null || evento.getNombre().trim().isEmpty()) {
            throw new BusinessLogicException("El nombre del evento es obligatorio.");
        }
        if (evento.getFecha() == null || evento.getHoraInicio() == null || evento.getHoraFin() == null) {
            throw new BusinessLogicException("La fecha y horas del evento son obligatorias.");
        }
        if (evento.getHoraInicio().isAfter(evento.getHoraFin())) {
            throw new BusinessLogicException("La hora de inicio no puede ser posterior a la hora de fin.");
        }
        if (evento.getEspacioEvento() == null) {
            throw new BusinessLogicException("El evento debe tener un espacio asignado.");
        }
        if (evento.getOrganizador() == null) {
            throw new BusinessLogicException("El evento debe tener un organizador asignado.");
        }
    }
}
