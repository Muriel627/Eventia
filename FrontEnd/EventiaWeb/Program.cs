using System.Globalization;
using EventiaWeb.Components;
using EventiaWeb.Services.Registro;

var defaultCulture = new CultureInfo("es-PE");
CultureInfo.DefaultThreadCurrentCulture = defaultCulture;
CultureInfo.DefaultThreadCurrentUICulture = defaultCulture;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddRazorComponents()
    .AddInteractiveServerComponents();

builder.Services.AddScoped<EventiaWeb.Services.Autenticacion.SesionUsuario>();

builder.Services.AddScoped<EventiaWeb.Services.Auditorias.BitacoraAuditoria>();

builder.Services.AddServiciosAprobaciones();

builder.Services.AddHttpClient();

builder.Services.AddServiciosAcceso();
builder.Services.AddServiciosEspacios();
builder.Services.AddServiciosSolicitudes();
builder.Services.AddServiciosAprobaciones();
builder.Services.AddServiciosActas();
builder.Services.AddServiciosCatalogo();

builder.Services.AddSingleton<EventiaWeb.Services.Eventos.GeminiEventosService>();

builder.Services.AddSingleton<EventiaWeb.Services.Eventos.BuscadorInteligenteEventos>();

builder.Services.AddSingleton<EventiaWeb.Services.Actas.AsistenteIaActasService>();

builder.Services.AddServiciosCatalogo();

var app = builder.Build();

if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error", createScopeForErrors: true);
    app.UseHsts();
}
app.UseStatusCodePagesWithReExecute("/not-found", createScopeForStatusCodePages: true);
app.UseHttpsRedirection();

app.UseAntiforgery();

app.MapStaticAssets();
app.MapRazorComponents<App>()
    .AddInteractiveServerRenderMode();

app.Run();
