namespace EventiaWeb.Services.Rest;

public interface IEncuestaService
{
    Task RegistrarEncuestaAsync(EncuestaDTO encuesta);
}

