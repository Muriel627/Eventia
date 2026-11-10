using Microsoft.Extensions.Configuration;

namespace EventiaWeb.Services.Rest;

public class InscripcionRestService : IInscripcionService
{
    private readonly string _baseUrl;

    public InscripcionRestService(IConfiguration config)
    {
        _baseUrl = (config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1").TrimEnd('/');
    }

    public async Task<RespuestaInscripcionDTO> InscribirAsync(string idEvento, string usuario)
    {
        var url = $"{_baseUrl}/inscripciones";
        var cuerpo = new InscripcionRegistroDTO
        {
            IdEvento = idEvento,
            Usuario = usuario
        };
        return await HttpUtils.DoPost<InscripcionRegistroDTO, RespuestaInscripcionDTO>(url, cuerpo);
    }

    public async Task AnularAsync(int idInscripcion, string usuario)
    {
        var url = $"{_baseUrl}/inscripciones/{idInscripcion}/anular?usuario={Uri.EscapeDataString(usuario)}";
        await HttpUtils.DoPatch<object, object>(url, new { });
    }

    public async Task<List<InscripcionDTO>> ListarMisInscripcionesAsync(string usuario)
    {
        var url = $"{_baseUrl}/inscripciones/mias?usuario={Uri.EscapeDataString(usuario)}";
        return await HttpUtils.DoGet<List<InscripcionDTO>>(url);
    }

    public async Task<List<InscripcionDTO>> ListarEventosAsistidosAsync(string usuario)
    {
        var url = $"{_baseUrl}/inscripciones/asistidas?usuario={Uri.EscapeDataString(usuario)}";
        return await HttpUtils.DoGet<List<InscripcionDTO>>(url);
    }
}

