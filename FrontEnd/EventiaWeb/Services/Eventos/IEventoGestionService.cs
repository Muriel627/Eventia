using EventiaWeb.Models;

namespace EventiaWeb.Services.Eventos;

public interface IEventoGestionService
{
    Task<SeguimientoVM> Cancelar(string idEvento, string usuario, bool porAdministrador, string motivo);

    Task<SeguimientoVM> Reprogramar(string idEvento, string usuario, bool porAdministrador,
                                    int idEspacio, DateOnly fecha, TimeOnly inicio, TimeOnly fin, string motivo);

    Task<List<PonenteEventoVM>> ListarPonentes(string idEvento);
    Task<PonenteEventoVM> RegistrarPonente(PonenteEventoVM ponente);
    Task<PonenteEventoVM> ActualizarPonente(PonenteEventoVM ponente);
    Task EliminarPonente(string idEvento, int idPonente);
}
