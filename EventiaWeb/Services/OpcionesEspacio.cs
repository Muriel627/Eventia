namespace EventiaWeb.Services;

public static class OpcionesEspacio
{
    public static readonly string[] Tipos =
        { "AULA", "AUDITORIO", "LABORATORIO", "SALA_ESTUDIO", "SALA_CONFERENCIAS", "ZONA_DEPORTIVA", "OTRO" };

    public static readonly string[] Estados =
        { "DISPONIBLE", "EN_MANTENIMIENTO", "DANIADO", "DE_BAJA" };

    public static string Etiqueta(string valor) => valor switch
    {
        "DANIADO" => "Dañado",
        "SALA_CONFERENCIAS" => "Sala de conferencias",
        "SALA_ESTUDIO" => "Sala de estudio",
        "ZONA_DEPORTIVA" => "Zona deportiva",
        "EN_MANTENIMIENTO" => "En mantenimiento",
        "DE_BAJA" => "De baja",
        _ => string.IsNullOrEmpty(valor) ? "" : char.ToUpper(valor[0]) + valor[1..].ToLower().Replace('_', ' ')
    };
}