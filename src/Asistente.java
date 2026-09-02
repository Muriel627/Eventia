public class Asistente extends Usuario {

    public Asistente(String documentoIdentidad, String codigoPUCP, String nombres,String apellidoPaterno,String apellidoMaterno,
                     String correoElectronico,TipoEstado esActivo, TipoUsuario tipoUsuario){
        super(documentoIdentidad,codigoPUCP, nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo, tipoUsuario);
    }

}
