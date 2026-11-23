using Microsoft.Extensions.Configuration;

namespace EventiaWeb.Services.Eventos;

public class BusquedaRestService : IBusquedaService
{
    private readonly string _baseUrl;

    public BusquedaRestService(IConfiguration config)
    {
        _baseUrl = (config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1").TrimEnd('/');
    }

    public async Task<BusquedaIaResponseDTO> BuscarEventosIaAsync(string consulta, string usuario)
    {
        var url = $"{_baseUrl}/busqueda-ia";
        var cuerpo = new BusquedaIaRequestDTO
        {
            Consulta = consulta,
            Usuario = usuario
        };
        return await HttpUtils.DoPost<BusquedaIaRequestDTO, BusquedaIaResponseDTO>(url, cuerpo);
    }
}

