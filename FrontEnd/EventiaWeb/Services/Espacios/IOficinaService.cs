using EventiaWeb.Models;

namespace EventiaWeb.Services.Espacios;

public interface IOficinaService
{
    Task<List<OficinaVM>> Listar(int? idDireccion = null);
    Task<OficinaVM?> Obtener(int id);
    Task<List<UsuarioVM>> CandidatosAdministrador();
    Task<OficinaVM> Registrar(OficinaVM oficina);
    Task<OficinaVM> Actualizar(OficinaVM oficina);
    Task DarDeBaja(int id);
}