package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.ConflictoHorario;
import pe.edu.pucp.eventia.model.espacio.Espacio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface EspacioDAO extends BaseDAO<Espacio, Integer> {

    List<Espacio> listarEspaciosDisponibles();

    List<Espacio> listarConFiltros(String texto, TipoEspacio tipo, TipoEstadoRecurso estado,
                                   Integer idOficina, boolean incluirBaja);

    List<Espacio> buscarDisponibles(LocalDate fecha, LocalTime inicio, LocalTime fin,
                                    Integer aforo, Integer idOficina);

    List<ConflictoHorario> conflictos(int idEspacio, LocalDate fecha, LocalTime inicio,
                                      LocalTime fin, String idEventoExcluir);

    LocalTime horarioSugerido(int idEspacio, LocalDate fecha, LocalTime inicio, LocalTime fin);

    void cambiarEstado(int idEspacio, TipoEstadoRecurso estado);
}
