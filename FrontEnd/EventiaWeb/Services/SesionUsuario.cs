using EventiaWeb.Data;
using EventiaWeb.Models;
using Microsoft.AspNetCore.Components.Server.ProtectedBrowserStorage;

namespace EventiaWeb.Services;

// =====================================================================
// SESIÓN DEL USUARIO
// Guarda la cuenta que inició sesión, los roles que le corresponden y el
// rol con el que está navegando, para que el menú y el inicio muestren
// solo las opciones de ese rol.
//
// Flujo:
//   1. Login general: código o correo PUCP + contraseña (IAuthService, contra el servidor).
//   2. El servidor valida y devuelve la cuenta, su cargo y sus roles.
//   3. ReglasRoles calcula los roles disponibles (la contraseña no se guarda).
//   4. La persona elige uno de sus roles y entra.
// =====================================================================
public class SesionUsuario
{
    // La sesión vive en memoria del circuito de Blazor, que se pierde al recargar (F5). Para no volver al login
    // se copia al sessionStorage del navegador (cifrado por ProtectedSessionStorage): sobrevive a F5 pero se
    // borra al cerrar la pestaña. Si el token ya venció, ClienteSeguro lo detecta (401) y cierra la sesión.
    private const string ClaveAlmacen = "eventia.sesion";
    private readonly ProtectedSessionStorage _almacen;

    private sealed record SesionGuardada(CuentaPucp Cuenta, string Rol);

    public SesionUsuario(ProtectedSessionStorage almacen) => _almacen = almacen;

    // Ya se intentó leer el almacén del navegador (solo posible después del primer render, no al prerenderizar).
    public bool RestauracionIntentada { get; private set; }

    // Marcador de "nadie conectado": no es una cuenta real, solo evita propiedades nulas.
    private static readonly CuentaPucp SinSesion =
        new("", "", "Sin sesión", "Sin sesión", "PERSONA", "", "ESTUDIANTE");

    public CuentaPucp Cuenta { get; private set; } = SinSesion;
    public List<string> RolesDisponibles { get; private set; } = ReglasRoles.RolesDe(SinSesion);
    public string Rol { get; private set; } = ReglasRoles.RolesDe(SinSesion)[0];

    // La sesión arranca SIN iniciar. Las pantallas protegidas piden EstaAutenticada.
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

    // Código o correo para mostrar (las organizaciones no tienen código PUCP).
    public string Identificador => Cuenta.Codigo != "" ? Cuenta.Codigo : Cuenta.Correo;

    public event Action? OnCambio;

    // Paso 1: la API aceptó los datos; se calculan los roles. Aún no elige rol.
    public void IniciarSesion(CuentaPucp cuenta)
    {
        Cuenta = cuenta;
        EstaAutenticada = true;
        RolesDisponibles = ReglasRoles.RolesDe(cuenta);
        Rol = RolesDisponibles[0];
        _ = GuardarAsync();
        OnCambio?.Invoke();
    }

    // Cierra la sesión local: vuelve al marcador sin cuenta y sin token.
    public void CerrarSesion()
    {
        Cuenta = SinSesion;
        RolesDisponibles = ReglasRoles.RolesDe(Cuenta);
        Rol = RolesDisponibles[0];
        EstaAutenticada = false;
        _ = BorrarAsync();
        OnCambio?.Invoke();
    }

    // Paso 2: elige uno de SUS roles (también sirve para "Cambiar de rol").
    public bool ElegirRol(string rol)
    {
        if (!RolesDisponibles.Contains(rol)) return false;
        Rol = rol;
        _ = GuardarAsync();
        OnCambio?.Invoke();
        return true;
    }

    // Recupera la sesión guardada en el navegador tras recargar la página. Llamar después del primer render.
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
            // Dato ilegible (p. ej. se reinició el servidor y cambiaron las llaves de cifrado): se pide login.
        }
    }

    private async Task GuardarAsync()
    {
        try { await _almacen.SetAsync(ClaveAlmacen, new SesionGuardada(Cuenta, Rol)); }
        catch (Exception) { /* sin JS disponible (prerender): la sesión sigue en memoria */ }
    }

    private async Task BorrarAsync()
    {
        try { await _almacen.DeleteAsync(ClaveAlmacen); }
        catch (Exception) { }
    }

    public bool Tiene(string rol) => RolesDisponibles.Contains(rol);

    public bool Es(params string[] roles) => roles.Contains(Rol);
    // ¿Esta cuenta responde como ORGANIZADOR de ese evento? Solo con el rol Organizador activo:
    // la Autoridad solo supervisa las actas (lectura) y el Administrador las crea y firma.
    public bool ActuaComoOrganizador(int idOrganizador) =>
        Es("Organizador") && EsMiOrganizacion(idOrganizador);
    // ¿El organizador indicado es la organización de esta cuenta?
    // Se usa para saber qué actas le toca firmar al organizador.
    // Se decide por ID de la cuenta autenticada (antes se comparaba el primer nombre como subcadena,
    // y cualquier "Luciana" veia como suyas las actas de otra "Luciana"). El servidor ademas lo verifica.
    public bool EsMiOrganizacion(int idOrganizador) =>
        EstaAutenticada && idOrganizador > 0 && idOrganizador == IdAsistente;
}
