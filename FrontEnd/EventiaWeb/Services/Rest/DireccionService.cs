using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

public class DireccionService : IDireccionService
{
    private readonly ClienteSeguro api;   // envia el token de la sesion (ver ClienteSeguro)
    private readonly string urlBase;

    public DireccionService(IConfiguration configuracion, ClienteSeguro api)
    {
        this.api = api;
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/direcciones";
    }

    public async Task<List<DireccionVM>> Listar() =>
        (await api.Get<List<DireccionDTO>>(urlBase)).Select(ToViewModel).ToList();

    public async Task<DireccionVM?> Obtener(int id)
    {
        try
        {
            return ToViewModel(await api.Get<DireccionDTO>($"{urlBase}/{id}"));
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public async Task<DireccionVM> Registrar(DireccionVM direccion) =>
        ToViewModel(await api.Post<DireccionDTO, DireccionDTO>(urlBase, ToDto(direccion)));

    public async Task<DireccionVM> Actualizar(DireccionVM direccion) =>
        ToViewModel(await api.Put<DireccionDTO, DireccionDTO>($"{urlBase}/{direccion.IdDireccion}", ToDto(direccion)));

    public Task DarDeBaja(int id) => api.Delete($"{urlBase}/{id}");

    private static DireccionVM ToViewModel(DireccionDTO dto) => new()
    {
        IdDireccion = dto.IdDireccion,
        Nombre = dto.Nombre,
        Estado = dto.Estado,
        CantidadOficinas = dto.CantidadOficinas,
        Gestionable = dto.Gestionable
    };

    private static DireccionDTO ToDto(DireccionVM vm) => new()
    {
        IdDireccion = vm.IdDireccion,
        Nombre = vm.Nombre.Trim(),
        Estado = vm.Estado
    };
}