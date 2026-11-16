using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

// El modulo "Usuarios y roles" ya no existe (nadie registra, modifica ni da de baja usuarios desde la aplicacion).
// Solo queda el mapeo que usa OficinaService para mostrar a los candidatos a administrador.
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
