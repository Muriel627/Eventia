using EventiaWeb.Data;
using EventiaWeb.Models;

namespace EventiaWeb.Services;

// =====================================================================
// SESIÓN DE DEMOSTRACIÓN (solo presentación - Laboratorio 9)
// Guarda la cuenta que inició sesión, los roles que le corresponden y el
// rol con el que está navegando, para que el menú y el inicio muestren
// solo las opciones de ese rol.
//
// Flujo:
//   1. Login general: código o correo PUCP + contraseña.
//   2. La API PUCP (AutenticadorPucp) valida y devuelve la cuenta y su cargo.
//   3. ReglasRoles calcula los roles disponibles (la contraseña no se guarda).
//   4. La persona elige uno de sus roles y entra.
// =====================================================================
public class SesionUsuario
{
    public CuentaPucp Cuenta { get; private set; } = DatosDemo.CuentaInicial;
    public List<string> RolesDisponibles { get; private set; } = ReglasRoles.RolesDe(DatosDemo.CuentaInicial);
    public string Rol { get; private set; } = ReglasRoles.RolesDe(DatosDemo.CuentaInicial)[0];

    public string Nombre => Cuenta.Nombre;
    public string NombreCorto => Cuenta.NombreCorto;
    public string PrimerNombre => Cuenta.EsOrganizacion ? Cuenta.NombreCorto : Cuenta.NombreCorto.Split(' ')[0];
    public string Codigo => Cuenta.Codigo;
    public string Correo => Cuenta.Correo;
    public string Cargo => Cuenta.Cargo;
    public string Categoria => Cuenta.Categoria;
    public string Organizacion => Cuenta.Organizacion;
    public bool EsOrganizacion => Cuenta.EsOrganizacion;
    public int NivelPrioridad => DatosDemo.NivelPrioridad(Cuenta.Categoria);
    public TemaRol Tema => DatosDemo.Tema(Rol);
    public string ClaseRol => Tema.Clase;
    public string Saludo => $"¡Hola, {PrimerNombre}! {Bienvenida} de nuevo.";
    public string Iniciales => string.Concat(Cuenta.NombreCorto.Split(' ').Select(p => p[0])).ToUpper();

    // Código o correo para mostrar (las organizaciones no tienen código PUCP).
    public string Identificador => Cuenta.Codigo != "" ? Cuenta.Codigo : Cuenta.Correo;

    private string Bienvenida => Cuenta.EsOrganizacion ? "Bienvenidos" : Cuenta.Femenino ? "Bienvenida" : "Bienvenido";

    public event Action? OnCambio;

    // Paso 1: la API aceptó los datos; se calculan los roles. Aún no elige rol.
    public void IniciarSesion(CuentaPucp cuenta)
    {
        Cuenta = cuenta;
        RolesDisponibles = ReglasRoles.RolesDe(cuenta);
        Rol = RolesDisponibles[0];
        OnCambio?.Invoke();
    }

    // Paso 2: elige uno de SUS roles (también sirve para "Cambiar de rol").
    public bool ElegirRol(string rol)
    {
        if (!RolesDisponibles.Contains(rol)) return false;
        Rol = rol;
        OnCambio?.Invoke();
        return true;
    }

    public bool Tiene(string rol) => RolesDisponibles.Contains(rol);

    public bool Es(params string[] roles) => roles.Contains(Rol);
    // ¿Esta cuenta responde como ORGANIZADOR de ese evento?
    // Además del rol Organizador, una Autoridad también organiza eventos de
    // su unidad (ej. la Facultad de Derecho) y debe poder firmar sus actas:
    // antes solo podía firmar quien tuviera activo el rol "Organizador".
    public bool ActuaComoOrganizador(string? organizador) =>
        Es("Organizador", "Autoridad") && EsMiOrganizacion(organizador);
    // ¿El organizador indicado es la organización de esta cuenta?
    // Se usa para saber qué actas le toca firmar al organizador.
    public bool EsMiOrganizacion(string? organizador) =>
        !string.IsNullOrWhiteSpace(organizador) &&
        (string.Equals(organizador, Organizacion, StringComparison.OrdinalIgnoreCase) ||
         organizador.Contains(PrimerNombre, StringComparison.OrdinalIgnoreCase));
}
