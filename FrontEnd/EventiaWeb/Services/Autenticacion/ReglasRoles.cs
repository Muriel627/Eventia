using EventiaWeb.Models;

namespace EventiaWeb.Services.Autenticacion;

public static class ReglasRoles
{
    public static readonly string[] Jerarquia = { "Asistente", "Organizador", "Autoridad", "Administrador" };

    private static bool PuedeReservar(string categoria) => categoria != "ESTUDIANTE";

    private static bool EsAutoridad(string categoria) =>
        categoria is "ALTAS_AUTORIDADES" or "AUTORIDADES_UNIDAD_ACADEMICA";

    public static string RolMasAlto(CuentaPucp cuenta)
    {
        if (Jerarquia.Contains(cuenta.RolMasAlto)) return cuenta.RolMasAlto;
        if (cuenta.Categoria == "ESTUDIANTE") return "Asistente";
        if (cuenta.AdministraOficina && !cuenta.EsOrganizacion) return "Administrador";
        if (EsAutoridad(cuenta.Categoria)) return "Autoridad";
        if (cuenta.EsOrganizacion || PuedeReservar(cuenta.Categoria)) return "Organizador";
        return "Asistente";
    }

    public static List<string> RolesDe(CuentaPucp cuenta)
    {
        if (cuenta.Roles is { Count: > 0 })
            return Jerarquia.Where(r => cuenta.Roles.Contains(r)).ToList();

        if (cuenta.EsOrganizacion) return new() { "Organizador" };
        if (cuenta.Categoria == "ESTUDIANTE") return new() { "Asistente" };
        var roles = new List<string> { "Asistente", "Organizador" };
        var mas = RolMasAlto(cuenta);
        if (mas == "Autoridad" || EsAutoridad(cuenta.Categoria)) roles.Add("Autoridad");
        if (mas == "Administrador") roles.Add("Administrador");
        return roles;
    }
}
