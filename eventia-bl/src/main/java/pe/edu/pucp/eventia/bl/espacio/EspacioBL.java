package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;
import pe.edu.pucp.eventia.model.espacio.ConflictoHorario;
import pe.edu.pucp.eventia.model.espacio.Espacio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface EspacioBL {
    Espacio save(Espacio espacio);
    Espacio update(Espacio espacio);
    boolean remove(Integer id);            // baja logica
    Espacio load(Integer id);
    List<Espacio> listAll();
    List<Espacio> listarEspaciosDisponibles();

    List<Espacio> listarConFiltros(String texto, TipoEspacio tipo, TipoEstadoRecurso estado,
                                   Integer idOficina, boolean incluirBaja);

    List<Espacio> buscarDisponibles(LocalDate fecha, LocalTime inicio, LocalTime fin,
                                    Integer aforo, Integer idOficina);

    void cambiarEstado(int idEspacio, TipoEstadoRecurso estado);

    List<ConflictoHorario> conflictos(int idEspacio, LocalDate fecha, LocalTime inicio,
                                      LocalTime fin, String idEventoExcluir);

    /** vacio = no hay bloque libre (la Resource responde 204). */
    Optional<LocalTime> horarioSugerido(int idEspacio, LocalDate fecha, LocalTime inicio, LocalTime fin);

    BloqueoMantenimiento programarMantenimiento(int idEspacio, String motivo,
                                                LocalDateTime inicio, LocalDateTime fin);
    List<BloqueoMantenimiento> listarBloqueos(int idEspacio);
    void cancelarBloqueo(int idBloqueo);
    BloqueoMantenimiento modificarBloqueo(int idBloqueo, String motivo,
                                          LocalDateTime inicio, LocalDateTime fin);
}
