using EventiaWeb.DTOs;

namespace EventiaWeb.Services.Rest;

public interface IOrganizadorService
{
    Task<HistorialOrganizadorDTO> ObtenerHistorial(string identificador);
}

public class OrganizadorService : IOrganizadorService
{
    private readonly ClienteSeguro api;   // envia el token de la sesion (ver ClienteSeguro)
    private readonly string baseUrl;

    public OrganizadorService(IConfiguration config, ClienteSeguro api)
    {
        this.api = api;
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
    }

    public async Task<HistorialOrganizadorDTO> ObtenerHistorial(string identificador)
    {
        var url = $"{baseUrl}/organizadores/{Uri.EscapeDataString(identificador ?? "")}/historial";
        return await api.Get<HistorialOrganizadorDTO>(url);
    }
}

