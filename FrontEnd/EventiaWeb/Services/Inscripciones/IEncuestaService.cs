namespace EventiaWeb.Services.Inscripciones;

public interface IEncuestaService
{
    Task RegistrarEncuestaAsync(EncuestaDTO encuesta);
}

