package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoUsuario;

import java.util.ArrayList;

public class Autoridad extends Asistente {
    private ArrayList<RegistroAprobacion> listaSolicitudes;

    public Autoridad(String documentoIdentidad, String codigoPUCP, String nombres, String apellidoPaterno,
                     String apellidoMaterno, String correoElectronico, TipoEstado esActivo,
                     TipoUsuario tipoUsuario) {
        super(documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno, correoElectronico,
                esActivo, tipoUsuario);
        this.listaSolicitudes = new ArrayList<>();
    }

    public void agregarSolicitud(RegistroAprobacion solicitud) {
        this.listaSolicitudes.add(solicitud);
    }

    public boolean aprobarSolicitud(RegistroAprobacion solicitud) {
        if (!listaSolicitudes.contains(solicitud)) {
            return false;
        }
        return solicitud.aprobar();
    }

    public boolean rechazarSolicitud(RegistroAprobacion solicitud, String motivo) {
        if (!listaSolicitudes.contains(solicitud)) {
            return false;
        }
        return solicitud.rechazar(motivo);
    }
}
