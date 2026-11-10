using System.ComponentModel.DataAnnotations;
using EventiaWeb.Data;

namespace EventiaWeb.Models;

// =====================================================================
// FORMULARIO DE SOLICITUD DE RESERVA (RF-04 y RF-05)
//
// Corrección Lab 9: antes el formulario pedía una "Capacidad" que repetía
// la capacidad máxima del espacio. Ahora solo se pide el AFORO ESPERADO
// (cuántas personas espera el organizador) y la capacidad del espacio se
// toma del propio espacio: es un dato del espacio, no de la solicitud.
// El aforo esperado nunca puede superar esa capacidad máxima.
// =====================================================================
public class SolicitudFormulario : IValidatableObject
{
    // Paso 1: espacio y horario
    [Range(1, int.MaxValue, ErrorMessage = "Selecciona un espacio.")]
    public int IdEspacio { get; set; }

    public DateOnly Fecha { get; set; } = new(2026, 11, 20);
    public TimeOnly HoraInicio { get; set; } = new(15, 0);
    public TimeOnly HoraFin { get; set; } = new(17, 0);

    // Aforo esperado del evento. El límite superior lo pone el espacio elegido.
    [Range(1, 5000, ErrorMessage = "El aforo esperado debe ser mayor que cero.")]
    public int AforoEsperado { get; set; } = 40;

    // Paso 2: datos del evento
    [Required(ErrorMessage = "Ingresa el título del evento.")]
    [StringLength(150, ErrorMessage = "El título admite como máximo 150 caracteres.")]
    public string Titulo { get; set; } = "";

    public string TipoEvento { get; set; } = "TALLER";
    public string Modalidad { get; set; } = "PRESENCIAL";
    public string Facultad { get; set; } = "Ciencias e Ingeniería";

    // Texto con formato (HTML) generado por el editor WYSIWYG.
    [Required(ErrorMessage = "Ingresa una descripción del evento.")]
    public string Descripcion { get; set; } = "";

    public string Requisitos { get; set; } = "";
    public string Url { get; set; } = "";

    // Conflicto de ocupación: el organizador declara explícitamente qué hacer
    // cuando el horario ya está tomado (RF-04).
    public string AccionConflicto { get; set; } = "";  // "", "ESPERA", "OTRO_HORARIO"
    public string JustificacionConflicto { get; set; } = "";

    // Validación cruzada: necesita mirar el espacio elegido, por eso va aquí
    // y no en un atributo suelto sobre la propiedad.
    public IEnumerable<ValidationResult> Validate(ValidationContext validationContext)
    {
        var espacio = DatosDemo.BuscarEspacio(IdEspacio);

        if (HoraFin <= HoraInicio)
        {
            yield return new ValidationResult(
                "La hora de fin debe ser posterior a la hora de inicio.",
                new[] { nameof(HoraFin) });
        }

        if (espacio is not null && AforoEsperado > espacio.CapacidadMaxima)
        {
            yield return new ValidationResult(
                $"El aforo esperado ({AforoEsperado}) supera la capacidad máxima de "
                + $"{espacio.Nombre} ({espacio.CapacidadMaxima} personas). "
                + "Reduce el aforo o elige otro espacio.",
                new[] { nameof(AforoEsperado) });
        }

        if ((Modalidad == "VIRTUAL" || Modalidad == "HIBRIDO") && string.IsNullOrWhiteSpace(Url))
        {
            yield return new ValidationResult(
                "Los eventos virtuales o híbridos necesitan la URL de la transmisión.",
                new[] { nameof(Url) });
        }
    }
}
