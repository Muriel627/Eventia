using EventiaWeb.DTOs;
using EventiaWeb.Models;
using Microsoft.AspNetCore.WebUtilities;

namespace EventiaWeb.Services.Rest;

public class UsuarioService : IUsuarioService
{
    private readonly string urlBase;
    private readonly ClienteSeguro api;

    // ClienteSeguro aporta el token de la sesión que exige la API en /usuarios.
    public UsuarioService(IConfiguration configuracion, ClienteSeguro api)
    {
        this.api = api;
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/usuarios";
    }

    public async Task<List<UsuarioVM>> Listar(string? texto = null, string? rol = null)
    {
        var parametros = new Dictionary<string, string?>();
        if (!string.IsNullOrWhiteSpace(texto)) parametros["texto"] = texto.Trim();
        if (!string.IsNullOrWhiteSpace(rol)) parametros["rol"] = rol;
        var url = QueryHelpers.AddQueryString(urlBase, parametros);
        var dtos = await api.Get<List<UsuarioDTO>>(url);
        return dtos.Select(ToViewModel).ToList();
    }

    public async Task<UsuarioVM?> Obtener(int id)
    {
        try
        {
            return ToViewModel(await api.Get<UsuarioDTO>($"{urlBase}/{id}"));
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public async Task<UsuarioVM> Registrar(UsuarioVM usuario) =>
        ToViewModel(await api.Post<UsuarioDTO, UsuarioDTO>(urlBase, ToDto(usuario)));

    public async Task<UsuarioVM> Actualizar(UsuarioVM usuario) =>
        ToViewModel(await api.Put<UsuarioDTO, UsuarioDTO>($"{urlBase}/{usuario.IdUsuario}", ToDto(usuario)));

    public async Task<UsuarioVM> CambiarEstado(int id, bool activo) =>
        ToViewModel(await api.Patch<EstadoDTO, UsuarioDTO>($"{urlBase}/{id}/estado", new EstadoDTO { Activo = activo }));

    internal static UsuarioVM ToViewModel(UsuarioDTO dto) => new()
    {
        IdUsuario = dto.IdAsistente,
        CodigoPUCP = dto.CodigoPUCP ?? "",
        DocumentoIdentidad = dto.DocumentoIdentidad ?? "",
        Nombres = dto.Nombres ?? "",
        ApellidoPaterno = dto.ApellidoPaterno ?? "",
        ApellidoMaterno = dto.ApellidoMaterno ?? "",
        Apellidos = $"{dto.ApellidoPaterno} {dto.ApellidoMaterno}".Trim(),
        Correo = dto.Correo,
        Categoria = dto.Categoria,
        Estado = dto.Estado,
        Rol = dto.Rol ?? "",
        Oficina = dto.Oficina ?? "",
        TipoCuenta = dto.TipoCuenta ?? "",
        Femenino = dto.Femenino,
        UltimoAcceso = DateTime.TryParse(dto.UltimoAcceso, out var acceso) ? acceso : DateTime.MinValue
    };

    private static UsuarioDTO ToDto(UsuarioVM vm) => new()
    {
        IdAsistente = vm.IdUsuario,
        CodigoPUCP = (vm.CodigoPUCP ?? "").Trim(),
        DocumentoIdentidad = (vm.DocumentoIdentidad ?? "").Trim(),
        Nombres = (vm.Nombres ?? "").Trim(),
        ApellidoPaterno = (vm.ApellidoPaterno ?? "").Trim(),
        ApellidoMaterno = string.IsNullOrWhiteSpace(vm.ApellidoMaterno) ? null : vm.ApellidoMaterno.Trim(),
        Correo = (vm.Correo ?? "").Trim(),
        Categoria = vm.Categoria,
        // El tipo lo define el codigo (ORG##### = organizacion estudiantil): asi nunca contradice al servidor.
        TipoCuenta = (vm.CodigoPUCP ?? "").Trim().StartsWith("ORG", StringComparison.OrdinalIgnoreCase) ? "ORGANIZACION_ESTUDIANTIL" : "PERSONA",
        Femenino = vm.Femenino
        // Rol, Oficina y UltimoAcceso son de solo lectura y no se envían. El Estado del DTO viaja con su
        // valor por defecto pero el servidor lo IGNORA: solo cambia por PATCH /usuarios/{id}/estado.
    };
}