namespace EventiaWeb.Services.Rest;

public class ArticuloRestService : IArticuloService
{
    private readonly ClienteSeguro api;   // envia el token de la sesion (ver ClienteSeguro)
    private readonly string _url;

    public ArticuloRestService(IConfiguration config, ClienteSeguro api)
    {
        this.api = api;
        var baseUrl = (config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1").TrimEnd('/');
        _url = $"{baseUrl}/articulos";
    }

    public Task<List<ArticuloDTO>> Listar(string? texto = null)
    {
        var query = string.IsNullOrWhiteSpace(texto) ? "" : $"?texto={Uri.EscapeDataString(texto)}";
        return api.Get<List<ArticuloDTO>>($"{_url}{query}");
    }

    public async Task<ArticuloDTO?> Obtener(int id)
    {
        try
        {
            return await api.Get<ArticuloDTO>($"{_url}/{id}");
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public Task<ArticuloDTO> Registrar(ArticuloDTO articulo) =>
        api.Post<ArticuloDTO, ArticuloDTO>(_url, articulo);

    public Task<ArticuloDTO> Actualizar(ArticuloDTO articulo) =>
        api.Put<ArticuloDTO, ArticuloDTO>($"{_url}/{articulo.IdArticulo}", articulo);

    public Task Eliminar(int id) => api.Delete($"{_url}/{id}");
}