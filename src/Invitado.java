public class Invitado  extends Usuario{
    private String institucionExterna;
    private String motivoVisita;

    public Invitado(String documentoIdentidad,String nombres,String apellidoPaterno,String apellidoMaterno,
                    String correoElectronico,Boolean esActivo, String institucionExterna,String motivoVisita){
        super(documentoIdentidad,nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo);
        this.institucionExterna=institucionExterna;
        this.motivoVisita=motivoVisita;
    }
    public String getInstitucionExterna() {
        return institucionExterna;
    }

    public Invitado setInstitucionExterna(String institucionExterna) {
        this.institucionExterna = institucionExterna;
        return this;
    }

    public String getMotivoVisita() {
        return motivoVisita;
    }

    public Invitado setMotivoVisita(String motivoVisita) {
        this.motivoVisita = motivoVisita;
        return this;
    }

}
