using EventiaWeb.Models.Rest;

namespace EventiaWeb.Services.Rest;

public interface IOrganizadorService
{
    Task<HistorialOrganizadorDTO> ObtenerHistorial(string identificador);
}

public class OrganizadorService : IOrganizadorService
{
    private readonly string baseUrl;

    public OrganizadorService(IConfiguration config)
    {
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
    }

    public async Task<HistorialOrganizadorDTO> ObtenerHistorial(string identificador)
    {
        var url = $"{baseUrl}/organizadores/{Uri.EscapeDataString(identificador ?? "")}/historial";
        return await HttpUtils.DoGet<HistorialOrganizadorDTO>(url);
    }
}

