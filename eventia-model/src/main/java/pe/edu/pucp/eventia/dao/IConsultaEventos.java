package pe.edu.pucp.eventia.dao;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import java.util.List;

public interface IConsultaEventos {
    void mostrarEventos();
    void mostrarAsistentes(String identificadorEvento);
}
