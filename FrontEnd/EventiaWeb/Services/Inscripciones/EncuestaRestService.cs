using Microsoft.Extensions.Configuration;

namespace EventiaWeb.Services.Inscripciones;

public class EncuestaRestService : IEncuestaService
{
    private readonly string _baseUrl;
    private readonly ClienteSeguro api;

    public EncuestaRestService(IConfiguration config, ClienteSeguro api)
    {
        this.api = api;
        _baseUrl = (config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1").TrimEnd('/');
    }

    public async Task RegistrarEncuestaAsync(EncuestaDTO encuesta)
    {
        var url = $"{_baseUrl}/encuestas";
        await api.Post<EncuestaDTO, object>(url, encuesta);
    }
}

