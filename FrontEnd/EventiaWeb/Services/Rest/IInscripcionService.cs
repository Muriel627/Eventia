namespace EventiaWeb.Services.Rest;

public interface IInscripcionService
{
    Task<RespuestaInscripcionDTO> InscribirAsync(string idEvento, string usuario);

    Task AnularAsync(int idInscripcion, string usuario);

    Task<List<InscripcionDTO>> ListarMisInscripcionesAsync(string usuario);

    Task<List<InscripcionDTO>> ListarEventosAsistidosAsync(string usuario);

    /// <summary>Código del QR de una inscripción propia.</summary>
    Task<string> CodigoAsistenciaAsync(int idInscripcion);

    /// <summary>El organizador registra la asistencia de quien presenta ese código.</summary>
    Task<ResultadoAsistenciaDTO> RegistrarAsistenciaAsync(string codigo);
}

