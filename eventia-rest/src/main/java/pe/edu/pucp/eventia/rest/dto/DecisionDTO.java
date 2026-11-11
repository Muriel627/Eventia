package pe.edu.pucp.eventia.rest.dto;

import java.io.Serializable;

public class DecisionDTO implements Serializable {
    private String decision;       // "APROBADO" o "RECHAZADO"
    private String motivo;
    private String observacion;
    private Integer idResponsable;
    private String responsable;

    public DecisionDTO() {}

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public Integer getIdResponsable() { return idResponsable; }
    public void setIdResponsable(Integer idResponsable) { this.idResponsable = idResponsable; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
}

