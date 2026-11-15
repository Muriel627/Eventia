using EventiaWeb.Models;

namespace EventiaWeb.Services;

// =====================================================================
// QUÉ ROLES PUEDE USAR CADA CUENTA
// La API PUCP solo dice QUIÉN es (y su cargo). QUÉ puede hacer en Eventia
// lo decide esta regla, la misma que aplicará el backend Java.
//
// Los roles tienen un peso:  Asistente (1) < Organizador (2) < Autoridad (3) < Administrador (4)
// 1. Se calcula el rol MÁS ALTO de la cuenta:
//      Administrador si en Eventia está asignada a una oficina
//      Autoridad     si es alta autoridad o autoridad de unidad académica
//      Organizador   si es una organización estudiantil o su categoría puede reservar
//      Asistente     en cualquier otro caso
// 2. La cuenta puede entrar con ese rol y con todos los de menor peso.
// =====================================================================
public static class ReglasRoles
{
    // Ordenados de menor a mayor peso.
    public static readonly string[] Jerarquia = { "Asistente", "Organizador", "Autoridad", "Administrador" };

    // Igual que CategoriaUsuario.java: todas pueden reservar menos ESTUDIANTE.
    private static bool PuedeReservar(string categoria) => categoria != "ESTUDIANTE";

    private static bool EsAutoridad(string categoria) =>
        categoria is "ALTAS_AUTORIDADES" or "AUTORIDADES_UNIDAD_ACADEMICA";

    public static string RolMasAlto(CuentaPucp cuenta)
    {
        // Si el servidor ya calculó el rol (login real), esa es la fuente de verdad.
        if (Jerarquia.Contains(cuenta.RolMasAlto)) return cuenta.RolMasAlto;
        // Un estudiante es solo estudiante: nunca administrador, autoridad ni organizador.
        if (cuenta.Categoria == "ESTUDIANTE") return "Asistente";
        if (cuenta.AdministraOficina && !cuenta.EsOrganizacion) return "Administrador";
        if (EsAutoridad(cuenta.Categoria)) return "Autoridad";
        if (cuenta.EsOrganizacion || PuedeReservar(cuenta.Categoria)) return "Organizador";
        return "Asistente";
    }

    // Roles que puede usar la cuenta. Los calcula el servidor (CuentaEventia.roles()):
    //   Estudiante .............. solo Asistente (no organiza ni reserva)
    //   Organización estudiantil  solo Organizador (nunca asistente común)
    //   Autoridad / Administrador también Asistente y Organizador, además de su rol institucional
    // Sin lista del servidor se aplica la misma regla localmente.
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
