using EventiaWeb.Data;
using EventiaWeb.Models;

namespace EventiaWeb.Services;

// =====================================================================
// SESIÓN DE DEMOSTRACIÓN (solo presentación - Laboratorio 9)
// Guarda qué persona y qué perfil están "conectados" para que el menú
// y el inicio muestren solo las opciones de ese rol. No valida nada.
//
// En la integración real:
//   1. El login envía código y contraseña al backend Java.
//   2. Java (AutenticadorPUCPBL) valida la identidad contra la API PUCP.
//   3. Java busca a la persona en la BD de Eventia y devuelve sus perfiles
//      (todo usuario es Asistente; además puede ser Organizador, Autoridad
//      o Administrador) y su CategoriaUsuario (prioridad de reserva).
//   4. Blazor guarda ese resultado aquí en lugar de los datos de ejemplo.
// =====================================================================
public class SesionUsuario
{
    public PersonaDemo Persona { get; private set; } = DatosDemo.Persona("Asistente");
    public string Rol { get; private set; } = "Asistente";

    public string Nombre => Persona.Nombre;
    public string NombreCorto => Persona.NombreCorto;
    public string PrimerNombre => Persona.NombreCorto.Split(' ')[0];
    public string Codigo => Persona.Codigo;
    public string Correo => Persona.Correo;
    public string Categoria => Persona.Categoria;
    public string Organizacion => Persona.Organizacion;
    public int NivelPrioridad => DatosDemo.NivelPrioridad(Persona.Categoria);
    public TemaRol Tema => DatosDemo.Tema(Rol);
    public string ClaseRol => Tema.Clase;
    public string Saludo => $"¡Hola, {PrimerNombre}! {(Persona.Femenino ? "Bienvenida" : "Bienvenido")} de nuevo.";
    public string Iniciales => string.Concat(Persona.NombreCorto.Split(' ').Select(p => p[0]));

    public event Action? OnCambio;

    // Ingresa con la persona de demostración de un rol.
    public void IniciarComo(string rol) => Iniciar(DatosDemo.Persona(rol), rol);

    // Ingresa con una persona usando uno de sus perfiles (ej. Luciana como Asistente).
    public void Iniciar(PersonaDemo persona, string rol)
    {
        Persona = persona;
        Rol = rol;
        OnCambio?.Invoke();
    }

    public bool Es(params string[] roles) => roles.Contains(Rol);
}
