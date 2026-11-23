using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Autenticacion;

internal static class UsuarioService
{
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
        UltimoAcceso = DateTime.TryParse(dto.UltimoAcceso, out var acceso) ? acceso : DateTime.MinValue
    };
}
