
namespace EventiaWeb.Services.Espacios;

public interface IArticuloService
{
    Task<List<ArticuloDTO>> Listar(string? texto = null);
    Task<ArticuloDTO?> Obtener(int id);
    Task<ArticuloDTO> Registrar(ArticuloDTO articulo);
    Task<ArticuloDTO> Actualizar(ArticuloDTO articulo);
    Task Eliminar(int id);
}