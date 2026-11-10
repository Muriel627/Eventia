namespace EventiaWeb.Services.Rest;

public interface IBusquedaService
{
    Task<BusquedaIaResponseDTO> BuscarEventosIaAsync(string consulta, string usuario);
}

