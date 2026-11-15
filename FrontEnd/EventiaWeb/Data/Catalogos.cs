using EventiaWeb.Models;

namespace EventiaWeb.Data;

// =====================================================================
// CATÁLOGOS Y ETIQUETAS
// Valores fijos que comparten las pantallas: listas de tipos y estados (los mismos
// enums del backend Java), la apariencia de cada rol y el texto con tildes de cada
// valor. NO contiene datos de ejemplo: todo lo demás se pide al servidor.
// =====================================================================
public static class Catalogos
{
    public static readonly string[] Estados = { "ACTIVO", "INACTIVO" };

    public static readonly string[] Facultades =
    {
        "Ciencias e Ingeniería", "Letras y Ciencias Humanas", "Gestión y Alta Dirección",
        "Arte y Diseño", "Derecho", "Ciencias Sociales", "Arquitectura y Urbanismo"
    };

    public static readonly string[] TiposEvento = { "TALLER", "CHARLA", "CONGRESO", "FERIA", "HACKATON" };
    public static readonly string[] Modalidades = { "PRESENCIAL", "HIBRIDO", "VIRTUAL" };
    // RF-03: la tipología debe coincidir exactamente con el catálogo de requisitos
    // y con el enum TipoEspacio de Java / el ENUM de la tabla ESPACIO.
    // Observación del Lab 9 ("Ajustar tipos"): faltaban CANCHA_DEPORTIVA y SALA_ESTUDIO.
    public static readonly string[] TiposEspacio =
    {
        "SALON", "LABORATORIO", "AUDITORIO", "CANCHA_DEPORTIVA",
        "SALA_ESTUDIO", "SALA_USOS_MULTIPLES", "AREA_VERDE"
    };
    public static readonly string[] EstadosEvento = { "PENDIENTE", "APROBADO", "RECHAZADO", "CANCELADO", "REPROGRAMADO" };
    public static readonly string[] EstadosRecurso = { "DISPONIBLE", "EN_MANTENIMIENTO", "DANIADO", "DE_BAJA" };
    public static readonly string[] Categorias =
    {
        "ALTAS_AUTORIDADES", "AUTORIDADES_UNIDAD_ACADEMICA", "CARGOS_ACADEMICOS",
        "CARGOS_ADMINISTRATIVOS", "AGRUPACION_ESTUDIANTIL", "PERSONAL_ADMINISTRATIVO", "ESTUDIANTE"
    };
    public static readonly string[] Roles = { "Asistente", "Organizador", "Autoridad", "Administrador" };

    // Tipos de usuario de la pantalla inicial (cada uno con su color).
    public static readonly List<TemaRol> Temas = new()
    {
        new("Asistente", "rol-asistente", "bi-person-badge", "Asistente",
            "Busca eventos de la comunidad PUCP, inscríbete y revisa tus inscripciones.",
            "Ingresar como asistente", "¡Hola, Asistente!", "Descubre lo que pasa en el campus"),
        new("Organizador", "rol-organizador", "bi-megaphone", "Organizador",
            "Reserva espacios, registra tus eventos y sigue el estado de tus solicitudes.",
            "Ingresar como organizador", "¡Hola, Organizador!", "Gestiona tus eventos y reservas"),
        new("Autoridad", "rol-autoridad", "bi-patch-check", "Autoridad académica",
            "Revisa las solicitudes de eventos y da el visto bueno de tu unidad.",
            "Ingresar como autoridad", "¡Hola, Autoridad!", "Accede con tu cuenta institucional"),
        new("Administrador", "rol-administrador", "bi-gear-wide-connected", "Administración",
            "Aprueba reservas de espacios y administra espacios y usuarios del sistema.",
            "Panel de administración", "Panel del Administrador", "Ingresa tus credenciales"),
    };

    public static TemaRol Tema(string rol) => Temas.FirstOrDefault(t => t.Rol == rol) ?? Temas[0];

    // Normaliza un nombre para comparar sin importar mayúsculas, tildes ni
    // espacios de más. Se usa para detectar artículos duplicados.
    public static string Normalizar(string? texto)
    {
        if (string.IsNullOrWhiteSpace(texto)) return "";

        var descompuesto = texto.Trim().ToLowerInvariant()
            .Normalize(System.Text.NormalizationForm.FormD);

        var limpio = new System.Text.StringBuilder();
        foreach (var c in descompuesto)
        {
            var categoria = System.Globalization.CharUnicodeInfo.GetUnicodeCategory(c);
            if (categoria != System.Globalization.UnicodeCategory.NonSpacingMark)
                limpio.Append(c);
        }

        // "Computadoras" y "computadora" deben considerarse el mismo artículo.
        var resultado = limpio.ToString().Normalize(System.Text.NormalizationForm.FormC);
        while (resultado.Contains("  ")) resultado = resultado.Replace("  ", " ");
        if (resultado.EndsWith("es") && resultado.Length > 4) resultado = resultado[..^2];
        else if (resultado.EndsWith("s") && resultado.Length > 3) resultado = resultado[..^1];
        return resultado;
    }

    // Nivel de prioridad de cada CategoriaUsuario (igual que el enum Java: 1 = mayor prioridad).
    public static int NivelPrioridad(string categoria) => categoria switch
    {
        "ALTAS_AUTORIDADES" => 1,
        "AUTORIDADES_UNIDAD_ACADEMICA" => 2,
        "CARGOS_ACADEMICOS" or "CARGOS_ADMINISTRATIVOS" => 3,
        "AGRUPACION_ESTUDIANTIL" or "PERSONAL_ADMINISTRATIVO" => 4,
        _ => 5
    };

    // Texto para mostrar los valores de los enums de Java con tildes y ñ.
    // El valor interno no cambia (por ejemplo DANIADO), para que coincida con el backend.
    private static readonly Dictionary<string, string> textos = new()
    {
        ["DANIADO"] = "Dañado",
        ["DE_BAJA"] = "De baja",
        ["EN_MANTENIMIENTO"] = "En mantenimiento",
        ["HIBRIDO"] = "Híbrido",
        ["HACKATON"] = "Hackatón",
        ["SALON"] = "Aula / Salón de clase",
        ["LABORATORIO"] = "Laboratorio de cómputo",
        ["AUDITORIO"] = "Auditorio",
        ["CANCHA_DEPORTIVA"] = "Cancha deportiva",
        ["SALA_ESTUDIO"] = "Sala de estudio",
        ["SALA_USOS_MULTIPLES"] = "Sala de usos múltiples",
        ["AREA_VERDE"] = "Área verde / espacio abierto",
        ["ALTAS_AUTORIDADES"] = "Altas autoridades",
        ["AUTORIDADES_UNIDAD_ACADEMICA"] = "Autoridades de unidad académica",
        ["CARGOS_ACADEMICOS"] = "Cargos académicos",
        ["CARGOS_ADMINISTRATIVOS"] = "Cargos administrativos",
        ["AGRUPACION_ESTUDIANTIL"] = "Agrupación estudiantil",
        ["PERSONAL_ADMINISTRATIVO"] = "Personal administrativo",
        ["LEIDA"] = "Leída",
        ["ADMINISTRADOR_ESPACIO"] = "Administrador de espacio",
        ["CONFIRMADA"] = "Confirmada",
        ["EN_ESPERA"] = "En lista de espera",
    };

    public static string Etiqueta(string valorEnum) =>
        string.IsNullOrEmpty(valorEnum) ? "" :
        textos.TryGetValue(valorEnum, out var texto) ? texto :
        char.ToUpper(valorEnum[0]) + valorEnum[1..].ToLower().Replace('_', ' ');
}
