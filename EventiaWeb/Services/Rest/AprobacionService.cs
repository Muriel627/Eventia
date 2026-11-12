using EventiaWeb.DTOs;

namespace EventiaWeb.Services.Rest;

public interface IAprobacionService
{
    Task<List<AprobacionDTO>> Listar(string tipo = "", string estado = "");
    Task<AprobacionDTO> Obtener(int id);
    Task<AprobacionDTO> RegistrarDecision(int id, DecisionDTO decision);
}

public class AprobacionService : IAprobacionService
{
    private readonly ClienteSeguro api;   // envia el token de la sesion (ver ClienteSeguro)
    private readonly string baseUrl;

    public AprobacionService(IConfiguration config, ClienteSeguro api)
    {
        this.api = api;
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
    }

    public async Task<List<AprobacionDTO>> Listar(string tipo = "", string estado = "")
    {
        var url = $"{baseUrl}/aprobaciones?tipo={Uri.EscapeDataString(tipo ?? "")}&estado={Uri.EscapeDataString(estado ?? "")}";
        return await api.Get<List<AprobacionDTO>>(url);
    }

    public async Task<AprobacionDTO> Obtener(int id)
    {
        var url = $"{baseUrl}/aprobaciones/{id}";
        return await api.Get<AprobacionDTO>(url);
    }

    public async Task<AprobacionDTO> RegistrarDecision(int id, DecisionDTO decision)
    {
        var url = $"{baseUrl}/aprobaciones/{id}/decision";
        return await api.Post<DecisionDTO, AprobacionDTO>(url, decision);
    }
}

