using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-05: solicitud de reserva (/solicitudes). La consulta de conflictos usa
// el contrato C1 de I2 (/espacios/{id}/conflictos y /horario-sugerido).
public interface ISolicitudService
{
    Task<List<EspacioReservableVM>> ListarEspacios(DateOnly fecha);
    Task<RevisionConflictosVM> RevisarConflictos(int idEspacio, DateOnly fecha, TimeOnly inicio, TimeOnly fin, string? excluir = null);
    Task<TimeOnly?> HorarioSugerido(int idEspacio, DateOnly fecha, TimeOnly inicio, TimeOnly fin);

    Task<ResultadoSolicitudVM> Registrar(SolicitudFormulario formulario, string organizador);
    Task<ResultadoSolicitudVM> Actualizar(string idEvento, SolicitudFormulario formulario, string organizador);

    Task<List<SolicitudResumenVM>> ListarMias(string organizador);
    Task<SeguimientoVM?> Seguimiento(string idEvento);
}
