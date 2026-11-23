package pe.edu.pucp.eventia.rest.dto.auditoria;

import java.io.Serializable;

public class AuditoriaDTO implements Serializable {
    private int idRegistro;
    private Integer idUsuario;
    private String usuario;
    private String rol;
    private String accion;
    private String idEvento;
    private String nombreEvento;
    private String estadoAnterior;
    private String estadoNuevo;
    private String motivo;
    private String fechaHora;
    private String hashPrevio;
    private String hash;

    public AuditoriaDTO() {}

    public int getIdRegistro() { return idRegistro; }
    public void setIdRegistro(int idRegistro) { this.idRegistro = idRegistro; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }

    public String getIdEvento() { return idEvento; }
    public void setIdEvento(String idEvento) { this.idEvento = idEvento; }

    public String getNombreEvento() { return nombreEvento; }
    public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }

    public String getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(String estadoAnterior) { this.estadoAnterior = estadoAnterior; }

    public String getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(String estadoNuevo) { this.estadoNuevo = estadoNuevo; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }

    public String getHashPrevio() { return hashPrevio; }
    public void setHashPrevio(String hashPrevio) { this.hashPrevio = hashPrevio; }

    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }
}

