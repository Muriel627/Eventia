using EventiaWeb.Components;
using EventiaWeb.Services.Registro;
var builder = WebApplication.CreateBuilder(args);

// Add services to the container.
builder.Services.AddRazorComponents()
    .AddInteractiveServerComponents();

// Sesión de demostración (una por usuario conectado). Solo para la vista.
builder.Services.AddScoped<EventiaWeb.Services.SesionUsuario>();

// Bitácora de auditoría: una sola para toda la aplicación (solo se le pueden agregar registros).
builder.Services.AddSingleton<EventiaWeb.Services.BitacoraAuditoria>();

// Servicios de Persona 4 (Aprobaciones, Organizadores, Reportes, Auditoría)
builder.Services.AddServiciosAprobaciones();

// Cliente HTTP para servicios en la nube
builder.Services.AddHttpClient();

// Servicio del LLM Google Gemini (seguro, sin claves en el código)
builder.Services.AddSingleton<EventiaWeb.Services.GeminiEventosService>();

// Asistente IA de Búsqueda Semántica y Recomendación de Eventos (RF-13)
builder.Services.AddSingleton<EventiaWeb.Services.BuscadorInteligenteEventos>();

// Asistente IA de apoyo para las Actas de Recepción y Salida (RF-11)
builder.Services.AddSingleton<EventiaWeb.Services.AsistenteIaActasService>();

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
