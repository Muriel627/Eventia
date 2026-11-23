using EventiaWeb.Models;

namespace EventiaWeb.Services.Solicitudes;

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
