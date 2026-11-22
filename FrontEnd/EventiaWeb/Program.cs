using System.Globalization;
using EventiaWeb.Components;
using EventiaWeb.Services.Registro;

var defaultCulture = new CultureInfo("es-PE");
CultureInfo.DefaultThreadCurrentCulture = defaultCulture;
CultureInfo.DefaultThreadCurrentUICulture = defaultCulture;

var builder = WebApplication.CreateBuilder(args);

// Add services to the container.
builder.Services.AddRazorComponents()
    .AddInteractiveServerComponents();

// Sesión del usuario conectado (una por circuito de Blazor).
builder.Services.AddScoped<EventiaWeb.Services.SesionUsuario>();

// Bitácora de auditoría: una sola para toda la aplicación (solo se le pueden agregar registros).
builder.Services.AddScoped<EventiaWeb.Services.BitacoraAuditoria>();

// Servicios de Persona 4 (Aprobaciones, Organizadores, Reportes, Auditoría)
builder.Services.AddServiciosAprobaciones();

// Cliente HTTP para servicios en la nube
builder.Services.AddHttpClient();

// Servicios REST por integrante: cada uno registra los suyos en Services/Registro/
builder.Services.AddServiciosAcceso();        // I1
builder.Services.AddServiciosEspacios();      // I2
builder.Services.AddServiciosSolicitudes();   // I3
builder.Services.AddServiciosAprobaciones();  // I4
builder.Services.AddServiciosActas();         // I5
builder.Services.AddServiciosCatalogo();      // I6

// Servicio del LLM Google Gemini (seguro, sin claves en el código)
builder.Services.AddSingleton<EventiaWeb.Services.GeminiEventosService>();

// Asistente IA de Búsqueda Semántica y Recomendación de Eventos (RF-13)
builder.Services.AddSingleton<EventiaWeb.Services.BuscadorInteligenteEventos>();

// Asistente IA de apoyo para las Actas de Recepción y Salida (RF-11)
builder.Services.AddSingleton<EventiaWeb.Services.AsistenteIaActasService>();

// I6 - Catálogo, inscripciones, encuestas e IA (RF-06, RF-07, RF-13)
builder.Services.AddServiciosCatalogo();

var app = builder.Build();

// Configure the HTTP request pipeline.
if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error", createScopeForErrors: true);
    // The default HSTS value is 30 days. You may want to change this for production scenarios, see https://aka.ms/aspnetcore-hsts.
    app.UseHsts();
}
app.UseStatusCodePagesWithReExecute("/not-found", createScopeForStatusCodePages: true);
app.UseHttpsRedirection();

app.UseAntiforgery();

app.MapStaticAssets();
app.MapRazorComponents<App>()
    .AddInteractiveServerRenderMode();

app.Run();
