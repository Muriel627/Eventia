using System.Text;
using System.Text.Json;
using System.Text.Json.Serialization;
using EventiaWeb.Models;

namespace EventiaWeb.Services;

/// <summary>
/// Cliente oficial para la API de Google Gemini (gemini-2.5-flash).
/// IMPORTANTE: No almacena credenciales ni claves en código fuente ni repositorios.
/// Lee la clave de forma segura desde variables de entorno (GEMINI_API_KEY) o IConfiguration.
/// </summary>
public class GeminiEventosService
{
    private readonly HttpClient _httpClient;
    private readonly IConfiguration _configuration;
    private readonly ILogger<GeminiEventosService> _logger;

    public GeminiEventosService(HttpClient httpClient, IConfiguration configuration, ILogger<GeminiEventosService> logger)
    {
        _httpClient = httpClient;
        _configuration = configuration;
        _logger = logger;
    }

    /// <summary>
    /// Verifica si hay una API Key configurada en el entorno o configuración segura.
    /// </summary>
    public bool TieneApiKeyConfigurada => !string.IsNullOrWhiteSpace(ObtenerApiKey());

    /// <summary>
    /// Nombre de la fuente de IA activa para informar en la interfaz.
    /// </summary>
    public string ProveedorIaActivo => TieneApiKeyConfigurada
        ? "Google Gemini 2.5 Flash (Nube)"
        : "Motor Semántico Local (Offline)";

    public class GeminiRecomendacionItem
    {
        [JsonPropertyName("idEvento")]
        public string IdEvento { get; set; } = "";

        [JsonPropertyName("score")]
        public int Score { get; set; }

        [JsonPropertyName("motivo")]
        public string Motivo { get; set; } = "";
    }

    public class GeminiRespuestaIa
    {
        [JsonPropertyName("resumen")]
        public string Resumen { get; set; } = "";

        [JsonPropertyName("recomendaciones")]
        public List<GeminiRecomendacionItem> Recomendaciones { get; set; } = new();
    }

    public async Task<GeminiRespuestaIa?> ConsultarGeminiAsync(string consultaUsuario, IEnumerable<EventoVM> eventosDisponibles)
    {
        var apiKey = ObtenerApiKey();
        if (string.IsNullOrWhiteSpace(apiKey))
        {
            return null;
        }

        try
        {
            // Construimos la lista simplificada de eventos para que el modelo la analice
            var listaSimplificada = eventosDisponibles.Select(e => new
            {
                e.IdEvento,
                e.Nombre,
                e.Descripcion,
                e.Organizador,
                e.TipoEvento,
                e.TipoModalidad,
                e.Facultad,
                e.Ubicacion,
                e.Fecha
            });

            var jsonEventos = JsonSerializer.Serialize(listaSimplificada);

            var systemPrompt = """
                Eres el recomendador de eventos con Inteligencia Artificial de Eventia para la Pontificia Universidad Católica del Perú (PUCP).
                Tu objetivo es analizar la solicitud del estudiante y seleccionar los eventos más afines de la lista oficial provista.
                REGLAS ESTRICTAS:
                1. Solo puedes sugerir eventos que existan en la lista provista. NO inventes eventos ni códigos nuevos.
                2. SI LA CONSULTA ES UN SALUDO (ej. "hola", "buenos días", "que tal"), PALABRAS ALEATORIAS O NO TIENE NINGUNA RELACIÓN CON ACTIVIDADES O TEMAS DEL CAMPUS:
                   - DEBES responder con la lista de "recomendaciones" completamente VACÍA: []
                   - En "resumen", redacta un mensaje empático indicando que la búsqueda no coincide con talleres o conferencias del campus, e invita a buscar por temas como programación, cloud, blockchain, finanzas, empleo, arte o sostenibilidad.
                3. Solo incluye eventos en "recomendaciones" si tienen una relación genuina con lo que busca el alumno, asignando un score de 50 a 99 (afinidad superior al 50%).
                4. Si un evento tiene menos del 50% de afinidad, NO lo incluyas en la lista de recomendaciones.
                5. Ordena las recomendaciones de mayor a menor afinidad.
                6. Redacta el motivo de forma concisa y amigable, explicando qué aprenderá o experimentará el alumno.
                7. Responde ÚNICAMENTE un objeto JSON válido con esta estructura:
                {
                   "resumen": "Resumen amigable de tu análisis.",
                   "recomendaciones": [
                      {
                         "idEvento": "EV-014",
                         "score": 96,
                         "motivo": "Explicación breve de por qué este evento es el mejor para la consulta."
                      }
                   ]
                }
                """;

            var userPrompt = $"Consulta del alumno: \"{consultaUsuario}\"\n\nEventos oficiales disponibles:\n{jsonEventos}";

            var requestBody = new
            {
                system_instruction = new
                {
                    parts = new[] { new { text = systemPrompt } }
                },
                contents = new[]
                {
                    new
                    {
                        parts = new[] { new { text = userPrompt } }
                    }
                },
                generationConfig = new
                {
                    temperature = 0.2,
                    responseMimeType = "application/json"
                }
            };

            var modelos = new[] { "gemini-3.5-flash-lite", "gemini-3.8-flash" };
            string? responseJson = null;

            foreach (var mod in modelos)
            {
                var url = $"https://generativelanguage.googleapis.com/v1beta/models/{mod}:generateContent?key={apiKey}";
                var content = new StringContent(JsonSerializer.Serialize(requestBody), Encoding.UTF8, "application/json");

                using var cts = new CancellationTokenSource(TimeSpan.FromSeconds(10));
                try
                {
                    var response = await _httpClient.PostAsync(url, content, cts.Token);
                    if (response.IsSuccessStatusCode)
                    {
                        responseJson = await response.Content.ReadAsStringAsync();
                        _logger.LogInformation("Consulta exitosa a Gemini LLM en la nube usando modelo {Model}", mod);
                        break;
                    }
                    else
                    {
                        _logger.LogWarning("Gemini modelo {Model} respondió con {StatusCode}", mod, response.StatusCode);
                    }
                }
                catch (Exception ex)
                {
                    _logger.LogWarning("Error con modelo {Model}: {Message}", mod, ex.Message);
                }
            }

            if (string.IsNullOrEmpty(responseJson))
            {
                return null;
            }
            using var doc = JsonDocument.Parse(responseJson);

            var root = doc.RootElement;
            if (root.TryGetProperty("candidates", out var candidates) &&
                candidates.GetArrayLength() > 0 &&
                candidates[0].TryGetProperty("content", out var contentElem) &&
                contentElem.TryGetProperty("parts", out var parts) &&
                parts.GetArrayLength() > 0 &&
                parts[0].TryGetProperty("text", out var textElem))
            {
                var text = textElem.GetString();
                if (!string.IsNullOrWhiteSpace(text))
                {
                    // Limpieza si incluye delimitadores markdown
                    text = text.Trim();
                    if (text.StartsWith("```json", StringComparison.OrdinalIgnoreCase))
                    {
                        text = text.Substring(7);
                    }
                    if (text.StartsWith("```"))
                    {
                        text = text.Substring(3);
                    }
                    if (text.EndsWith("```"))
                    {
                        text = text.Substring(0, text.Length - 3);
                    }
                    text = text.Trim();

                    var parsed = JsonSerializer.Deserialize<GeminiRespuestaIa>(text);
                    return parsed;
                }
            }

            return null;
        }
        catch (Exception ex)
        {
            // Se captura cualquier fallo de red o formato sin imprimir secretos
            _logger.LogWarning("No se pudo completar la consulta a Gemini, se usará el motor semántico de respaldo: {Message}", ex.Message);
            return null;
        }
    }

    /// <summary>
    /// Lee la API Key de forma segura en cascada (variable de entorno, configuración o archivo local .env).
    /// Nunca expone la clave al exterior.
    /// </summary>
    public string? ObtenerApiKey()
    {
        // 1. Variable de entorno del sistema operativo
        var envKey = Environment.GetEnvironmentVariable("GEMINI_API_KEY");
        if (!string.IsNullOrWhiteSpace(envKey))
        {
            return envKey.Trim();
        }

        // 2. IConfiguration (appsettings / secrets / environment providers)
        var configKey = _configuration["GEMINI_API_KEY"] ?? _configuration["Gemini:ApiKey"];
        if (!string.IsNullOrWhiteSpace(configKey))
        {
            return configKey.Trim();
        }

        // 3. Archivo local .env en la raíz del proyecto o en EventiaWeb (ignorado en Git)
        try
        {
            var posiblesRutas = new[]
            {
                Path.Combine(Directory.GetCurrentDirectory(), ".env"),
                Path.Combine(Directory.GetCurrentDirectory(), "EventiaWeb", ".env"),
                Path.Combine(AppContext.BaseDirectory, ".env"),
                Path.Combine(AppContext.BaseDirectory, "..", "..", "..", ".env"),
                Path.Combine(AppContext.BaseDirectory, "..", "..", "..", "..", ".env")
            };

            foreach (var ruta in posiblesRutas)
            {
                if (File.Exists(ruta))
                {
                    foreach (var line in File.ReadAllLines(ruta))
                    {
                        var trimmed = line.Trim();
                        if (trimmed.StartsWith("GEMINI_API_KEY=", StringComparison.OrdinalIgnoreCase))
                        {
                            var val = trimmed.Substring("GEMINI_API_KEY=".Length).Trim().Trim('"', '\'');
                            if (!string.IsNullOrWhiteSpace(val)) return val;
                        }
                    }
                }
            }
        }
        catch
        {
            // Ignorado por seguridad
        }

        return null;
    }
}

