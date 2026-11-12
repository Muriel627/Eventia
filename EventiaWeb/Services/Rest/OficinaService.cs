using EventiaWeb.DTOs;
using EventiaWeb.Models;
using Microsoft.AspNetCore.WebUtilities;

namespace EventiaWeb.Services.Rest;

public class OficinaService : IOficinaService
{
    private readonly ClienteSeguro api;   // envia el token de la sesion (ver ClienteSeguro)
    private readonly string urlBase;

    public OficinaService(IConfiguration configuracion, ClienteSeguro api)
    {
        this.api = api;
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/oficinas";
    }

    public async Task<List<OficinaVM>> Listar(int? idDireccion = null)
    {
        var url = idDireccion is null
            ? urlBase
            : QueryHelpers.AddQueryString(urlBase, "direccion", idDireccion.Value.ToString());
        return (await api.Get<List<OficinaDTO>>(url)).Select(ToViewModel).ToList();
    }

    public async Task<OficinaVM?> Obtener(int id)
    {
        try
        {
            return ToViewModel(await api.Get<OficinaDTO>($"{urlBase}/{id}"));
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public async Task<List<UsuarioVM>> CandidatosAdministrador() =>
        (await api.Get<List<UsuarioDTO>>($"{urlBase}/candidatos-administrador"))
            .Select(UsuarioService.ToViewModel).ToList();

    public async Task<OficinaVM> Registrar(OficinaVM oficina) =>
        ToViewModel(await api.Post<OficinaDTO, OficinaDTO>(urlBase, ToDto(oficina)));

    public async Task<OficinaVM> Actualizar(OficinaVM oficina) =>
        ToViewModel(await api.Put<OficinaDTO, OficinaDTO>($"{urlBase}/{oficina.IdOficina}", ToDto(oficina)));

    public Task DarDeBaja(int id) => api.Delete($"{urlBase}/{id}");

    private static OficinaVM ToViewModel(OficinaDTO dto) => new()
    {
        IdOficina = dto.IdOficina,
        Nombre = dto.Nombre,
        TelefonoAnexo = dto.TelefonoAnexo ?? "",
        CorreoElectronico = dto.CorreoElectronico ?? "",
        SitioWebUrl = dto.SitioWebUrl ?? "",
        Estado = dto.Estado,
        IdDireccion = dto.IdDireccion,
        NombreDireccion = dto.Direccion ?? "—",
        IdAdministrador = dto.IdAdministrador,
        NombreAdministrador = dto.Administrador ?? "",
        CantidadEspacios = dto.CantidadEspacios
    };

    private static OficinaDTO ToDto(OficinaVM vm) => new()
    {
        IdOficina = vm.IdOficina,
        Nombre = vm.Nombre.Trim(),
        TelefonoAnexo = string.IsNullOrWhiteSpace(vm.TelefonoAnexo) ? null : vm.TelefonoAnexo.Trim(),
        CorreoElectronico = string.IsNullOrWhiteSpace(vm.CorreoElectronico) ? null : vm.CorreoElectronico.Trim(),
        SitioWebUrl = string.IsNullOrWhiteSpace(vm.SitioWebUrl) ? null : vm.SitioWebUrl.Trim(),
        Estado = vm.Estado,
        IdDireccion = vm.IdDireccion,
        IdAdministrador = vm.IdAdministrador,
        CargoAdministrador = string.IsNullOrWhiteSpace(vm.CargoAdministrador) ? null : vm.CargoAdministrador.Trim()
    };
}