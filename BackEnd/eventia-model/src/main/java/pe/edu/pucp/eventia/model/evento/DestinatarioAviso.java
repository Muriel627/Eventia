package pe.edu.pucp.eventia.model.evento;

public record DestinatarioAviso(int idAsistente, String rol) {

    public String rolNotificacion() {
        return "INSCRITO".equals(rol) ? "ASISTENTE" : rol;
    }
}
