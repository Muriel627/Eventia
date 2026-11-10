namespace EventiaWeb.Models;

// Evento aprobado con el estado de sus actas (Integrante 5).
// Envuelve un EventoVM para que las pantallas (y el asistente IA de actas)
// sigan usando el mismo tipo que antes.
public class EventoParaActaVM
{
    public EventoVM Evento { get; set; } = new();
    public int IdOficina { get; set; }
    public string Oficina { get; set; } = "";
    public string? IdActaRecepcion { get; set; }
    public bool RecepcionFirmadaOrganizador { get; set; }
    public string? IdActaSalida { get; set; }

    public bool TieneRecepcion => IdActaRecepcion is not null;
    public bool TieneSalida => IdActaSalida is not null;
}
