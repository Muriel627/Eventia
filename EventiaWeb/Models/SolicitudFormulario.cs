using System.ComponentModel.DataAnnotations;

namespace EventiaWeb.Models;

// =====================================================================
// FORMULARIO DE SOLICITUD DE RESERVA (RF-04 y RF-05)
//
// Lab 11: ya no consulta los datos de demostración. La capacidad máxima del espacio elegido
// la coloca la página (viene de GET /solicitudes/espacios) y aquí solo se
// valida contra ese valor; el backend vuelve a validarlo en el SP (C2).
// Capacidad = capacidad personalizada del evento (EVENTO.capacidad).
// =====================================================================
public class SolicitudFormulario : IValidatableObject
{
    // Paso 1: espacio, horario y capacidad
    [Range(1, int.MaxValue, ErrorMessage = "Selecciona un espacio.")]
    public int IdEspacio { get; set; }

    public DateOnly Fecha { get; set; } = DateOnly.FromDateTime(DateTime.Today.AddDays(7));
    public TimeOnly HoraInicio { get; set; } = new(15, 0);
    public TimeOnly HoraFin { get; set; } = new(17, 0);

    [Range(1, 5000, ErrorMessage = "La capacidad del evento debe ser mayor que cero.")]
    public int Capacidad { get; set; } = 40;

    // Tope del espacio elegido (no se envía: lo pone la página).
    public int CapacidadMaximaEspacio { get; set; }

    // Paso 2: datos del evento
    [Required(ErrorMessage = "Ingresa el título del evento.")]
    [StringLength(150, MinimumLength = 5, ErrorMessage = "El título debe tener entre 5 y 150 caracteres.")]
    public string Titulo { get; set; } = "";

    public string TipoEvento { get; set; } = "TALLER";
    public string Modalidad { get; set; } = "PRESENCIAL";

    // Texto con formato (HTML) generado por el editor WYSIWYG.
    [Required(ErrorMessage = "Ingresa una descripción del evento.")]
    public string Descripcion { get; set; } = "";

    // Un requisito por línea.
    public string Requisitos { get; set; } = "";
    public string Url { get; set; } = "";

    // Conflicto de ocupación (RF-04): el organizador declara qué hacer.
    public string AccionConflicto { get; set; } = "";  // "", "ESPERA", "OTRO_HORARIO"
    public string JustificacionConflicto { get; set; } = "";

    public List<string> ListaRequisitos() =>
        Requisitos.Split('\n', StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries).ToList();

    // Descripción sin etiquetas HTML: sirve para saber si el editor quedó vacío.
    public static string TextoPlano(string? html) =>
        System.Net.WebUtility.HtmlDecode(System.Text.RegularExpressions.Regex.Replace(html ?? "", "<[^>]+>", " ")).Trim();

    public IEnumerable<ValidationResult> Validate(ValidationContext validationContext)
    {
        if (HoraFin <= HoraInicio)
            yield return new ValidationResult("La hora de fin debe ser posterior a la hora de inicio.", new[] { nameof(HoraFin) });

        if (CapacidadMaximaEspacio > 0 && Capacidad > CapacidadMaximaEspacio)
            yield return new ValidationResult(
                $"La capacidad del evento ({Capacidad}) supera la capacidad máxima del espacio ({CapacidadMaximaEspacio} personas).",
                new[] { nameof(Capacidad) });

        if (!string.IsNullOrWhiteSpace(Descripcion) && TextoPlano(Descripcion).Length < 10)
            yield return new ValidationResult("La descripción debe tener al menos 10 caracteres.", new[] { nameof(Descripcion) });

        if ((Modalidad == "VIRTUAL" || Modalidad == "HIBRIDO") && string.IsNullOrWhiteSpace(Url))
            yield return new ValidationResult("Los eventos virtuales o híbridos necesitan la URL de la transmisión.", new[] { nameof(Url) });

        if (!string.IsNullOrWhiteSpace(Url) && !Url.StartsWith("http://") && !Url.StartsWith("https://"))
            yield return new ValidationResult("La URL debe empezar con http:// o https://.", new[] { nameof(Url) });
    }
}
