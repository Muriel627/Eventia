using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services;

// RF-03 y RF-04: espacios, inventario, bloqueos y disponibilidad (/espacios).
public interface IEspacioService
{
    Task<List<EspacioDTO>> Listar(string? texto = null, string? tipo = null, string? estado = null,
                                  int? idOficina = null, bool incluirBaja = false);
    Task<EspacioDTO?> Obtener(int id);
    Task<EspacioDTO> Registrar(EspacioRequestDTO espacio);
    Task<EspacioDTO> Actualizar(int id, EspacioRequestDTO espacio);
    Task<EspacioDTO> DarDeBaja(int id);
    Task<EspacioDTO> PonerEnMantenimiento(int id);
    Task<EspacioDTO> CambiarEstado(int id, string estado);

    Task<List<ItemInventarioDTO>> ListarInventario(int idEspacio);
    Task<ItemInventarioDTO> AgregarItem(int idEspacio, ItemInventarioDTO item);
    Task<ItemInventarioDTO> ActualizarItem(int idEspacio, ItemInventarioDTO item);
    Task QuitarItem(int idEspacio, int idItem);

    Task<List<BloqueoMantenimientoDTO>> ListarBloqueos(int idEspacio);
    Task<BloqueoMantenimientoDTO> ProgramarMantenimiento(int idEspacio, BloqueoMantenimientoDTO bloqueo);
    Task<BloqueoMantenimientoDTO> ActualizarBloqueo(int idBloqueo, BloqueoMantenimientoDTO bloqueo);
    Task CancelarBloqueo(int idBloqueo);

    Task<List<EspacioDTO>> BuscarDisponibles(DateOnly fecha, TimeOnly inicio, TimeOnly fin,
                                             int? aforo = null, int? idOficina = null);
}