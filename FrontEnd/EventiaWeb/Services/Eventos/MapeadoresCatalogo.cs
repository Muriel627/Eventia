using EventiaWeb.Models;

namespace EventiaWeb.Services.Eventos;

public static class MapeadoresCatalogo
{
    private static readonly string[] ColoresBanner =
    {
        "#042354", "#1e3a8a", "#065f46", "#7c2d12", "#4c1d95", "#0e7490", "#831843", "#374151"
    };

    public static string ObtenerColorBanner(string idEvento)
    {
        if (string.IsNullOrEmpty(idEvento)) return ColoresBanner[0];
        int hash = Math.Abs(idEvento.GetHashCode());
        return ColoresBanner[hash % ColoresBanner.Length];
    }

    public static EventoVM ToVM(this CatalogoEventoDTO dto)
    {
        return new EventoVM
        {
            IdEvento = dto.IdEvento,
            Nombre = dto.Nombre,
            Descripcion = dto.Descripcion,
            TipoEvento = dto.TipoEvento,
            TipoModalidad = dto.TipoModalidad,
            Estado = dto.Estado,
            Facultad = dto.Facultad,
            Espacio = dto.Espacio,
            Ubicacion = dto.Ubicacion,
            Organizador = dto.Organizador,
            Fecha = dto.FechaDate,
            HoraInicio = dto.HoraInicioTime,
            HoraFin = dto.HoraFinTime,
            Capacidad = dto.Capacidad,
            CantidadInscritos = dto.CantidadInscritos,
            ColorBanner = ObtenerColorBanner(dto.IdEvento)
        };
    }

    public static string Etiqueta(string valor)
    {
        if (string.IsNullOrWhiteSpace(valor)) return "";
        return valor switch
        {
            "TALLER" => "Taller",
            "CHARLA" => "Charla",
            "CONGRESO" => "Congreso",
            "SEMINARIO" => "Seminario",
            "FERIA" => "Feria",
            "HACKATON" => "Hackatón",
            "OTRO" => "Otro",
            "PRESENCIAL" => "Presencial",
            "VIRTUAL" => "Virtual",
            "HIBRIDO" => "Híbrido",
            "APROBADO" => "Aprobado",
            "REPROGRAMADO" => "Reprogramado",
            "CANCELADO" => "Cancelado",
            "PENDIENTE" => "Pendiente",
            "CONFIRMADA" => "Confirmada",
            "EN_ESPERA" => "En lista de espera",
            "TERMINADO" => "Terminado",
            _ => char.ToUpper(valor[0]) + valor[1..].ToLower().Replace('_', ' ')
        };
    }
}

