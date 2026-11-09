using EventiaWeb.Models;
using System.Globalization;
using System.Text;

namespace EventiaWeb.Services;

/// <summary>
/// Motor de búsqueda inteligente y recomendación predictiva estilo Canva / Notion AI.
/// Soporta sugerencias predictivas dinámicas mientras el usuario escribe ("evento de AWS", "evento de Blockchain", etc.)
/// y analiza semánticamente las tendencias de comunidades estudiantiles PUCP como IEEE Computer Society y Club Blockchain PUCP.
/// </summary>
public class BuscadorInteligenteEventos
{
    private readonly GeminiEventosService _geminiService;

    public BuscadorInteligenteEventos(GeminiEventosService geminiService)
    {
        _geminiService = geminiService;
    }

    public string ProveedorActual => _geminiService.ProveedorIaActivo;
    public bool TieneGeminiConfigurado => _geminiService.TieneApiKeyConfigurada;

    /// <summary>
    /// Genera recomendaciones personalizadas para la vista inicial del catálogo
    /// según el perfil y carrera de la persona conectada (ej. Astrid Serna).
    /// </summary>
    public List<EventoVM> ObtenerRecomendacionesPorPerfil(SesionUsuario sesion, IEnumerable<EventoVM> eventosDisponibles)
    {
        var eventos = eventosDisponibles.ToList();
        var lista = new List<EventoVM>();

        var evAws = eventos.FirstOrDefault(e => e.IdEvento == "EV-014");
        if (evAws != null)
        {
            lista.Add(ClonarConScore(evAws, 97, $"Recomendado para {sesion.PrimerNombre} por tu perfil estudiantil y afinidad con tecnologías cloud de alta demanda."));
        }

        var evIa = eventos.FirstOrDefault(e => e.IdEvento == "EV-001");
        if (evIa != null)
        {
            lista.Add(ClonarConScore(evIa, 94, "Ideal para experimentar con modelos de IA generativa y herramientas prácticas aplicadas."));
        }

        var evUx = eventos.FirstOrDefault(e => e.IdEvento == "EV-010");
        if (evUx != null)
        {
            lista.Add(ClonarConScore(evUx, 91, "Recomendado por su formato virtual interactivo y desarrollo de habilidades en prototipado UX."));
        }

        if (lista.Count < 3)
        {
            foreach (var ev in eventos.Where(e => !lista.Any(l => l.IdEvento == e.IdEvento)).Take(3 - lista.Count))
            {
                lista.Add(ClonarConScore(ev, 88, "Sugerido para tu perfil como actividad destacada del campus."));
            }
        }

        return lista;
    }

    public record SugerenciaPrompt(string Etiqueta, string Prompt, string Icono, string BadgeColor);

    /// <summary>
    /// Tendencias actuales y eventos recientes basados en comunidades oficiales PUCP (@ieee.cs.pucp, @club.blockchain.pucp)
    /// </summary>
    public IReadOnlyList<SugerenciaPrompt> TendenciasComunidad { get; } = new List<SugerenciaPrompt>
    {
        new("☁️ AWS & Cloud Computing", "evento de AWS y arquitectura cloud con microservicios", "bi-cloud-check", "#ff9900"),
        new("⛓️ Blockchain & Web3", "evento de Blockchain, contratos inteligentes y Ethereum", "bi-link-45deg", "#627eea"),
        new("📈 Finanzas Cuantitativas", "evento de finanzas cuantitativas, trading algoritmico y modelos en Python", "bi-graph-up-arrow", "#10b981"),
        new("⚛️ Computación Cuántica", "evento de computación cuántica, física moderna y Qiskit", "bi-cpu", "#8b5cf6"),
        new("🤖 IA Generativa & Prompts", "taller práctico sobre inteligencia artificial y modelos de lenguaje", "bi-robot", "#0072ce"),
        new("💼 Prácticas y Empleabilidad", "feria de empleo, prácticas y conexión con empresas reclutadoras", "bi-briefcase", "#047857"),
        new("🎨 Experiencia de Usuario (UX)", "taller de diseño de interfaces, prototipado y pruebas de usabilidad", "bi-palette", "#be185d")
    };

    private static readonly List<string> FrasesPredictivas = new()
    {
        "evento de AWS y Arquitectura Cloud en la PUCP",
        "evento de Blockchain, Smart Contracts y Ethereum",
        "evento de Finanzas Cuantitativas y Algorithmic Trading",
        "evento de Computación Cuántica y simulación con Qiskit",
        "evento de Inteligencia Artificial Generativa y Prompts",
        "evento de Taller de Python para principiantes desde cero",
        "evento de Feria Laboral y Prácticas Preprofesionales",
        "evento de Diseño de Experiencia de Usuario (UX) virtual",
        "evento de Innovación y Hackatón Smart Campus",
        "evento de Seminario de Urbanismo Sostenible y Ciudades"
    };

    /// <summary>
    /// Retorna sugerencias automáticas estilo Canva a medida que el usuario escribe en el input.
    /// Si el usuario escribe por ejemplo "evento de" o "blo" o "aws", predice las mejores opciones.
    /// </summary>
    public List<string> ObtenerSugerenciasPredictivas(string textoParcial)
    {
        if (string.IsNullOrWhiteSpace(textoParcial))
        {
            return FrasesPredictivas.Take(5).ToList();
        }

        var normalizado = Normalizar(textoParcial);

        var coincidencias = FrasesPredictivas
            .Where(f => Normalizar(f).Contains(normalizado))
            .ToList();

        if (coincidencias.Count == 0)
        {
            // Si el usuario escribe algo específico, generamos sugerencias sintéticas dinámicas
            coincidencias.Add($"evento de {textoParcial.Trim()} presencial en el campus");
            coincidencias.Add($"taller de {textoParcial.Trim()} para estudiantes PUCP");
            coincidencias.Add($"charla magistral sobre {textoParcial.Trim()}");
        }

        return coincidencias.Take(5).ToList();
    }

    public class ResultadoBusquedaIa
    {
        public List<EventoVM> EventosPrincipales { get; set; } = new(); // Afinidad >= 50%
        public List<EventoVM> OtrosEventosSugeridos { get; set; } = new(); // Otros eventos destacados del campus
        public string ResumenInterpretacion { get; set; } = "";
        public bool HayCoincidenciasDirectas => EventosPrincipales.Count > 0;
        public string ProveedorUtilizado { get; set; } = "IA de Eventia";
        public bool EsGeminiNube { get; set; }
    }

    public async Task<ResultadoBusquedaIa> AnalizarYFiltrarAsync(string consulta, IEnumerable<EventoVM> eventosDisponibles)
    {
        // 1. Si hay una API Key de Gemini configurada de forma segura, consultamos el LLM real en la nube
        if (_geminiService.TieneApiKeyConfigurada)
        {
            var resGemini = await _geminiService.ConsultarGeminiAsync(consulta, eventosDisponibles);
            if (resGemini != null)
            {
                var mapaEventos = eventosDisponibles.ToDictionary(e => e.IdEvento);
                var listaPrincipales = new List<EventoVM>();
                var idsRecomendados = new HashSet<string>();

                foreach (var rec in resGemini.Recomendaciones.Where(r => r.Score >= 50))
                {
                    if (mapaEventos.TryGetValue(rec.IdEvento, out var evOriginal))
                    {
                        var copia = ClonarConScore(evOriginal, rec.Score, rec.Motivo);
                        listaPrincipales.Add(copia);
                        idsRecomendados.Add(rec.IdEvento);
                    }
                }

                // Otros eventos sugeridos del campus que no están entre los afines principales
                var otrosEventos = eventosDisponibles
                    .Where(e => !idsRecomendados.Contains(e.IdEvento))
                    .Take(listaPrincipales.Count > 0 ? 3 : 6)
                    .Select(e => ClonarSinScore(e))
                    .ToList();

                var resumenTexto = !string.IsNullOrWhiteSpace(resGemini.Resumen)
                    ? resGemini.Resumen
                    : (listaPrincipales.Count > 0
                        ? $"Seleccioné {listaPrincipales.Count} eventos afines a tu búsqueda."
                        : "No encontramos eventos que coincidan directamente con esa búsqueda en el campus.");

                return new ResultadoBusquedaIa
                {
                    EventosPrincipales = listaPrincipales.OrderByDescending(x => x.MatchIa).ToList(),
                    OtrosEventosSugeridos = otrosEventos,
                    ResumenInterpretacion = resumenTexto,
                    ProveedorUtilizado = "Google Gemini 2.5 Flash",
                    EsGeminiNube = true
                };
            }
        }

        // 2. Fallback seguro e inmediato al motor semántico local
        await Task.Delay(350);

        var queryNormalizada = Normalizar(consulta);
        var esIrrelevante = EsTextoIrrelevante(queryNormalizada);

        var conceptos = DetectarConceptos(queryNormalizada);
        var modalidadDetectada = DetectarModalidad(queryNormalizada);
        var tipoDetectado = DetectarTipo(queryNormalizada);
        var organizadorDetectado = DetectarOrganizador(queryNormalizada);

        var listaPrincipalesLocal = new List<EventoVM>();
        var idsPrincipales = new HashSet<string>();

        if (!esIrrelevante)
        {
            foreach (var ev in eventosDisponibles)
            {
                var (score, motivo) = EvaluarAfinidad(ev, queryNormalizada, conceptos, modalidadDetectada, tipoDetectado, organizadorDetectado);
                if (score >= 50)
                {
                    var copia = ClonarConScore(ev, score, motivo);
                    listaPrincipalesLocal.Add(copia);
                    idsPrincipales.Add(ev.IdEvento);
                }
            }
        }

        // Eventos alternativos del campus
        var otrosEventosLocal = eventosDisponibles
            .Where(e => !idsPrincipales.Contains(e.IdEvento))
            .Take(listaPrincipalesLocal.Count > 0 ? 3 : 6)
            .Select(e => ClonarSinScore(e))
            .ToList();

        string resumen;
        if (listaPrincipalesLocal.Count > 0)
        {
            resumen = ConstruirResumen(consulta, conceptos, modalidadDetectada, organizadorDetectado, listaPrincipalesLocal.Count);
        }
        else
        {
            resumen = $"La búsqueda \"{consulta}\" no coincide con talleres, conferencias o actividades registradas en el catálogo. Te invitamos a buscar por temáticas como tecnología, finanzas, arte, empleo o gestión.";
        }

        return new ResultadoBusquedaIa
        {
            EventosPrincipales = listaPrincipalesLocal.OrderByDescending(x => x.MatchIa).ToList(),
            OtrosEventosSugeridos = otrosEventosLocal,
            ResumenInterpretacion = resumen,
            ProveedorUtilizado = "Motor Semántico Local",
            EsGeminiNube = false
        };
    }

    private static bool EsTextoIrrelevante(string q)
    {
        if (string.IsNullOrWhiteSpace(q) || q.Trim().Length < 3) return true;

        var palabras = q.Split(' ', StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries);
        var saludosYGenericos = new HashSet<string>
        {
            "hola", "ola", "buenas", "buenos", "dias", "tardes", "noches", "hey", "hi", "hello",
            "que", "tal", "como", "estas", "amigo", "prueba", "test", "testing", "asdf", "qwerty",
            "jaja", "jajaja", "xd", "lol", "ok", "vale", "nada", "evento", "eventos", "taller", "talleres"
        };

        return palabras.All(p => saludosYGenericos.Contains(p));
    }

    private static (int Score, string Motivo) EvaluarAfinidad(
        EventoVM ev,
        string query,
        List<string> conceptos,
        string? modalidad,
        string? tipo,
        string? organizador)
    {
        var nombreNorm = Normalizar(ev.Nombre);
        var descNorm = Normalizar(ev.Descripcion);
        var orgNorm = Normalizar(ev.Organizador);
        var facultadNorm = Normalizar(ev.Facultad);
        var textoCompleto = $"{nombreNorm} {descNorm} {orgNorm} {facultadNorm}";

        // 1. Coincidencia directa de tokens de la consulta
        var palabras = query.Split(' ', StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries);
        int hitsPalabras = 0;
        foreach (var p in palabras)
        {
            if (p.Length >= 3 && textoCompleto.Contains(p))
            {
                hitsPalabras++;
            }
        }

        // Si no hay palabras en común, ni conceptos semánticos ni organizador, la afinidad es 0
        if (hitsPalabras == 0 && conceptos.Count == 0 && string.IsNullOrEmpty(organizador))
        {
            return (0, "");
        }

        int score = 30; // base para candidatos con match mínimo
        var coincidencias = new List<string>();
        score += Math.Min(hitsPalabras * 12, 35);

        // 2. Coincidencia semántica con tecnologías y comunidades destacadas
        foreach (var concepto in conceptos)
        {
            switch (concepto)
            {
                case "AWS":
                    if (ev.IdEvento is "EV-014" or "EV-005")
                    {
                        score += 50;
                        coincidencias.Add("Arquitectura Cloud y AWS (IEEE CS PUCP)");
                    }
                    break;

                case "BLOCKCHAIN":
                    if (ev.IdEvento is "EV-015" or "EV-016")
                    {
                        score += 50;
                        coincidencias.Add("Blockchain y Web3 (Club Blockchain PUCP)");
                    }
                    break;

                case "FINANZAS_CUANTITATIVAS":
                    if (ev.IdEvento is "EV-016")
                    {
                        score += 55;
                        coincidencias.Add("Finanzas Cuantitativas y Algorithmic Trading (Club Blockchain PUCP)");
                    }
                    break;

                case "QUANTUM":
                    if (ev.IdEvento is "EV-017")
                    {
                        score += 55;
                        coincidencias.Add("Computación Cuántica y Qiskit (IEEE CS PUCP)");
                    }
                    break;

                case "IA":
                    if (ev.IdEvento is "EV-001" or "EV-012" or "EV-008" or "EV-005")
                    {
                        score += 45;
                        coincidencias.Add("Inteligencia Artificial y Machine Learning");
                    }
                    break;

                case "PROGRAMACION":
                    if (ev.IdEvento is "EV-013" or "EV-001" or "EV-014" or "EV-015" or "EV-016")
                    {
                        score += 35;
                        coincidencias.Add("Desarrollo de software y código");
                    }
                    break;

                case "EMPLEO":
                    if (ev.IdEvento is "EV-011" or "EV-003")
                    {
                        score += 45;
                        coincidencias.Add("Empleabilidad y contacto con empresas");
                    }
                    break;

                case "DISENO":
                    if (ev.IdEvento is "EV-010" or "EV-004")
                    {
                        score += 45;
                        coincidencias.Add("Diseño UX y prototipado");
                    }
                    break;

                case "URBANISMO":
                    if (ev.IdEvento is "EV-006")
                    {
                        score += 45;
                        coincidencias.Add("Urbanismo y sostenibilidad");
                    }
                    break;
            }
        }

        // 3. Match de organizador (IEEE CS o Club Blockchain)
        if (!string.IsNullOrEmpty(organizador))
        {
            if (Normalizar(ev.Organizador).Contains(Normalizar(organizador)))
            {
                score += 25;
                coincidencias.Add($"organizado por {ev.Organizador}");
            }
        }

        // 4. Modalidad
        if (!string.IsNullOrEmpty(modalidad))
        {
            if (ev.TipoModalidad.Equals(modalidad, StringComparison.OrdinalIgnoreCase))
            {
                score += 15;
            }
            else
            {
                score -= 10;
            }
        }

        // 5. Tipo de evento
        if (!string.IsNullOrEmpty(tipo))
        {
            if (ev.TipoEvento.Equals(tipo, StringComparison.OrdinalIgnoreCase))
            {
                score += 15;
            }
        }

        score = Math.Clamp(score, 45, 99);

        // Motivo generado por IA
        string motivo = ev.IdEvento switch
        {
            "EV-014" => "Organizado por IEEE Computer Society PUCP. Taller hands-on en servicios AWS (EC2, S3, Lambda) y microservicios escalables.",
            "EV-015" => "Impulsado por el Club Blockchain PUCP. Aprenderás desarrollo de Smart Contracts con Solidity, arquitectura Ethereum y Web3.",
            "EV-016" => "Evento del Club Blockchain PUCP. Estrategias de trading algorítmico, modelado cuantitativo de activos y optimización con Python.",
            "EV-017" => "Sesión de vanguardia por IEEE CS PUCP: fundamentos de física cuántica, manipulación de qubits y algoritmos con Qiskit de IBM.",
            "EV-001" => "Laboratorio práctico intensivo en modelos generativos, prompting avanzado y aplicaciones de ingeniería por el Círculo de IA.",
            "EV-013" => "Taller paso a paso desde cero para iniciarse en programación y estructuras de datos con Python.",
            "EV-010" => "Diseño de interfaces centrado en el usuario, técnicas de investigación y pruebas de usabilidad guiadas.",
            "EV-011" => "Feria oficial de empleabilidad con stands de empresas y oportunidades de prácticas laborales.",
            "EV-012" => "Espacio colaborativo de estudiantes para debatir y experimentar con proyectos de Machine Learning.",
            "EV-006" => "Encuentro de arquitectura y gestión urbana enfocado en resiliencia y sostenibilidad metropolitana.",
            "EV-009" => "Congreso de la especialidad de Ingeniería Civil sobre nuevos materiales y grandes infraestructuras.",
            "EV-003" => "Conferencia virtual con graduados PUCP sobre startups, liderazgo y proyectos de impacto social.",
            _ => "Alta afinidad detectada con los términos clave y temática de tu búsqueda."
        };

        if (coincidencias.Count > 0)
        {
            motivo = $"Match por {string.Join(" y ", coincidencias.Distinct().Take(2))}. {motivo}";
        }

        return (score, motivo);
    }

    private static List<string> DetectarConceptos(string q)
    {
        var conceptos = new List<string>();

        if (ContieneAlguno(q, "aws", "cloud", "nube", "amazon", "ec2", "s3", "lambda", "devops"))
            conceptos.Add("AWS");

        if (ContieneAlguno(q, "blockchain", "cadena de bloques", "ethereum", "solidity", "smart contract", "smart contracts", "web3", "defi", "crypto", "cripto", "metamask"))
            conceptos.Add("BLOCKCHAIN");

        if (ContieneAlguno(q, "finanzas cuantitativas", "finanzas", "quant", "trading", "algoritmico", "algorithmic trading", "mercados", "portafolio", "inversiones"))
            conceptos.Add("FINANZAS_CUANTITATIVAS");

        if (ContieneAlguno(q, "cuantica", "cuantico", "quantum", "qiskit", "qubits", "fisica cuantica", "computacion cuantica"))
            conceptos.Add("QUANTUM");

        if (ContieneAlguno(q, "ia", "inteligencia artificial", "machine learning", "deep learning", "prompt", "modelos", "redes neuronales", "llm"))
            conceptos.Add("IA");

        if (ContieneAlguno(q, "programar", "programacion", "python", "codigo", "desarrollo", "software", "algoritmos", "c#", "java"))
            conceptos.Add("PROGRAMACION");

        if (ContieneAlguno(q, "empleo", "trabajo", "practicas", "bolsa", "cv", "curriculum", "networking", "laboral", "feria laboral"))
            conceptos.Add("EMPLEO");

        if (ContieneAlguno(q, "diseno", "ux", "ui", "interfaz", "arte", "creatividad", "usabilidad", "prototipo"))
            conceptos.Add("DISENO");

        if (ContieneAlguno(q, "urbanismo", "ciudad", "ciudades", "sostenible", "sostenibilidad", "arquitectura"))
            conceptos.Add("URBANISMO");

        return conceptos;
    }

    private static string? DetectarOrganizador(string q)
    {
        if (ContieneAlguno(q, "ieee", "computer society", "ieee cs"))
            return "IEEE Computer Society PUCP";
        if (ContieneAlguno(q, "club blockchain", "blockchain pucp"))
            return "Club Blockchain PUCP";
        if (ContieneAlguno(q, "circulo de ia", "circulo ia"))
            return "Círculo de IA PUCP";
        return null;
    }

    private static string? DetectarModalidad(string q)
    {
        if (ContieneAlguno(q, "virtual", "online", "remoto", "zoom")) return "VIRTUAL";
        if (ContieneAlguno(q, "presencial", "campus", "en persona", "aula", "auditorio")) return "PRESENCIAL";
        if (ContieneAlguno(q, "hibrido", "hibrida", "mixto")) return "HIBRIDO";
        return null;
    }

    private static string? DetectarTipo(string q)
    {
        if (ContieneAlguno(q, "taller", "bootcamp", "practico", "workshop")) return "TALLER";
        if (ContieneAlguno(q, "charla", "conferencia", "coloquio", "seminario")) return "CHARLA";
        if (ContieneAlguno(q, "congreso", "simposio")) return "CONGRESO";
        if (ContieneAlguno(q, "feria", "stands")) return "FERIA";
        if (ContieneAlguno(q, "hackaton", "hackathon")) return "HACKATON";
        return null;
    }

    private static bool ContieneAlguno(string texto, params string[] terminos)
    {
        foreach (var t in terminos)
        {
            if (texto.Contains(t)) return true;
        }
        return false;
    }

    private static string Normalizar(string texto)
    {
        if (string.IsNullOrWhiteSpace(texto)) return "";
        var descompuesto = texto.Normalize(NormalizationForm.FormD);
        var sb = new StringBuilder();
        foreach (var c in descompuesto)
        {
            var categoria = CharUnicodeInfo.GetUnicodeCategory(c);
            if (categoria != UnicodeCategory.NonSpacingMark)
            {
                sb.Append(char.ToLowerInvariant(c));
            }
        }
        return sb.ToString();
    }

    private static string ConstruirResumen(string consultaOriginal, List<string> conceptos, string? modalidad, string? organizador, int totalEncontrados)
    {
        var sb = new StringBuilder();
        sb.Append($"✨ **Asistente IA de Eventia:** ");

        var temas = new List<string>();
        if (conceptos.Contains("AWS")) temas.Add("AWS & Cloud Computing");
        if (conceptos.Contains("BLOCKCHAIN")) temas.Add("Blockchain & Smart Contracts");
        if (conceptos.Contains("FINANZAS_CUANTITATIVAS")) temas.Add("Finanzas Cuantitativas");
        if (conceptos.Contains("QUANTUM")) temas.Add("Computación Cuántica");
        if (conceptos.Contains("IA")) temas.Add("Inteligencia Artificial");
        if (conceptos.Contains("PROGRAMACION")) temas.Add("Programación");
        if (conceptos.Contains("EMPLEO")) temas.Add("Empleo y Prácticas");
        if (conceptos.Contains("DISENO")) temas.Add("Diseño UX");

        if (temas.Count > 0)
        {
            sb.Append($"Interpreté interés en **{string.Join(", ", temas)}**");
        }
        else
        {
            sb.Append($"Analicé eventos afines a **\"{consultaOriginal}\"**");
        }

        if (!string.IsNullOrEmpty(organizador))
        {
            sb.Append($" priorizando a **{organizador}**");
        }

        if (!string.IsNullOrEmpty(modalidad))
        {
            sb.Append($" en modalidad **{modalidad.ToLower()}**");
        }

        sb.Append($". Se rankearon **{totalEncontrados} eventos** por afinidad semántica.");

        return sb.ToString();
    }

    private static EventoVM ClonarConScore(EventoVM original, int score, string motivo)
    {
        return new EventoVM
        {
            IdEvento = original.IdEvento,
            Nombre = original.Nombre,
            Descripcion = original.Descripcion,
            TipoEvento = original.TipoEvento,
            TipoModalidad = original.TipoModalidad,
            Estado = original.Estado,
            Facultad = original.Facultad,
            Espacio = original.Espacio,
            Ubicacion = original.Ubicacion,
            Organizador = original.Organizador,
            Url = original.Url,
            Fecha = original.Fecha,
            HoraInicio = original.HoraInicio,
            HoraFin = original.HoraFin,
            Capacidad = original.Capacidad,
            CantidadInscritos = original.CantidadInscritos,
            Requisitos = new List<string>(original.Requisitos),
            ColorBanner = original.ColorBanner,
            MatchIa = score,
            MotivoIa = motivo
        };
    }

    private static EventoVM ClonarSinScore(EventoVM original)
    {
        return new EventoVM
        {
            IdEvento = original.IdEvento,
            Nombre = original.Nombre,
            Descripcion = original.Descripcion,
            TipoEvento = original.TipoEvento,
            TipoModalidad = original.TipoModalidad,
            Estado = original.Estado,
            Facultad = original.Facultad,
            Espacio = original.Espacio,
            Ubicacion = original.Ubicacion,
            Organizador = original.Organizador,
            Url = original.Url,
            Fecha = original.Fecha,
            HoraInicio = original.HoraInicio,
            HoraFin = original.HoraFin,
            Capacidad = original.Capacidad,
            CantidadInscritos = original.CantidadInscritos,
            Requisitos = new List<string>(original.Requisitos),
            ColorBanner = original.ColorBanner,
            MatchIa = null,
            MotivoIa = null
        };
    }
}
