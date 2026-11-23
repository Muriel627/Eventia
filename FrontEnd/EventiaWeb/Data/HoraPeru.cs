namespace EventiaWeb.Data;

// =====================================================================
// HORA DE PERÚ (America/Lima)
// El front es Blazor Server: corre en un contenedor que normalmente está
// en UTC, así que DateTime.Now / DateTime.Today usan la hora del servidor,
// NO la del usuario. Para las reglas de "no reservar en el pasado" eso hacía
// que, de noche en Perú, el servidor ya estuviera en el día siguiente y
// mostrara horas ya pasadas como disponibles.
//
// Perú no tiene horario de verano, así que un desfase fijo de -05:00 es
// siempre correcto y evita depender de la base de zonas horarias del SO.
// =====================================================================
public static class HoraPeru
{
    private static readonly TimeZoneInfo Zona =
        TimeZoneInfo.CreateCustomTimeZone("PET", TimeSpan.FromHours(-5), "Hora de Perú", "Hora de Perú");

    /// <summary>Fecha y hora actuales en Perú (America/Lima).</summary>
    public static DateTime Ahora => TimeZoneInfo.ConvertTime(DateTime.UtcNow, TimeZoneInfo.Utc, Zona);

    /// <summary>Fecha de hoy en Perú.</summary>
    public static DateOnly Hoy => DateOnly.FromDateTime(Ahora);

    /// <summary>Hora del día actual en Perú.</summary>
    public static TimeOnly AhoraHora => TimeOnly.FromDateTime(Ahora);
}
