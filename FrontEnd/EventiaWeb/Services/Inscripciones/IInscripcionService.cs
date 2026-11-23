namespace EventiaWeb.Services.Inscripciones;

public interface IInscripcionService
{
    Task<RespuestaInscripcionDTO> InscribirAsync(string idEvento, string usuario);

    Task AnularAsync(int idInscripcion, string usuario);

    Task<List<InscripcionDTO>> ListarMisInscripcionesAsync(string usuario);

    Task<List<InscripcionDTO>> ListarEventosAsistidosAsync(string usuario);
}

