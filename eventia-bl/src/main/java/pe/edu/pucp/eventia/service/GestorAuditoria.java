package pe.edu.pucp.eventia.service;

import pe.edu.pucp.eventia.model.RegistroAuditoria;
import pe.edu.pucp.eventia.model.Usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class GestorAuditoria {
    private ArrayList<RegistroAuditoria> historialRegistros;

    public GestorAuditoria() {
        this.historialRegistros = new ArrayList<>();
    }

    public void registrarAccion(Usuario usuario, String accion, String entidad, int idEntidad, String motivo) {
        RegistroAuditoria registro = new RegistroAuditoria(
                historialRegistros.size() + 1,
                usuario,
                accion,
                entidad,
                idEntidad,
                "ESTADO_ANTERIOR",
                "ESTADO_NUEVO",
                motivo,
                LocalDateTime.now()
        );
        historialRegistros.add(registro);
        registro.generarRegistro();
    }

    public ArrayList<RegistroAuditoria> listarPorUsuario(String idUsuario) {
        ArrayList<RegistroAuditoria> resultados = new ArrayList<>();
        // Filtrado basico
        return resultados;
    }

    public ArrayList<RegistroAuditoria> listarPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        ArrayList<RegistroAuditoria> resultados = new ArrayList<>();
        // Filtrado basico
        return resultados;
    }

    public ArrayList<RegistroAuditoria> listarPorEntidad(String entidad) {
        ArrayList<RegistroAuditoria> resultados = new ArrayList<>();
        // Filtrado basico
        return resultados;
    }
}
