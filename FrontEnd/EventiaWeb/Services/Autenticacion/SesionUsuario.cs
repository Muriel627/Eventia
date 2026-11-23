using EventiaWeb.Data;
using EventiaWeb.Models;
using Microsoft.AspNetCore.Components.Server.ProtectedBrowserStorage;

namespace EventiaWeb.Services.Autenticacion;

public class SesionUsuario
{
    private const string ClaveAlmacen = "eventia.sesion";
    private readonly ProtectedSessionStorage _almacen;

    private sealed record SesionGuardada(CuentaPucp Cuenta, string Rol);

    public SesionUsuario(ProtectedSessionStorage almacen) => _almacen = almacen;

    public bool RestauracionIntentada { get; private set; }

    private static readonly CuentaPucp SinSesion =
        new("", "", "Sin sesión", "Sin sesión", "PERSONA", "", "ESTUDIANTE");

    public CuentaPucp Cuenta { get; private set; } = SinSesion;
    public List<string> RolesDisponibles { get; private set; } = ReglasRoles.RolesDe(SinSesion);
    public string Rol { get; private set; } = ReglasRoles.RolesDe(SinSesion)[0];

    public bool EstaAutenticada { get; private set; }
    public string Token => EstaAutenticada ? Cuenta.Token : "";
    public int IdAsistente => Cuenta.IdAsistente;

    public string Nombre => Cuenta.Nombre;
    public string NombreCorto => Cuenta.NombreCorto;
    public string PrimerNombre => Cuenta.EsOrganizacion ? Cuenta.NombreCorto : Cuenta.NombreCorto.Split(' ')[0];
    public string Codigo => Cuenta.Codigo;
    public string Correo => Cuenta.Correo;
    public string Cargo => Cuenta.Cargo;
    public string Categoria => Cuenta.Categoria;
    public string Organizacion => Cuenta.Organizacion;
    public bool EsOrganizacion => Cuenta.EsOrganizacion;
    public int NivelPrioridad => Catalogos.NivelPrioridad(Cuenta.Categoria);
    public TemaRol Tema => Catalogos.Tema(Rol);
    public string ClaseRol => Tema.Clase;
    public string Saludo => $"¡Hola, {PrimerNombre}! Qué bueno verte de nuevo.";
    public string Iniciales => string.Concat(Cuenta.NombreCorto.Split(' ', StringSplitOptions.RemoveEmptyEntries).Select(p => p[0])).ToUpper();

    public string Identificador => Cuenta.Codigo != "" ? Cuenta.Codigo : Cuenta.Correo;

    public event Action? OnCambio;

    public void IniciarSesion(CuentaPucp cuenta)
    {
        Cuenta = cuenta;
        EstaAutenticada = true;
        RolesDisponibles = ReglasRoles.RolesDe(cuenta);
        Rol = RolesDisponibles[0];
        _ = GuardarAsync();
        OnCambio?.Invoke();
    }

    public void CerrarSesion()
    {
        Cuenta = SinSesion;
        RolesDisponibles = ReglasRoles.RolesDe(Cuenta);
        Rol = RolesDisponibles[0];
        EstaAutenticada = false;
        _ = BorrarAsync();
        OnCambio?.Invoke();
    }

    public bool ElegirRol(string rol)
    {
        if (!RolesDisponibles.Contains(rol)) return false;
        Rol = rol;
        _ = GuardarAsync();
        OnCambio?.Invoke();
        return true;
    }

    public async Task RestaurarAsync()
    {
        if (RestauracionIntentada) return;
        RestauracionIntentada = true;
        if (EstaAutenticada) return;
        try
        {
            var r = await _almacen.GetAsync<SesionGuardada>(ClaveAlmacen);
            if (!r.Success || r.Value is null || string.IsNullOrEmpty(r.Value.Cuenta.Token)) return;

            Cuenta = r.Value.Cuenta;
            RolesDisponibles = ReglasRoles.RolesDe(Cuenta);
            Rol = RolesDisponibles.Contains(r.Value.Rol) ? r.Value.Rol : RolesDisponibles[0];
            EstaAutenticada = true;
        }
        catch (Exception)
        {
        }
    }

    private async Task GuardarAsync()
    {
        try { await _almacen.SetAsync(ClaveAlmacen, new SesionGuardada(Cuenta, Rol)); }
        catch (Exception) { }
    }

    private async Task BorrarAsync()
    {
        try { await _almacen.DeleteAsync(ClaveAlmacen); }
        catch (Exception) { }
    }

    public bool Tiene(string rol) => RolesDisponibles.Contains(rol);

    public bool Es(params string[] roles) => roles.Contains(Rol);
    public bool ActuaComoOrganizador(int idOrganizador) =>
        Es("Organizador") && EsMiOrganizacion(idOrganizador);
    public bool EsMiOrganizacion(int idOrganizador) =>
        EstaAutenticada && idOrganizador > 0 && idOrganizador == IdAsistente;
}
