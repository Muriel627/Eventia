using System.Net.Http.Json;
using System.Text.Json;

namespace EventiaWeb.Services.Rest;

// =====================================================================
// LLAMADAS HTTP A LA API REST (igual que HttpUtils de la referencia del curso)
// Mejora: en lugar de EnsureSuccessStatusCode(), que pierde el motivo, lee el
// {"error": "..."} que devuelve el backend y lanza ServicioException con ese
// mensaje. Así la pantalla puede mostrar, por ejemplo, "Ya existe una oficina
// con el nombre ...".
// =====================================================================
public static class HttpUtils
{
    private static readonly HttpClient http = new() { Timeout = TimeSpan.FromSeconds(30) };

    public static async Task<T> DoGet<T>(string url)
    {
        var respuesta = await Enviar(() => http.GetAsync(url));
        return await Leer<T>(respuesta);
    }

    public static async Task<TRespuesta> DoPost<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo)
    {
        var respuesta = await Enviar(() => http.PostAsJsonAsync(url, cuerpo));
        return await Leer<TRespuesta>(respuesta);
    }

    public static async Task<TRespuesta> DoPut<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo)
    {
        var respuesta = await Enviar(() => http.PutAsJsonAsync(url, cuerpo));
        return await Leer<TRespuesta>(respuesta);
    }

    public static async Task<TRespuesta> DoPatch<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo)
    {
        var respuesta = await Enviar(() => http.PatchAsJsonAsync(url, cuerpo));
        return await Leer<TRespuesta>(respuesta);
    }

    public static async Task DoDelete(string url)
    {
        await Enviar(() => http.DeleteAsync(url));
    }

    private static async Task<HttpResponseMessage> Enviar(Func<Task<HttpResponseMessage>> llamada)
    {
        HttpResponseMessage respuesta;
        try
        {
            respuesta = await llamada();
        }
        catch (HttpRequestException ex)
        {
            throw new ServicioException("No se pudo conectar con el servidor de Eventia. Verifica que el backend esté desplegado.", ex);
        }
        catch (TaskCanceledException ex)
        {
            throw new ServicioException("El servidor de Eventia tardó demasiado en responder.", ex);
        }

        if (!respuesta.IsSuccessStatusCode)
        {
            throw new ServicioException(await LeerMensajeError(respuesta), (int)respuesta.StatusCode);
        }
        return respuesta;
    }

    private static async Task<T> Leer<T>(HttpResponseMessage respuesta)
    {
        var dato = await respuesta.Content.ReadFromJsonAsync<T>();
        return dato ?? throw new ServicioException("El servidor devolvió una respuesta vacía.");
    }

    private static async Task<string> LeerMensajeError(HttpResponseMessage respuesta)
    {
        try
        {
            var cuerpo = await respuesta.Content.ReadFromJsonAsync<Dictionary<string, string>>();
            if (cuerpo is not null && cuerpo.TryGetValue("error", out var mensaje) && !string.IsNullOrWhiteSpace(mensaje))
                return mensaje;
        }
        catch (JsonException)
        {
            // El servidor no devolvió JSON (por ejemplo, una página de error del servidor de aplicaciones).
        }
        return $"Error {(int)respuesta.StatusCode} al comunicarse con el servidor.";
    }
}