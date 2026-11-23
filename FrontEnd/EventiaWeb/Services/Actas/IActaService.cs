using EventiaWeb.Models;

namespace EventiaWeb.Services.Actas;

public interface IActaService
{
    Task<List<EventoParaActaVM>> EventosParaActa();
    Task<EventoParaActaVM?> EventoParaActa(string idEvento);
    Task<List<ItemActaInventarioVM>> InventarioDeEvento(string idEvento);

    Task<(List<ActaRecepcionVM> Recepciones, List<ActaSalidaVM> Salidas)> Listar();

    Task<(ActaRecepcionVM? Recepcion, ActaSalidaVM? Salida)> Obtener(string idActa);

    Task<ActaRecepcionVM> RegistrarRecepcion(ActaRecepcionVM acta, string usuario);
    Task<ActaSalidaVM> RegistrarSalida(ActaSalidaVM acta, string usuario);
    Task FirmarComoOrganizador(string idActa, string usuario, string? observacion, string? codigoConfirmacion = null);
}
