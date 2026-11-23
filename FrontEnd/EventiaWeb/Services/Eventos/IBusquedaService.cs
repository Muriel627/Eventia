namespace EventiaWeb.Services.Eventos;

public interface IBusquedaService
{
    Task<BusquedaIaResponseDTO> BuscarEventosIaAsync(string consulta, string usuario);
}

