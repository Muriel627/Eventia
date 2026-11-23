namespace EventiaWeb.Models.Actas;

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
