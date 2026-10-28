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
        if (cuenta.AdministraOficina) return "Administrador";
        if (EsAutoridad(cuenta.Categoria)) return "Autoridad";
        if (cuenta.EsOrganizacion || PuedeReservar(cuenta.Categoria)) return "Organizador";
        return "Asistente";
    }

    // El rol más alto y todos los de menor peso.
    public static List<string> RolesDe(CuentaPucp cuenta)
    {
        var peso = Array.IndexOf(Jerarquia, RolMasAlto(cuenta));
        return Jerarquia.Take(peso + 1).ToList();
    }
}
