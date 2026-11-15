using System.Globalization;

namespace EventiaWeb.Services.Rest;

public class EspacioRestService : IEspacioService
{
    private readonly string _url;

    public EspacioRestService(IConfiguration config)
    {
        var baseUrl = (config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1").TrimEnd('/');
        _url = $"{baseUrl}/espacios";
    }

    public async Task<List<EspacioDTO>> Listar(string? texto = null, string? tipo = null, string? estado = null,
                                               int? idOficina = null, bool incluirBaja = false)
    {
        var p = new List<string>();
        if (!string.IsNullOrWhiteSpace(texto)) p.Add($"texto={Uri.EscapeDataString(texto)}");
        if (!string.IsNullOrWhiteSpace(tipo)) p.Add($"tipo={Uri.EscapeDataString(tipo)}");
        if (!string.IsNullOrWhiteSpace(estado)) p.Add($"estado={Uri.EscapeDataString(estado)}");
        if (idOficina is not null) p.Add($"idOficina={idOficina}");
        if (incluirBaja) p.Add("incluirBaja=true");
        var query = p.Count > 0 ? "?" + string.Join("&", p) : "";
        return await HttpUtils.DoGet<List<EspacioDTO>>($"{_url}{query}");
    }

    public async Task<EspacioDTO?> Obtener(int id)
    {
        try
        {
            return await HttpUtils.DoGet<EspacioDTO>($"{_url}/{id}");
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public Task<EspacioDTO> Registrar(EspacioRequestDTO espacio) =>
        HttpUtils.DoPost<EspacioRequestDTO, EspacioDTO>(_url, espacio);

    public Task<EspacioDTO> Actualizar(int id, EspacioRequestDTO espacio) =>
        HttpUtils.DoPut<EspacioRequestDTO, EspacioDTO>($"{_url}/{id}", espacio);

    public Task<EspacioDTO> DarDeBaja(int id) =>
        HttpUtils.DoPatch<object, EspacioDTO>($"{_url}/{id}/baja", new { });

    public Task<EspacioDTO> PonerEnMantenimiento(int id) =>
        HttpUtils.DoPatch<object, EspacioDTO>($"{_url}/{id}/mantenimiento", new { });

    public Task<EspacioDTO> CambiarEstado(int id, string estado) =>
        HttpUtils.DoPatch<EspacioEstadoRequestDTO, EspacioDTO>($"{_url}/{id}/estado",
            new EspacioEstadoRequestDTO { Estado = estado });

    // ---------- Inventario ----------
    public Task<List<ItemInventarioDTO>> ListarInventario(int idEspacio) =>
        HttpUtils.DoGet<List<ItemInventarioDTO>>($"{_url}/{idEspacio}/inventario");

    public Task<ItemInventarioDTO> AgregarItem(int idEspacio, ItemInventarioDTO item) =>
        HttpUtils.DoPost<ItemInventarioDTO, ItemInventarioDTO>($"{_url}/{idEspacio}/inventario", item);

    public Task<ItemInventarioDTO> ActualizarItem(int idEspacio, ItemInventarioDTO item) =>
        HttpUtils.DoPut<ItemInventarioDTO, ItemInventarioDTO>($"{_url}/{idEspacio}/inventario/{item.IdItem}", item);

    public Task QuitarItem(int idEspacio, int idItem) =>
        HttpUtils.DoDelete($"{_url}/{idEspacio}/inventario/{idItem}");

    // ---------- Bloqueos por mantenimiento ----------
    public Task<List<BloqueoMantenimientoDTO>> ListarBloqueos(int idEspacio) =>
        HttpUtils.DoGet<List<BloqueoMantenimientoDTO>>($"{_url}/{idEspacio}/bloqueos");

    public Task<BloqueoMantenimientoDTO> ProgramarMantenimiento(int idEspacio, BloqueoMantenimientoDTO bloqueo) =>
        HttpUtils.DoPost<BloqueoMantenimientoDTO, BloqueoMantenimientoDTO>($"{_url}/{idEspacio}/bloqueos", bloqueo);

    public Task<BloqueoMantenimientoDTO> ActualizarBloqueo(int idBloqueo, BloqueoMantenimientoDTO bloqueo) =>
        HttpUtils.DoPut<BloqueoMantenimientoDTO, BloqueoMantenimientoDTO>($"{_url}/bloqueos/{idBloqueo}", bloqueo);

    public Task CancelarBloqueo(int idBloqueo) =>
        HttpUtils.DoDelete($"{_url}/bloqueos/{idBloqueo}");

    // ---------- Disponibilidad ----------
    public Task<List<EspacioDTO>> BuscarDisponibles(DateOnly fecha, TimeOnly inicio, TimeOnly fin,
                                                    int? aforo = null, int? idOficina = null)
    {
        var inv = CultureInfo.InvariantCulture;
        var url = $"{_url}/disponibles?fecha={fecha.ToString("yyyy-MM-dd", inv)}" +
                  $"&inicio={inicio.ToString("HH:mm", inv)}&fin={fin.ToString("HH:mm", inv)}";
        if (aforo is not null) url += $"&aforo={aforo}";
        if (idOficina is not null) url += $"&idOficina={idOficina}";
        return HttpUtils.DoGet<List<EspacioDTO>>(url);
    }
}