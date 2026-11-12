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

    // token: sesión del servidor ("Authorization: Bearer ..."). Opcional para no romper a los demás servicios.
    public static async Task<T> DoGet<T>(string url, string? token = null)
    {
        var respuesta = await Enviar(() => http.SendAsync(Peticion(HttpMethod.Get, url, token)));
        return await Leer<T>(respuesta);
    }

    // Igual que DoGet, pero una respuesta 204 (sin contenido) es un resultado valido: devuelve null.
    public static async Task<T?> DoGetOpcional<T>(string url, string? token = null) where T : class
    {
        var respuesta = await Enviar(() => http.SendAsync(Peticion(HttpMethod.Get, url, token)));
        if (respuesta.StatusCode == System.Net.HttpStatusCode.NoContent) return null;
        return await Leer<T>(respuesta);
    }

    public static async Task<TRespuesta> DoPost<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo, string? token = null)
    {
        var respuesta = await Enviar(() => http.SendAsync(Peticion(HttpMethod.Post, url, token, cuerpo)));
        return await Leer<TRespuesta>(respuesta);
    }

    public static async Task<TRespuesta> DoPut<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo, string? token = null)
    {
        var respuesta = await Enviar(() => http.SendAsync(Peticion(HttpMethod.Put, url, token, cuerpo)));
        return await Leer<TRespuesta>(respuesta);
    }

    public static async Task<TRespuesta> DoPatch<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo, string? token = null)
    {
        var respuesta = await Enviar(() => http.SendAsync(Peticion(HttpMethod.Patch, url, token, cuerpo)));
        return await Leer<TRespuesta>(respuesta);
    }

    public static async Task DoDelete(string url, string? token = null)
    {
        await Enviar(() => http.SendAsync(Peticion(HttpMethod.Delete, url, token)));
    }

    // POST sin respuesta útil (204), por ejemplo cerrar sesión.
    public static async Task DoPostSinRespuesta(string url, string? token = null)
    {
        await Enviar(() => http.SendAsync(Peticion(HttpMethod.Post, url, token, new { })));
    }

    private static HttpRequestMessage Peticion(HttpMethod metodo, string url, string? token, object? cuerpo = null)
    {
        var peticion = new HttpRequestMessage(metodo, url);
        if (!string.IsNullOrEmpty(token))
            peticion.Headers.Authorization = new System.Net.Http.Headers.AuthenticationHeaderValue("Bearer", token);
        if (cuerpo is not null)
            peticion.Content = JsonContent.Create(cuerpo, cuerpo.GetType());
        return peticion;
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
        try
        {
            var dato = await respuesta.Content.ReadFromJsonAsync<T>();
            return dato ?? throw new ServicioException("El servidor devolvió una respuesta vacía.");
        }
        catch (Exception ex) when (ex is JsonException or NotSupportedException)
        {
            // 200 con contenido que no es JSON (proxy, página de error del servidor de aplicaciones...).
            throw new ServicioException("El servidor devolvió una respuesta que no se pudo interpretar.", ex);
        }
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
        return (int)respuesta.StatusCode switch
        {
            401 => "Su sesión no es válida o expiró. Inicie sesión nuevamente.",
            403 => "No tiene permisos para realizar esta operación.",
            >= 500 => "El servidor tuvo un problema. Intente nuevamente en unos minutos.",
            _ => $"Error {(int)respuesta.StatusCode} al comunicarse con el servidor."
        };
    }
}