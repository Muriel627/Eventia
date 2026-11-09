using System.Text.Json;
using System.Text.Json.Serialization;
using EventiaWeb.Models;

namespace EventiaWeb.Services;

/// <summary>
/// Asistente de IA para Actas de Recepción (Entrada) y Devolución (Salida).
/// - En Recepción: Permite al Organizador o Administrador escribir una nota en lenguaje natural
///   y la IA autocompleta el formulario, estados de inventario y observaciones formales.
/// - En Salida: Permite a la Autoridad o Administrador ingresar notas de inspección física.
///   La IA evalúa el estado del espacio, compara con la entrada y sugiere un veredicto de 0 a 5 estrellas
///   con visto bueno, sujeto a revisión y control humano antes de firmar.
/// </summary>
public class AsistenteIaActasService
{
    private readonly GeminiEventosService _geminiService;
    private readonly HttpClient _httpClient;
    private readonly IConfiguration _configuration;
    private readonly ILogger<AsistenteIaActasService> _logger;

    public AsistenteIaActasService(
        GeminiEventosService geminiService,
        HttpClient httpClient,
        IConfiguration configuration,
        ILogger<AsistenteIaActasService> logger)
    {
        _geminiService = geminiService;
        _httpClient = httpClient;
        _configuration = configuration;
        _logger = logger;
    }

    public class ResultadoRecepcionIa
    {
        public string EstadoEspacio { get; set; } = "BUENO"; // BUENO, REGULAR, MALO
        public bool MobiliarioCompleto { get; set; } = true;
        public string ObservacionesEntrega { get; set; } = "";
        public string? ResponsableRecepcionSugerido { get; set; }
        public List<ItemInventarioModificadoIa> ItemsModificados { get; set; } = new();
        public string ResumenIa { get; set; } = "";
    }

    public class ItemInventarioModificadoIa
    {
        public int IdItem { get; set; }
        public string Nombre { get; set; } = "";
        public int? CantidadVerificada { get; set; }
        public string Estado { get; set; } = "DISPONIBLE"; // DISPONIBLE, DANIADO, EN_MANTENIMIENTO
        public string Observacion { get; set; } = "";
    }

    public class ResultadoSalidaIa
    {
        public string EstadoEspacioFinal { get; set; } = "BUENO";
        public string EstadoEquipamientoFinal { get; set; } = "Mobiliario y equipos devueltos en orden";
        public bool HuboDanios { get; set; }
        public string DetalleDanios { get; set; } = "";
        public int PuntajeSugerido { get; set; } = 5; // 0 a 5 estrellas
        public bool VistadoSugerido { get; set; } = true;
        public string VeredictoIa { get; set; } = "";
        public List<ItemInventarioModificadoIa> ItemsModificados { get; set; } = new();
    }

    // =========================================================================
    // 1. ASISTENTE IA PARA ACTA DE RECEPCIÓN (ENTRADA)
    // =========================================================================
    public async Task<ResultadoRecepcionIa> ProcesarRecepcionConIaAsync(
        string textoContexto,
        EventoVM evento,
        List<ItemActaInventarioVM> inventarioBase)
    {
        if (string.IsNullOrWhiteSpace(textoContexto))
        {
            return new ResultadoRecepcionIa
            {
                ResumenIa = "Por favor ingresa notas u observaciones sobre cómo estás recibiendo el espacio."
            };
        }

        // Si Gemini está configurado, intentamos usar el LLM real
        if (_geminiService.TieneApiKeyConfigurada)
        {
            try
            {
                var promptSistema = """
                    Eres un asistente administrativo de la Pontificia Universidad Católica del Perú (PUCP).
                    Tu tarea es convertir notas informales de entrega de un espacio físico en un Acta de Recepción formal.
                    Analiza el texto del usuario e inventario disponible y responde ÚNICAMENTE un JSON válido:
                    {
                       "estadoEspacio": "BUENO | REGULAR | MALO",
                       "mobiliarioCompleto": true | false,
                       "observacionesEntrega": "Redacción formal y protocolar para el acta legal.",
                       "responsableRecepcion": "Nombre de la agrupación o persona que recibe si se menciona",
                       "resumenIa": "Explicación breve de lo que se interpretó",
                       "itemsModificados": [
                          {
                             "idItem": 1,
                             "estado": "DISPONIBLE | DANIADO | EN_MANTENIMIENTO",
                             "observacion": "Detalle de falla si corresponde"
                          }
                       ]
                    }
                    """;

                var userPrompt = $"Evento: {evento.Nombre}\nEspacio: {evento.Espacio}\nOrganiza: {evento.Organizador}\nInventario actual: {JsonSerializer.Serialize(inventarioBase.Select(i => new { i.IdItem, i.Nombre, i.CantidadEsperada }))}\n\nNota del usuario:\n\"{textoContexto}\"";
                var jsonRes = await ConsultarGeminiJsonAsync(promptSistema, userPrompt);

                if (jsonRes != null)
                {
                    using var doc = JsonDocument.Parse(jsonRes);
                    var root = doc.RootElement;
                    var res = new ResultadoRecepcionIa
                    {
                        EstadoEspacio = root.TryGetProperty("estadoEspacio", out var e) ? e.GetString() ?? "BUENO" : "BUENO",
                        MobiliarioCompleto = !root.TryGetProperty("mobiliarioCompleto", out var m) || m.GetBoolean(),
                        ObservacionesEntrega = root.TryGetProperty("observacionesEntrega", out var o) ? o.GetString() ?? "" : "",
                        ResponsableRecepcionSugerido = root.TryGetProperty("responsableRecepcion", out var r) ? r.GetString() : null,
                        ResumenIa = root.TryGetProperty("resumenIa", out var ri) ? ri.GetString() ?? "Acta autocompletada con IA." : "Acta autocompletada con IA."
                    };

                    if (root.TryGetProperty("itemsModificados", out var itemsArray) && itemsArray.ValueKind == JsonValueKind.Array)
                    {
                        foreach (var it in itemsArray.EnumerateArray())
                        {
                            res.ItemsModificados.Add(new ItemInventarioModificadoIa
                            {
                                IdItem = it.TryGetProperty("idItem", out var id) ? id.GetInt32() : 0,
                                Estado = it.TryGetProperty("estado", out var st) ? st.GetString() ?? "DISPONIBLE" : "DISPONIBLE",
                                Observacion = it.TryGetProperty("observacion", out var ob) ? ob.GetString() ?? "" : ""
                            });
                        }
                    }

                    return res;
                }
            }
            catch (Exception ex)
            {
                _logger.LogWarning("Error consultando Gemini para recepción: {Message}", ex.Message);
            }
        }

        // Fallback: Motor local de procesamiento de lenguaje natural
        await Task.Delay(350);
        return ProcesarRecepcionLocal(textoContexto, evento, inventarioBase);
    }

    private static ResultadoRecepcionIa ProcesarRecepcionLocal(
        string texto,
        EventoVM evento,
        List<ItemActaInventarioVM> inventarioBase)
    {
        var norm = texto.ToLowerInvariant();
        var res = new ResultadoRecepcionIa();

        bool mencionaCritico = norm.Contains("mrd") || norm.Contains("mierda") || norm.Contains("porqueria") ||
                               norm.Contains("asco") || norm.Contains("inutilizable") || norm.Contains("inoperativo") ||
                               norm.Contains("destrozado") || norm.Contains("quemado") || norm.Contains("todo mal") ||
                               norm.Contains("ta todo mal") || norm.Contains("pesimo") || norm.Contains("pésimo");

        bool mencionaFallas = mencionaCritico || norm.Contains("no prende") || norm.Contains("no funciona") || norm.Contains("falla") ||
                              norm.Contains("dañado") || norm.Contains("danado") || norm.Contains("roto") ||
                              norm.Contains("mal estado") || norm.Contains("falta");

        res.EstadoEspacio = mencionaCritico ? "MALO" : mencionaFallas ? "REGULAR" : "BUENO";
        res.MobiliarioCompleto = !mencionaCritico && !(norm.Contains("falta") || norm.Contains("incompleto") || norm.Contains("faltante"));

        // Redacción formal de observaciones
        if (mencionaCritico)
        {
            res.ObservacionesEntrega = $"Constancia de recepción observada: el espacio se recibe en estado crítico/deficiente reportado por la agrupación: \"{texto.Trim()}\". No se asume responsabilidad por anomalías preexistentes.";
            res.ResumenIa = "La IA detectó condiciones críticas en la entrega del espacio (Estado: MALO). Se redactó la constancia formal de descargo.";
        }
        else if (mencionaFallas)
        {
            res.ObservacionesEntrega = $"Se deja constancia en la recepción de la sala {evento.Espacio}: el espacio se recibe con observaciones previas reportadas por la agrupación. Detalle reportado: \"{texto.Trim()}\".";
            res.ResumenIa = "La IA detectó observaciones en el equipamiento. Se marcaron los ítems con fallas preexistentes para proteger al organizador.";
        }
        else
        {
            res.ObservacionesEntrega = $"Se recibe el espacio {evento.Espacio} en conformidad, con equipamiento y mobiliario acorde al aforo programado ({evento.Capacidad} personas). Sin novedades preexistentes.";
            res.ResumenIa = "La IA verificó que el espacio se recibe en óptimas condiciones generales.";
        }

        // Revisión de ítems de inventario
        foreach (var it in inventarioBase)
        {
            var itNombreNorm = it.Nombre.ToLowerInvariant();
            if (norm.Contains("proyector") && (itNombreNorm.Contains("proyector") || itNombreNorm.Contains("multimedia")))
            {
                if (norm.Contains("no prende") || norm.Contains("falla") || norm.Contains("no funciona") || norm.Contains("dañado"))
                {
                    res.ItemsModificados.Add(new ItemInventarioModificadoIa
                    {
                        IdItem = it.IdItem,
                        Nombre = it.Nombre,
                        Estado = "DANIADO",
                        Observacion = "Se detectó que no enciende al momento de la entrega inicial."
                    });
                }
            }
            else if (norm.Contains("microfono") && itNombreNorm.Contains("microfono"))
            {
                if (norm.Contains("sin pilas") || norm.Contains("no funciona") || norm.Contains("falta"))
                {
                    res.ItemsModificados.Add(new ItemInventarioModificadoIa
                    {
                        IdItem = it.IdItem,
                        Nombre = it.Nombre,
                        Estado = "DANIADO",
                        Observacion = "Observado con fallas en la entrega inicial."
                    });
                }
            }
        }

        res.ResumenIa = mencionaFallas
            ? "La IA detectó observaciones en el equipamiento. Se marcaron los ítems con fallas preexistentes para proteger al organizador."
            : "La IA verificó que el espacio se recibe en óptimas condiciones generales.";

        return res;
    }

    // =========================================================================
    // 2. ASISTENTE IA PARA EVALUACIÓN Y CALIFICACIÓN DE SALIDA (DEVOLUCIÓN)
    // =========================================================================
    public async Task<ResultadoSalidaIa> EvaluarSalidaConIaAsync(
        string informeSalida,
        EventoVM evento,
        ActaRecepcionVM? actaEntrada,
        List<ItemActaInventarioVM> inventarioSalida)
    {
        if (string.IsNullOrWhiteSpace(informeSalida))
        {
            return new ResultadoSalidaIa
            {
                VeredictoIa = "Por favor ingresa las notas o informe de inspección de la autoridad para que la IA sugiera una calificación."
            };
        }

        if (_geminiService.TieneApiKeyConfigurada)
        {
            try
            {
                var promptSistema = """
                    Eres el auditor de control de infraestructura de la Pontificia Universidad Católica del Perú (PUCP).
                    Tu tarea es evaluar objetivamente el estado en que un organizador devuelve un espacio del campus.
                    CRITERIOS DE CALIFICACIÓN (0 a 5 estrellas):
                    - Si el usuario expresa disgusto, quejas, malas palabras, jerga de molestia o indica que todo está mal (ej. "todo una mrd", "un asco", "horrible", "pésimo", "todo mal", "desastre"):
                      * estadoEspacioFinal: "MALO"
                      * huboDanios: true
                      * detalleDanios: "Reporte de inspección sumamente desfavorable."
                      * puntajeSugerido: 0 (o máximo 1)
                      * vistadoSugerido: false
                      * veredictoIa: "Reporte de inspección crítico o desfavorable (0/5 estrellas). Visto bueno suspendido."
                    - 5 estrellas: Espacio devuelto limpio, puntual y sin daños nuevos.
                    - 4 estrellas: Falta leve de orden o limpieza menor sin daños a bienes.
                    - 3 estrellas: Desorden evidente, basura acumulada o demora significativa en la entrega.
                    - 1 a 2 estrellas: Daños materiales provocados, rotura de equipos o bienes faltantes.
                    - 0 estrellas: Daño crítico severo, destrucción intencional, siniestro o pérdida total de equipos.
                    - Visto bueno: Otorgar 'true' si el puntaje es >= 3 y no hubo negligencia grave; 'false' si hubo daños graves (0-2 estrellas).
                    IMPORTANTE: Compara con el acta de entrada. Si un equipo ya venía dañado antes del evento (ej. proyector que no prende), NO penalices al organizador por ese equipo.
                    Responde ÚNICAMENTE un JSON válido:
                    {
                       "estadoEspacioFinal": "BUENO | REGULAR | MALO",
                       "estadoEquipamientoFinal": "Resumen conciso del equipamiento",
                       "huboDanios": true | false,
                       "detalleDanios": "Descripción de daños nuevos si los hubo",
                       "puntajeSugerido": 0, // entero de 0 a 5
                       "vistadoSugerido": true,
                       "veredictoIa": "Explicación concisa y justificación de las estrellas sugeridas indicando si se consideraron fallas preexistentes."
                    }
                    """;

                var userPrompt = $"Evento: {evento.Nombre}\nOrganizador: {evento.Organizador}\nEspacio: {evento.Espacio}\nActa Entrada previa: {(actaEntrada != null ? $"Estado previo: {actaEntrada.EstadoEspacio}. Observaciones entrada: {actaEntrada.ObservacionesEntrega}" : "Sin acta de entrada registrada")}\n\nInforme de inspección de salida:\n\"{informeSalida}\"";
                var jsonRes = await ConsultarGeminiJsonAsync(promptSistema, userPrompt);

                if (jsonRes != null)
                {
                    using var doc = JsonDocument.Parse(jsonRes);
                    var root = doc.RootElement;
                    return new ResultadoSalidaIa
                    {
                        EstadoEspacioFinal = root.TryGetProperty("estadoEspacioFinal", out var ef) ? ef.GetString() ?? "BUENO" : "BUENO",
                        EstadoEquipamientoFinal = root.TryGetProperty("estadoEquipamientoFinal", out var eq) ? eq.GetString() ?? "" : "",
                        HuboDanios = root.TryGetProperty("huboDanios", out var hd) && hd.GetBoolean(),
                        DetalleDanios = root.TryGetProperty("detalleDanios", out var dd) ? dd.GetString() ?? "" : "",
                        PuntajeSugerido = root.TryGetProperty("puntajeSugerido", out var ps) ? ps.GetInt32() : 5,
                        VistadoSugerido = !root.TryGetProperty("vistadoSugerido", out var vs) || vs.GetBoolean(),
                        VeredictoIa = root.TryGetProperty("veredictoIa", out var vi) ? vi.GetString() ?? "" : ""
                    };
                }
            }
            catch (Exception ex)
            {
                _logger.LogWarning("Error consultando Gemini para salida: {Message}", ex.Message);
            }
        }

        // Fallback: Motor local de evaluación
        await Task.Delay(400);
        return EvaluarSalidaLocal(informeSalida, evento, actaEntrada, inventarioSalida);
    }

    private static ResultadoSalidaIa EvaluarSalidaLocal(
        string texto,
        EventoVM evento,
        ActaRecepcionVM? actaEntrada,
        List<ItemActaInventarioVM> inventarioSalida)
    {
        var norm = texto.ToLowerInvariant().Trim();
        var res = new ResultadoSalidaIa();

        // 1. Detectar actos de vandalismo, grafitis, rayaduras o destrozos múltiples
        bool esVandalismoODestruccion = norm.Contains("grafiti") || norm.Contains("graffiti") ||
                                        norm.Contains("rayad") || norm.Contains("rayar") || norm.Contains("rayo") ||
                                        norm.Contains("pinta") || norm.Contains("taggeo") ||
                                        (norm.Contains("romp") && (norm.Contains("proyector") || norm.Contains("silla") || norm.Contains("mesa"))) ||
                                        (norm.Contains("rot") && (norm.Contains("silla") || norm.Contains("pared") || norm.Contains("mesa") || norm.Contains("butaca"))) ||
                                        norm.Contains("destroz") || norm.Contains("destru") || norm.Contains("vandal");

        // 2. Detectar expresiones de extremo disgusto, quejas, insultos, malas palabras o "todo mal"
        bool esNegativoExtremo = esVandalismoODestruccion ||
                                 norm.Contains("mrd") || norm.Contains("mierda") || norm.Contains("porqueria") ||
                                 norm.Contains("porquería") || norm.Contains("asco") || norm.Contains("inutilizable") ||
                                 norm.Contains("inoperable") || norm.Contains("perdida total") || norm.Contains("pérdida total") ||
                                 norm.Contains("quemado") || norm.Contains("arruinado") || norm.Contains("desastre") ||
                                 norm.Contains("caos") || norm.Contains("pesimo") || norm.Contains("pésimo") ||
                                 norm.Contains("horrible") || norm.Contains("terrible") || norm.Contains("todo mal") ||
                                 norm.Contains("esta mal") || norm.Contains("ta mal") || norm.Contains("ta todo mal") ||
                                 norm.Contains("muy mal") || norm.Contains("asqueroso") || norm.Contains("una mrd") ||
                                 norm.Contains("una cagada");

        // 3. Detectar daños y roturas materiales individuales
        bool daniosGraves = esNegativoExtremo || norm.Contains("romp") || norm.Contains("rot") ||
                            norm.Contains("dañ") || norm.Contains("dan") || norm.Contains("malogr") ||
                            norm.Contains("perdio") || norm.Contains("falta") || norm.Contains("quemo") ||
                            norm.Contains("desaparecido") || norm.Contains("mal estado");

        // 4. Detectar suciedad, desorden o retraso menor
        bool suciedadODesorden = norm.Contains("sucio") || norm.Contains("basura") || norm.Contains("mancha") ||
                                 norm.Contains("desorden") || norm.Contains("desacomodado") || norm.Contains("demora");

        // 5. Detectar cumplimiento positivo explícito
        bool esPositivoClaro = norm.Contains("limpio") || norm.Contains("orden") || norm.Contains("conforme") ||
                               norm.Contains("excelente") || norm.Contains("bueno") || norm.Contains("perfecto") ||
                               norm.Contains("impecable") || norm.Contains("sin problemas") || norm.Contains("todo bien") ||
                               norm.Contains("a tiempo") || norm.Contains("en orden");

        // 6. Cruzar con Acta de Entrada para verificar si la falla era preexistente
        // Si hay vandalismo, grafitis o rotura de sillas/paredes, NO se excusa por preexistencia.
        bool fallaEraPreexistente = false;
        string motivoFallaPreexistente = "";
        if (actaEntrada != null && !esVandalismoODestruccion && !esNegativoExtremo)
        {
            var obsEntradaNorm = (actaEntrada.ObservacionesEntrega ?? "").ToLowerInvariant();
            if (norm.Contains("proyector") && (obsEntradaNorm.Contains("proyector") || obsEntradaNorm.Contains("prende")))
            {
                fallaEraPreexistente = true;
                motivoFallaPreexistente = "la falla en el proyector multimedia";
            }
            else if (norm.Contains("cable") && obsEntradaNorm.Contains("cable"))
            {
                fallaEraPreexistente = true;
                motivoFallaPreexistente = "el desgaste o falla de cables";
            }
            else if (norm.Contains("microfono") && obsEntradaNorm.Contains("microfono"))
            {
                fallaEraPreexistente = true;
                motivoFallaPreexistente = "el estado del micrófono";
            }

            // También revisar si en el inventario del acta de recepción ya estaba marcado como dañado
            if (!fallaEraPreexistente && actaEntrada.Inventario != null)
            {
                var itemDaniado = actaEntrada.Inventario.FirstOrDefault(i => i.Estado == "DANIADO" && norm.Contains(i.Nombre.ToLowerInvariant()));
                if (itemDaniado != null)
                {
                    fallaEraPreexistente = true;
                    motivoFallaPreexistente = itemDaniado.Nombre;
                }
            }
        }

        if (esVandalismoODestruccion)
        {
            res.EstadoEspacioFinal = "MALO";
            res.HuboDanios = true;
            res.DetalleDanios = $"Vandalismo y daños materiales severos reportados en la entrega: {texto.Trim()}";
            res.PuntajeSugerido = 0;
            res.VistadoSugerido = false;
            res.VeredictoIa = $"Vandalismo y daños severos en el recinto (0/5 estrellas): equipos rotos, paredes rayadas con grafitis y sillas dañadas. Visto bueno denegado.";
            res.EstadoEquipamientoFinal = "Instalaciones y mobiliario con daños severos por vandalismo y roturas.";
        }
        else if (esNegativoExtremo)
        {
            res.EstadoEspacioFinal = "MALO";
            res.HuboDanios = true;
            res.DetalleDanios = $"Reporte de inspección sumamente desfavorable: \"{texto.Trim()}\".";
            res.PuntajeSugerido = 0;
            res.VistadoSugerido = false;
            res.VeredictoIa = $"Reporte de inspección crítico o desfavorable (0/5 estrellas). Se detectó inconformidad grave en el estado del espacio. Visto bueno suspendido.";
            res.EstadoEquipamientoFinal = "Equipamiento e instalaciones reportados en estado crítico.";
        }
        else if (daniosGraves && !fallaEraPreexistente)
        {
            res.EstadoEspacioFinal = "MALO";
            res.HuboDanios = true;
            res.DetalleDanios = $"Se detectaron afectaciones materiales en la inspección de cierre: {texto.Trim()}";
            res.PuntajeSugerido = 1;
            res.VistadoSugerido = false;
            res.VeredictoIa = $"Se detectaron daños materiales no preexistentes atribuibles al evento (1/5 estrellas). Visto bueno suspendido.";
            res.EstadoEquipamientoFinal = "Equipamiento devuelto con observaciones de daño.";
        }
        else if (suciedadODesorden)
        {
            res.EstadoEspacioFinal = "REGULAR";
            res.HuboDanios = false;
            res.PuntajeSugerido = 4;
            res.VistadoSugerido = true;
            res.VeredictoIa = $"El espacio se entregó sin daños estructurales graves, pero con detalles de limpieza u orden menores (4/5 estrellas).";
            res.EstadoEquipamientoFinal = "Mobiliario y equipos operativos con desorden o suciedad menor.";
        }
        else if (fallaEraPreexistente)
        {
            res.EstadoEspacioFinal = "BUENO";
            res.HuboDanios = false;
            res.PuntajeSugerido = 5;
            res.VistadoSugerido = true;
            res.VeredictoIa = $"Espacio devuelto en orden. La observación de {motivoFallaPreexistente} ya figuraba en la entrega inicial, por lo que NO penaliza (5/5 estrellas).";
            res.EstadoEquipamientoFinal = "Mobiliario y equipos devueltos en orden (se excluye falla preexistente de entrada).";
        }
        else if (esPositivoClaro)
        {
            res.EstadoEspacioFinal = "BUENO";
            res.HuboDanios = false;
            res.PuntajeSugerido = 5;
            res.VistadoSugerido = true;
            res.VeredictoIa = $"Excelente cumplimiento: el espacio fue devuelto limpio, puntual y conforme (5/5 estrellas).";
            res.EstadoEquipamientoFinal = "Mobiliario y equipos devueltos en orden y operativos.";
        }
        else
        {
            // Caso neutro / ambiguo: REGULAR (3 estrellas), NUNCA 5 estrellas si no se confirma conformidad
            res.EstadoEspacioFinal = "REGULAR";
            res.HuboDanios = false;
            res.PuntajeSugerido = 3;
            res.VistadoSugerido = true;
            res.VeredictoIa = $"Notas de inspección generales o no concluyentes (3/5 estrellas). Requiere revisión de la autoridad.";
            res.EstadoEquipamientoFinal = "Equipamiento e instalaciones sin reporte explícito de conformidad.";
        }

        return res;
    }

    private async Task<string?> ConsultarGeminiJsonAsync(string systemPrompt, string userPrompt)
    {
        var apiKey = _geminiService.ObtenerApiKey();
        if (string.IsNullOrWhiteSpace(apiKey)) return null;

        var requestBody = new
        {
            system_instruction = new { parts = new[] { new { text = systemPrompt } } },
            contents = new[] { new { parts = new[] { new { text = userPrompt } } } },
            generationConfig = new { temperature = 0.1, responseMimeType = "application/json" },
            safetySettings = new[]
            {
                new { category = "HARM_CATEGORY_HARASSMENT", threshold = "BLOCK_NONE" },
                new { category = "HARM_CATEGORY_HATE_SPEECH", threshold = "BLOCK_NONE" },
                new { category = "HARM_CATEGORY_SEXUALLY_EXPLICIT", threshold = "BLOCK_NONE" },
                new { category = "HARM_CATEGORY_DANGEROUS_CONTENT", threshold = "BLOCK_NONE" }
            }
        };

        var modelos = new[] { "gemini-3.5-flash-lite", "gemini-3.8-flash" };
        string? respStr = null;

        foreach (var mod in modelos)
        {
            var url = $"https://generativelanguage.googleapis.com/v1beta/models/{mod}:generateContent?key={apiKey}";
            var content = new StringContent(JsonSerializer.Serialize(requestBody), System.Text.Encoding.UTF8, "application/json");

            using var cts = new CancellationTokenSource(TimeSpan.FromSeconds(10));
            try
            {
                var response = await _httpClient.PostAsync(url, content, cts.Token);
                if (response.IsSuccessStatusCode)
                {
                    respStr = await response.Content.ReadAsStringAsync();
                    _logger.LogInformation("Consulta exitosa a Gemini LLM Cloud ({Model}) para Actas.", mod);
                    break;
                }
                else
                {
                    _logger.LogWarning("Gemini modelo {Model} respondió {StatusCode} para actas.", mod, response.StatusCode);
                }
            }
            catch (Exception ex)
            {
                _logger.LogWarning("Intento con {Model} en actas falló: {Message}", mod, ex.Message);
            }
        }

        if (string.IsNullOrEmpty(respStr)) return null;
        using var doc = JsonDocument.Parse(respStr);
        var root = doc.RootElement;
        if (root.TryGetProperty("candidates", out var candidates) &&
            candidates.GetArrayLength() > 0 &&
            candidates[0].TryGetProperty("content", out var contentElem) &&
            contentElem.TryGetProperty("parts", out var parts) &&
            parts.GetArrayLength() > 0 &&
            parts[0].TryGetProperty("text", out var textElem))
        {
            return textElem.GetString();
        }

        return null;
    }
}
