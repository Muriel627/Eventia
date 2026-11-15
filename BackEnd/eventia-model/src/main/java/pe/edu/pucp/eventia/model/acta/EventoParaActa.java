package pe.edu.pucp.eventia.model.acta;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Evento aprobado con el estado de sus actas (vista vw_evento_acta).
 * idOficina es la oficina duena del espacio: solo su administrador
 * puede registrar las actas de ese evento.
 */
public record EventoParaActa(
        String idEvento,
        String nombre,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        String estado,
        int idEspacio,
        String espacio,
        String ubicacion,
        int idOficina,
        String oficina,
        int idOrganizador,
        String organizador,
        int inscritos,
        String idActaRecepcion,
        boolean recepcionFirmadaOrganizador,
        String idActaSalida) {

    public boolean tieneRecepcion() {
        return idActaRecepcion != null;
    }

    public boolean tieneSalida() {
        return idActaSalida != null;
    }
}
