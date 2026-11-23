package pe.edu.pucp.eventia.rest.dto.evento;

import java.util.ArrayList;
import java.util.List;
import pe.edu.pucp.eventia.rest.dto.aprobacion.PasoAprobacionDTO;

public class SeguimientoDTO {
    public String idEvento;
    public String nombre;
    public String descripcion;
    public String tipoEvento;
    public String tipoModalidad;
    public String estado;
    public String fecha;
    public String horaInicio;
    public String horaFin;
    public int capacidad;
    public String urlTransmision;
    public String motivoCancelacion;
    public int idEspacio;
    public String espacio;
    public String ubicacion;
    public int capacidadMaximaEspacio;
    public int idOrganizador;
    public String organizador;
    public String codigoOrganizador;
    public String correoOrganizador;
    public String fechaSolicitud;
    public int inscritos;
    public int enConflicto;
    public List<String> requisitos = new ArrayList<>();
    public List<PasoAprobacionDTO> pasos = new ArrayList<>();
    public String idActaRecepcion;
    public String fechaRecepcion;
    public String estadoEspacioRecepcion;
    public String idActaSalida;
    public String fechaSalida;
    public Integer puntaje;
    public Boolean vistado;
    public Boolean huboDanios;
    public String detalleDanios;

    public SeguimientoDTO() {
    }
}
