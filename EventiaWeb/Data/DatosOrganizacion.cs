using EventiaWeb.Models;

namespace EventiaWeb.Data;

// =====================================================================
// DATOS DE EJEMPLO - Estructura organizativa (solo presentación - Lab 9)
// Sin base de datos ni servicios web. Las oficinas coinciden con las
// que ya aparecen en los espacios de DatosDemo.
// =====================================================================
public static class DatosOrganizacion
{
    public static readonly string[] Estados = { "ACTIVO", "INACTIVO" };

    public static List<DireccionVM> Direcciones { get; } = new()
    {
        new() { IdDireccion = 1, Nombre = "Dirección de Infraestructura", Estado = "ACTIVO" },
        new() { IdDireccion = 2, Nombre = "Dirección de Tecnologías de Información", Estado = "ACTIVO" },
        new() { IdDireccion = 3, Nombre = "Dirección Académica", Estado = "ACTIVO" },
        new() { IdDireccion = 4, Nombre = "Dirección de Gestión Institucional", Estado = "ACTIVO" },
        new() { IdDireccion = 5, Nombre = "Dirección de Proyectos Especiales", Estado = "INACTIVO" },
    };

    public static List<AdministradorVM> Administradores { get; } = new()
    {
        new() { IdAdministrador = 4, NombreCompleto = "Jorge Luis Paredes Salas", Cargo = "Jefe de Infraestructura" },
        new() { IdAdministrador = 7, NombreCompleto = "Rosa María Delgado Cruz", Cargo = "Coordinadora de Laboratorios" },
        new() { IdAdministrador = 8, NombreCompleto = "Carlos Alberto Vega Ríos", Cargo = "Jefe de Infraestructura de Letras" },
        new() { IdAdministrador = 9, NombreCompleto = "Patricia Lozano Herrera", Cargo = "Gestora del CIA" },
        new() { IdAdministrador = 10, NombreCompleto = "Miguel Ángel Soto Paz", Cargo = "Secretario General Adjunto" },
    };

    public static List<OficinaVM> Oficinas { get; } = new()
    {
        new() { IdOficina = 1, Nombre = "Oficina de Infraestructura FCI", TelefonoAnexo = "4510", CorreoElectronico = "infraestructura.fci@pucp.edu.pe",
                SitioWebUrl = "https://fci.pucp.edu.pe/infraestructura", IdDireccion = 1, IdAdministrador = 4, Estado = "ACTIVO" },
        new() { IdOficina = 2, Nombre = "DTI - Laboratorios", TelefonoAnexo = "2020", CorreoElectronico = "laboratorios.dti@pucp.edu.pe",
                SitioWebUrl = "https://dti.pucp.edu.pe/laboratorios", IdDireccion = 2, IdAdministrador = 7, Estado = "ACTIVO" },
        new() { IdOficina = 3, Nombre = "Oficina de Infraestructura Letras", TelefonoAnexo = "4620", CorreoElectronico = "infraestructura.letras@pucp.edu.pe",
                SitioWebUrl = "https://letras.pucp.edu.pe/infraestructura", IdDireccion = 1, IdAdministrador = 8, Estado = "ACTIVO" },
        new() { IdOficina = 4, Nombre = "Oficina del CIA", TelefonoAnexo = "3300", CorreoElectronico = "cia@pucp.edu.pe",
                SitioWebUrl = "https://cia.pucp.edu.pe", IdDireccion = 3, IdAdministrador = 9, Estado = "ACTIVO" },
        new() { IdOficina = 5, Nombre = "Secretaría General", TelefonoAnexo = "1000", CorreoElectronico = "secretaria.general@pucp.edu.pe",
                SitioWebUrl = "https://www.pucp.edu.pe/secretaria-general", IdDireccion = 4, IdAdministrador = 10, Estado = "ACTIVO" },
        new() { IdOficina = 6, Nombre = "Intendencia", TelefonoAnexo = "5050", CorreoElectronico = "intendencia@pucp.edu.pe",
                SitioWebUrl = "https://www.pucp.edu.pe/intendencia", IdDireccion = 1, IdAdministrador = null, Estado = "ACTIVO" },
        new() { IdOficina = 7, Nombre = "Oficina de Proyectos Piloto", TelefonoAnexo = "6060", CorreoElectronico = "proyectos.piloto@pucp.edu.pe",
                SitioWebUrl = "", IdDireccion = 5, IdAdministrador = null, Estado = "INACTIVO" },
    };

    // Métodos de apoyo SOLO para mostrar datos de ejemplo (no es lógica de negocio).
    public static DireccionVM? BuscarDireccion(int? id) => Direcciones.FirstOrDefault(d => d.IdDireccion == id);
    public static OficinaVM? BuscarOficina(int? id) => Oficinas.FirstOrDefault(o => o.IdOficina == id);
    public static int CantidadOficinas(int idDireccion) => Oficinas.Count(o => o.IdDireccion == idDireccion);
    public static string NombreDireccion(int id) => BuscarDireccion(id)?.Nombre ?? "—";
    public static string NombreAdministrador(int? id) =>
        Administradores.FirstOrDefault(a => a.IdAdministrador == id)?.NombreCompleto ?? "Sin asignar";
}
