namespace EventiaWeb.Models.Organizacion;

public class DireccionVM
{
    public int IdDireccion { get; set; }
    public string Nombre { get; set; } = "";
    public string Estado { get; set; } = "ACTIVO";
    public int CantidadOficinas { get; set; }
    public bool Gestionable { get; set; }
}

public class OficinaVM
{
    public int IdOficina { get; set; }
    public string Nombre { get; set; } = "";
    public string TelefonoAnexo { get; set; } = "";
    public string CorreoElectronico { get; set; } = "";
    public string SitioWebUrl { get; set; } = "";
    public int IdDireccion { get; set; }
    public int? IdAdministrador { get; set; }
    public string Estado { get; set; } = "ACTIVO";

    public string NombreDireccion { get; set; } = "";
    public string NombreAdministrador { get; set; } = "";
    public string CargoAdministrador { get; set; } = "";
    public int CantidadEspacios { get; set; }
}

public class AdministradorVM
{
    public int IdAdministrador { get; set; }
    public string NombreCompleto { get; set; } = "";
    public string Cargo { get; set; } = "";
}
