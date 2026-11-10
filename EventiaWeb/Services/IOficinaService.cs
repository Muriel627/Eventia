using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-02: oficinas (/oficinas). La dirección padre y el administrador solo se
// eligen al registrar; al editar son fijos.
public interface IOficinaService
{
    Task<List<OficinaVM>> Listar(int? idDireccion = null);
    Task<OficinaVM?> Obtener(int id);
    Task<List<UsuarioVM>> CandidatosAdministrador();
    Task<OficinaVM> Registrar(OficinaVM oficina);
    Task<OficinaVM> Actualizar(OficinaVM oficina);
    Task DarDeBaja(int id);
}