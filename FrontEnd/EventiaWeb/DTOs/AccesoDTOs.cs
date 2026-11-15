namespace EventiaWeb.DTOs;

// =====================================================================
// DTO del Integrante 1. Son el espejo exacto de los DTO de Java
// (pe.edu.pucp.eventia.rest.dto). Las fechas viajan como texto ISO.
// =====================================================================

public class CredencialesDTO
{
    public string Identificador { get; set; } = "";
    public string Contrasena { get; set; } = "";
}

public class CuentaDTO
{
    public int IdAsistente { get; set; }
    public string Codigo { get; set; } = "";
    public string Correo { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string NombreCorto { get; set; } = "";
    public string TipoCuenta { get; set; } = "";
    public string Cargo { get; set; } = "";
    public string Categoria { get; set; } = "";
    public string Organizacion { get; set; } = "";
    public bool Femenino { get; set; }
    public bool AdministraOficina { get; set; }
    public string Oficina { get; set; } = "";
    public string RolMasAlto { get; set; } = "";
    public string Token { get; set; } = "";   // sesión del servidor: solo viaja en la respuesta del login
    public List<string> Roles { get; set; } = new();   // roles que puede usar la cuenta (los calcula el servidor)
}

public class UsuarioDTO
{
    public int IdAsistente { get; set; }
    public string CodigoPUCP { get; set; } = "";
    public string DocumentoIdentidad { get; set; } = "";
    public string Nombres { get; set; } = "";
    public string ApellidoPaterno { get; set; } = "";
    public string? ApellidoMaterno { get; set; }
    public string Correo { get; set; } = "";
    public string Categoria { get; set; } = "";
    public string Estado { get; set; } = "ACTIVO";
    public string? Rol { get; set; }
    public string? Oficina { get; set; }
    public string? UltimoAcceso { get; set; }
    public string? TipoCuenta { get; set; }   // PERSONA / ORGANIZACION_ESTUDIANTIL
    public bool? Femenino { get; set; }       // null al guardar = el servidor conserva el valor actual
}

public class EstadoDTO
{
    public bool Activo { get; set; }
}

public class DireccionDTO
{
    public int IdDireccion { get; set; }
    public string Nombre { get; set; } = "";
    public string Estado { get; set; } = "ACTIVO";
    public int CantidadOficinas { get; set; }
}

public class OficinaDTO
{
    public int IdOficina { get; set; }
    public string Nombre { get; set; } = "";
    public string? TelefonoAnexo { get; set; }
    public string? CorreoElectronico { get; set; }
    public string? SitioWebUrl { get; set; }
    public string Estado { get; set; } = "ACTIVO";
    public int IdDireccion { get; set; }
    public string? Direccion { get; set; }
    public int? IdAdministrador { get; set; }
    public string? Administrador { get; set; }
    public string? CargoAdministrador { get; set; }
    public int CantidadEspacios { get; set; }
}