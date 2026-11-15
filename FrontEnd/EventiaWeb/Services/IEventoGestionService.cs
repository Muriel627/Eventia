using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-09: cancelación, reprogramación y ponentes de un evento (/eventos/{id}/...).
public interface IEventoGestionService
{
    // Organizador: cancela (aprobado) o retira (pendiente) su propio evento.
    // Administrador (porAdministrador = true): aplica la regla de las 48 h en el backend.
    Task<SeguimientoVM> Cancelar(string idEvento, string usuario, bool porAdministrador, string motivo);

    Task<SeguimientoVM> Reprogramar(string idEvento, string usuario, bool porAdministrador,
                                    int idEspacio, DateOnly fecha, TimeOnly inicio, TimeOnly fin, string motivo);

    Task<List<PonenteEventoVM>> ListarPonentes(string idEvento);
    Task<PonenteEventoVM> RegistrarPonente(PonenteEventoVM ponente);
    Task<PonenteEventoVM> ActualizarPonente(PonenteEventoVM ponente);
    Task EliminarPonente(string idEvento, int idPonente);
}
