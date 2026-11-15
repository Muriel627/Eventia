package pe.edu.pucp.eventia.model.auditoria;

import pe.edu.pucp.eventia.model.usuario.Usuario;
import java.time.LocalDateTime;

public class RegistroAuditoria {
    private int idRegistro;
    private Usuario usuario;
    private int idUsuario;
    private String accionRealizada;
    private String entidadAfectada;
    private int idEntidadAfectada;
    private String estadoAnterior;
    private String estadoNuevo;
    private String motivo;
    private LocalDateTime fechaHora;

    // Campos de visualizacion y hash
    private String nombreUsuario;
    private String rolUsuario;
    private String idEvento;
    private String nombreEvento;
    // Sello guardado al insertar el registro (cadena SHA-256): ver sql/MySQL/procedimientos-auditoria.sql
    private String hashPrevio;
    private String hashRegistro;
    private String hash;

    public RegistroAuditoria() {
        this.fechaHora = LocalDateTime.now();
    }

    public RegistroAuditoria(int idRegistro, Usuario usuario, String accionRealizada, String entidadAfectada,
                             int idEntidadAfectada, String estadoAnterior, String estadoNuevo, String motivo,
                             LocalDateTime fechaHora) {
        this.idRegistro = idRegistro;
        this.usuario = usuario;
        if (usuario != null) {
            this.idUsuario = usuario.getIdUsuario();
        }
        this.accionRealizada = accionRealizada;
        this.entidadAfectada = entidadAfectada;
        this.idEntidadAfectada = idEntidadAfectada;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.motivo = motivo;
        this.fechaHora = fechaHora != null ? fechaHora : LocalDateTime.now();
    }

    public RegistroAuditoria(Usuario usuario, String accionRealizada, String entidadAfectada,
                             int idEntidadAfectada, String estadoAnterior, String estadoNuevo, String motivo) {
        this(0, usuario, accionRealizada, entidadAfectada, idEntidadAfectada, estadoAnterior, estadoNuevo, motivo, LocalDateTime.now());
    }

    public int getIdRegistro() {
        return idRegistro;
    }

    public void setIdRegistro(int idRegistro) {
        this.idRegistro = idRegistro;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        if (usuario != null) {
            this.idUsuario = usuario.getIdUsuario();
        }
    }

    public int getIdUsuario() {
        if (usuario != null) {
            return usuario.getIdUsuario();
        }
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getAccionRealizada() {
        return accionRealizada;
    }

    public void setAccionRealizada(String accionRealizada) {
        this.accionRealizada = accionRealizada;
    }

    public String getEntidadAfectada() {
        return entidadAfectada;
    }

    public void setEntidadAfectada(String entidadAfectada) {
        this.entidadAfectada = entidadAfectada;
    }

    public int getIdEntidadAfectada() {
        return idEntidadAfectada;
    }

    public void setIdEntidadAfectada(int idEntidadAfectada) {
        this.idEntidadAfectada = idEntidadAfectada;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(String estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(String estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public void generarRegistro() {
        // Lógica de registro o formateo
    }

    public String obtenerDetalle() {
        String actor = (usuario != null) ? "Usuario ID " + usuario.getIdUsuario() : (idUsuario > 0 ? "Usuario ID " + idUsuario : "Sistema");
        return String.format("[%s] Acción: %s sobre %s (ID: %d) por %s. Estado: %s -> %s. Motivo: %s",
                fechaHora != null ? fechaHora.toString() : "N/A",
                accionRealizada,
                entidadAfectada,
                idEntidadAfectada,
                actor,
                estadoAnterior != null ? estadoAnterior : "N/A",
                estadoNuevo != null ? estadoNuevo : "N/A",
                motivo != null ? motivo : "-");
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getRolUsuario() { return rolUsuario; }
    public void setRolUsuario(String rolUsuario) { this.rolUsuario = rolUsuario; }

    public String getIdEvento() { return idEvento; }
    public void setIdEvento(String idEvento) { this.idEvento = idEvento; }

    public String getHashPrevio() { return hashPrevio; }
    public void setHashPrevio(String hashPrevio) { this.hashPrevio = hashPrevio; }
    public String getHashRegistro() { return hashRegistro; }
    public void setHashRegistro(String hashRegistro) { this.hashRegistro = hashRegistro; }

    public String getNombreEvento() { return nombreEvento; }
    public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }

    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }

}
