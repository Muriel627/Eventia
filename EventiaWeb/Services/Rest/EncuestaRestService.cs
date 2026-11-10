using Microsoft.Extensions.Configuration;

namespace EventiaWeb.Services.Rest;

public class EncuestaRestService : IEncuestaService
{
    private readonly string _baseUrl;

    public EncuestaRestService(IConfiguration config)
    {
        _baseUrl = (config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1").TrimEnd('/');
    }

    public async Task RegistrarEncuestaAsync(EncuestaDTO encuesta)
    {
        var url = $"{_baseUrl}/encuestas";
        await HttpUtils.DoPost<EncuestaDTO, object>(url, encuesta);
    }
}

