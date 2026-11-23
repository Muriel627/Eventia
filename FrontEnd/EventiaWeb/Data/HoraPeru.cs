namespace EventiaWeb.Data;

public static class HoraPeru
{
    private static readonly TimeZoneInfo Zona =
        TimeZoneInfo.CreateCustomTimeZone("PET", TimeSpan.FromHours(-5), "Hora de Perú", "Hora de Perú");

    public static DateTime Ahora => TimeZoneInfo.ConvertTime(DateTime.UtcNow, TimeZoneInfo.Utc, Zona);

    public static DateOnly Hoy => DateOnly.FromDateTime(Ahora);

    public static TimeOnly AhoraHora => TimeOnly.FromDateTime(Ahora);
}
