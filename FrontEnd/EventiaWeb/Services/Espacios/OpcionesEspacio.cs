namespace EventiaWeb.Services.Espacios;

public static class OpcionesEspacio
{
    public static readonly string[] Tipos =
        { "SALON", "LABORATORIO", "AUDITORIO", "CANCHA_DEPORTIVA", "SALA_ESTUDIO", "SALA_USOS_MULTIPLES", "AREA_VERDE" };

    public static readonly string[] Estados =
        { "DISPONIBLE", "EN_MANTENIMIENTO", "DANIADO", "DE_BAJA" };

    public static string Etiqueta(string valor) => valor switch
    {
        "DANIADO" => "Dañado",
        "SALON" => "Aula / Salón de clase",
        "SALA_ESTUDIO" => "Sala de estudio",
        "CANCHA_DEPORTIVA" => "Cancha deportiva",
        "SALA_USOS_MULTIPLES" => "Sala de usos múltiples",
        "AREA_VERDE" => "Área verde / espacio abierto",
        "EN_MANTENIMIENTO" => "En mantenimiento",
        "DE_BAJA" => "De baja",
        _ => string.IsNullOrEmpty(valor) ? "" : char.ToUpper(valor[0]) + valor[1..].ToLower().Replace('_', ' ')
    };
}