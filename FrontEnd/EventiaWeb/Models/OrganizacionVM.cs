namespace EventiaWeb.Models;

// =====================================================================
// MODELOS DE VISTA - Estructura organizativa (Direcciones y Oficinas)
// Reflejan las entidades Direccion y Oficina del backend Java
// (eventia-model) solo para mostrar datos de ejemplo. Sin lógica.
// =====================================================================

public class DireccionVM
{
    public int IdDireccion { get; set; }
    public string Nombre { get; set; } = "";
    public string Estado { get; set; } = "ACTIVO";     // TipoEstado
    public int CantidadOficinas { get; set; }          // oficinas activas (lo calcula el backend)
    public bool Gestionable { get; set; }              // la cuenta puede modificarla o darla de baja (si no, solo lectura)
}

public class OficinaVM
{
    public int IdOficina { get; set; }
    public string Nombre { get; set; } = "";
    public string TelefonoAnexo { get; set; } = "";
    public string CorreoElectronico { get; set; } = "";
    public string SitioWebUrl { get; set; } = "";
    public int IdDireccion { get; set; }               // Dirección a la que pertenece (DIRECCION_OFICINA)
    public int? IdAdministrador { get; set; }          // Administrador encargado (ADMINISTRADOR.idOficina)
    public string Estado { get; set; } = "ACTIVO";     // TipoEstado

    // Datos que llegan resueltos desde la API (vw_oficina_detalle)
    public string NombreDireccion { get; set; } = "";
    public string NombreAdministrador { get; set; } = "";
    public string CargoAdministrador { get; set; } = "";  // solo al registrar
    public int CantidadEspacios { get; set; }
}

public class AdministradorVM
{
    public int IdAdministrador { get; set; }
    public string NombreCompleto { get; set; } = "";
    public string Cargo { get; set; } = "";
}
