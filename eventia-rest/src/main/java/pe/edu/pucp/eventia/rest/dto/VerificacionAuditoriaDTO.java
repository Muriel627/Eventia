package pe.edu.pucp.eventia.rest.dto;

/** Resultado de verificar la cadena de sellos de la bitacora (GET /auditoria/verificar). */
public class VerificacionAuditoriaDTO {
    private boolean integra;
    private int revisados;
    private int sinSello;
    private int primerAlterado;

    public boolean isIntegra() { return integra; }
    public void setIntegra(boolean integra) { this.integra = integra; }
    public int getRevisados() { return revisados; }
    public void setRevisados(int revisados) { this.revisados = revisados; }
    public int getSinSello() { return sinSello; }
    public void setSinSello(int sinSello) { this.sinSello = sinSello; }
    public int getPrimerAlterado() { return primerAlterado; }
    public void setPrimerAlterado(int primerAlterado) { this.primerAlterado = primerAlterado; }
}
