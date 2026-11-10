using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

public class DireccionService : IDireccionService
{
    private readonly string urlBase;

    public DireccionService(IConfiguration configuracion)
    {
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/direcciones";
    }

    public async Task<List<DireccionVM>> Listar() =>
        (await HttpUtils.DoGet<List<DireccionDTO>>(urlBase)).Select(ToViewModel).ToList();

    public async Task<DireccionVM?> Obtener(int id)
    {
        try
        {
            return ToViewModel(await HttpUtils.DoGet<DireccionDTO>($"{urlBase}/{id}"));
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public async Task<DireccionVM> Registrar(DireccionVM direccion) =>
        ToViewModel(await HttpUtils.DoPost<DireccionDTO, DireccionDTO>(urlBase, ToDto(direccion)));

    public async Task<DireccionVM> Actualizar(DireccionVM direccion) =>
        ToViewModel(await HttpUtils.DoPut<DireccionDTO, DireccionDTO>($"{urlBase}/{direccion.IdDireccion}", ToDto(direccion)));

    public Task DarDeBaja(int id) => HttpUtils.DoDelete($"{urlBase}/{id}");

    private static DireccionVM ToViewModel(DireccionDTO dto) => new()
    {
        IdDireccion = dto.IdDireccion,
        Nombre = dto.Nombre,
        Estado = dto.Estado,
        CantidadOficinas = dto.CantidadOficinas
    };

    private static DireccionDTO ToDto(DireccionVM vm) => new()
    {
        IdDireccion = vm.IdDireccion,
        Nombre = vm.Nombre.Trim(),
        Estado = vm.Estado
    };
}