namespace EventiaWeb.Services.Rest;

public interface ICatalogoService
{
    Task<List<CatalogoEventoDTO>> ListarEventosAsync(string? organizador = null, string? facultad = null,
                                                   string? lugar = null, string? tipo = null,
                                                   string? modalidad = null, string? texto = null);

    Task<CatalogoEventoDTO?> ObtenerEventoAsync(string idEvento);

    // Panel del administrador: eventos de TODOS los estados (vacío = todos). Requiere sesión de Administrador.
    Task<List<CatalogoEventoDTO>> ListarPanelAsync(string? estado = null);
}

