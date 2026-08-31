public class Asistente extends Usuario {
    private int codigoUniversitario;
    public Asistente(String documentoIdentidad,String nombres,String apellidoPaterno,String apellidoMaterno,
                     String correoElectronico,Boolean esActivo,int codigoUniversitario){
        super(documentoIdentidad,nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo);
        this.codigoUniversitario=codigoUniversitario;
    }
    public int getCodigoUniversitario() {
        return codigoUniversitario;
    }

    public Asistente setCodigoUniversitario(int codigoUniversitario) {
        this.codigoUniversitario = codigoUniversitario;
        return this;
    }
}
