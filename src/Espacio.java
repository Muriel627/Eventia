public class Espacio {
    private String idEspacio;
    private String nombre;
    private TipoEspacio tipoEspacio;
    private String ubicacion;
    private int capacidadMaxima;
    private Oficina oficinaResponsable;
    private String equipamiento;
    public Espacio(String idEspacio,String nombre,TipoEspacio tipoEspacio,Oficina oficinaResponsable,
                   String ubicacion,int capacidadMaxima,String equipamiento){
        this.idEspacio= idEspacio;
        this.nombre=nombre;
        this.tipoEspacio=tipoEspacio;
        this.ubicacion=ubicacion;
        this.capacidadMaxima=capacidadMaxima;
        this.oficinaResponsable=oficinaResponsable;
        this.equipamiento=equipamiento;
    }
    public String getIdEspacio() {
        return idEspacio;
    }

    public Espacio setIdEspacio(String idEspacio) {
        this.idEspacio = idEspacio;
        return this;
    }

    public String getNombre() {
        return nombre;
    }

    public Espacio setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public TipoEspacio getTipoEspacio() {
        return tipoEspacio;
    }

    public Espacio setTipoEspacio(TipoEspacio tipoEspacio) {
        this.tipoEspacio = tipoEspacio;
        return this;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public Espacio setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
        return this;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public Espacio setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
        return this;
    }

    public String getEquipamiento() {
        return equipamiento;
    }

    public Espacio setEquipamiento(String equipamiento) {
        this.equipamiento = equipamiento;
        return this;
    }

    public Oficina getOficinaResponsable() {
        return oficinaResponsable;
    }

    public Espacio setOficinaResponsable(Oficina oficinaResponsable) {
        this.oficinaResponsable = oficinaResponsable;
        return this;
    }
}
