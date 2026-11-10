using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-11: actas de entrega y devolución (/actas).
public interface IActaService
{
    Task<List<EventoParaActaVM>> EventosParaActa();
    Task<EventoParaActaVM?> EventoParaActa(string idEvento);
    Task<List<ItemActaInventarioVM>> InventarioDeEvento(string idEvento);

    /// Todas las actas, separadas por tipo.
    Task<(List<ActaRecepcionVM> Recepciones, List<ActaSalidaVM> Salidas)> Listar();

    /// Un acta por su código: solo uno de los dos resultados viene lleno.
    Task<(ActaRecepcionVM? Recepcion, ActaSalidaVM? Salida)> Obtener(string idActa);

    Task<ActaRecepcionVM> RegistrarRecepcion(ActaRecepcionVM acta, string usuario);
    Task<ActaSalidaVM> RegistrarSalida(ActaSalidaVM acta, string usuario);
    Task FirmarComoOrganizador(string idActa, string usuario, string? observacion, string? codigoConfirmacion = null);
}
