using System.ComponentModel.DataAnnotations;

namespace EventiaWeb.Models;

// Modelo del formulario de solicitud de reserva (como PedidoFormulario de clase).
// Solo valida que los campos estén completos; no registra nada en este laboratorio.
public class SolicitudFormulario
{
    // Paso 1: espacio y horario
    [Range(1, int.MaxValue, ErrorMessage = "Selecciona un espacio.")]
    public int IdEspacio { get; set; }
    public DateOnly Fecha { get; set; } = new(2026, 11, 20);
    public TimeOnly HoraInicio { get; set; } = new(15, 0);
    public TimeOnly HoraFin { get; set; } = new(17, 0);
    [Range(1, 1000, ErrorMessage = "La capacidad debe estar entre 1 y 1000 asistentes.")]
    public int Capacidad { get; set; } = 40;

    // Paso 2: datos del evento
    [Required(ErrorMessage = "Ingresa el título del evento.")]
    [StringLength(150, ErrorMessage = "El título admite como máximo 150 caracteres.")]
    public string Titulo { get; set; } = "";
    public string TipoEvento { get; set; } = "TALLER";
    public string Modalidad { get; set; } = "PRESENCIAL";
    public string Facultad { get; set; } = "Ciencias e Ingeniería";
    [Required(ErrorMessage = "Ingresa una descripción del evento.")]
    public string Descripcion { get; set; } = "";
    public string Requisitos { get; set; } = "";
    public List<string> ListaRequisitos { get; set; } = new();
    public string Url { get; set; } = "";
}
