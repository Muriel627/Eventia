using EventiaWeb.DTOs;
using EventiaWeb.Models;
using Microsoft.AspNetCore.WebUtilities;

namespace EventiaWeb.Services.Rest;

public class UsuarioService : IUsuarioService
{
    private readonly string urlBase;

    public UsuarioService(IConfiguration configuracion)
    {
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/usuarios";
    }

    public async Task<List<UsuarioVM>> Listar(string? texto = null, string? rol = null)
    {
        var parametros = new Dictionary<string, string?>();
        if (!string.IsNullOrWhiteSpace(texto)) parametros["texto"] = texto.Trim();
        if (!string.IsNullOrWhiteSpace(rol)) parametros["rol"] = rol;
        var url = QueryHelpers.AddQueryString(urlBase, parametros);
        var dtos = await HttpUtils.DoGet<List<UsuarioDTO>>(url);
        return dtos.Select(ToViewModel).ToList();
    }

    public async Task<UsuarioVM?> Obtener(int id)
    {
        try
        {
            return ToViewModel(await HttpUtils.DoGet<UsuarioDTO>($"{urlBase}/{id}"));
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public async Task<UsuarioVM> Registrar(UsuarioVM usuario) =>
        ToViewModel(await HttpUtils.DoPost<UsuarioDTO, UsuarioDTO>(urlBase, ToDto(usuario)));

    public async Task<UsuarioVM> Actualizar(UsuarioVM usuario) =>
        ToViewModel(await HttpUtils.DoPut<UsuarioDTO, UsuarioDTO>($"{urlBase}/{usuario.IdUsuario}", ToDto(usuario)));

    public async Task<UsuarioVM> CambiarEstado(int id, bool activo) =>
        ToViewModel(await HttpUtils.DoPatch<EstadoDTO, UsuarioDTO>($"{urlBase}/{id}/estado", new EstadoDTO { Activo = activo }));

    internal static UsuarioVM ToViewModel(UsuarioDTO dto) => new()
    {
        IdUsuario = dto.IdAsistente,
        CodigoPUCP = dto.CodigoPUCP,
        DocumentoIdentidad = dto.DocumentoIdentidad,
        Nombres = dto.Nombres,
        ApellidoPaterno = dto.ApellidoPaterno,
        ApellidoMaterno = dto.ApellidoMaterno ?? "",
        Apellidos = $"{dto.ApellidoPaterno} {dto.ApellidoMaterno}".Trim(),
        Correo = dto.Correo,
        Categoria = dto.Categoria,
        Estado = dto.Estado,
        Rol = dto.Rol ?? "",
        Oficina = dto.Oficina ?? "",
        UltimoAcceso = DateTime.TryParse(dto.UltimoAcceso, out var acceso) ? acceso : DateTime.MinValue
    };

    private static UsuarioDTO ToDto(UsuarioVM vm) => new()
    {
        IdAsistente = vm.IdUsuario,
        CodigoPUCP = vm.CodigoPUCP.Trim(),
        DocumentoIdentidad = vm.DocumentoIdentidad.Trim(),
        Nombres = vm.Nombres.Trim(),
        ApellidoPaterno = vm.ApellidoPaterno.Trim(),
        ApellidoMaterno = string.IsNullOrWhiteSpace(vm.ApellidoMaterno) ? null : vm.ApellidoMaterno.Trim(),
        Correo = vm.Correo.Trim(),
        Categoria = vm.Categoria,
        Estado = vm.Estado
    };
}