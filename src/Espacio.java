public class Espacio {
    private String identificador;
    private String nombre;
    private TipoEspacio tipoEspacio;
    private String ubicacion;
    private int capacidadMaxima;
    private String equipamiento;
    public Espacio(String identificador,String nombre,TipoEspacio tipoEspacio,String ubicacion,
                   int capacidadMaxima,String equipamiento){
        this.identificador=identificador;
        this.nombre=nombre;
        this.tipoEspacio=tipoEspacio;
        this.ubicacion=ubicacion;
        this.capacidadMaxima=capacidadMaxima;
        this.equipamiento=equipamiento;
    }
    public String getIdentificador() {
        return identificador;
    }

    public Espacio setIdentificador(String identificador) {
        this.identificador = identificador;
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

}
