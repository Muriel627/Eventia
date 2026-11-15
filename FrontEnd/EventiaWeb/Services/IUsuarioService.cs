using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-02: gestión de usuarios (/usuarios).
public interface IUsuarioService
{
    Task<List<UsuarioVM>> Listar(string? texto = null, string? rol = null);
    Task<UsuarioVM?> Obtener(int id);
    Task<UsuarioVM> Registrar(UsuarioVM usuario);
    Task<UsuarioVM> Actualizar(UsuarioVM usuario);
    Task<UsuarioVM> CambiarEstado(int id, bool activo);
}