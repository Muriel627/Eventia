package pe.edu.pucp.eventia.dao;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public interface IConsultaEspacios {
    ArrayList<Espacio> listarEspacios() throws Exception;

    Espacio obtenerEspacioPorId(int idEspacio) throws Exception;

    boolean consultarDisponibilidad(int idEspacio, LocalDateTime inicio, LocalDateTime fin) throws Exception;

    ArrayList<Espacio> listarEspaciosDisponibles(LocalDateTime inicio, LocalDateTime fin) throws Exception;
}
