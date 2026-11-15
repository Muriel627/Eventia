package pe.edu.pucp.eventia.rest.dto;

/** Evento aprobado con el estado de sus actas (para "Nueva acta" y "Registrar salida"). */
public class EventoParaActaDTO {
    private String idEvento;
    private String nombre;
    private String fecha;
    private String horaInicio;
    private String horaFin;
    private String estado;
    private String espacio;
    private String ubicacion;
    private int idOficina;
    private String oficina;
    private String organizador;
    private int idOrganizador;   // id (ASISTENTE) del organizador: la UI decide la propiedad por id, no por nombre
    private int inscritos;
    private String idActaRecepcion;
    private boolean recepcionFirmadaOrganizador;
    private String idActaSalida;

    public EventoParaActaDTO() {
    }

    public String getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(String idEvento) {
        this.idEvento = idEvento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getEspacio() {
        return espacio;
    }

    public void setEspacio(String espacio) {
        this.espacio = espacio;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public int getIdOficina() {
        return idOficina;
    }

    public void setIdOficina(int idOficina) {
        this.idOficina = idOficina;
    }

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    public String getOrganizador() {
        return organizador;
    }

    public int getIdOrganizador() {
        return idOrganizador;
    }

    public void setIdOrganizador(int idOrganizador) {
        this.idOrganizador = idOrganizador;
    }

    public void setOrganizador(String organizador) {
        this.organizador = organizador;
    }

    public int getInscritos() {
        return inscritos;
    }

    public void setInscritos(int inscritos) {
        this.inscritos = inscritos;
    }

    public String getIdActaRecepcion() {
        return idActaRecepcion;
    }

    public void setIdActaRecepcion(String idActaRecepcion) {
        this.idActaRecepcion = idActaRecepcion;
    }

    public boolean isRecepcionFirmadaOrganizador() {
        return recepcionFirmadaOrganizador;
    }

    public void setRecepcionFirmadaOrganizador(boolean recepcionFirmadaOrganizador) {
        this.recepcionFirmadaOrganizador = recepcionFirmadaOrganizador;
    }

    public String getIdActaSalida() {
        return idActaSalida;
    }

    public void setIdActaSalida(String idActaSalida) {
        this.idActaSalida = idActaSalida;
    }
}
