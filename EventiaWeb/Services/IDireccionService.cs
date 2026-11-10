using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-02: direcciones (/direcciones).
public interface IDireccionService
{
    Task<List<DireccionVM>> Listar();
    Task<DireccionVM?> Obtener(int id);
    Task<DireccionVM> Registrar(DireccionVM direccion);
    Task<DireccionVM> Actualizar(DireccionVM direccion);
    Task DarDeBaja(int id);
}