import java.util.ArrayList;

public class Facultad {
    private String identificador;
    private String nombre;
    private ArrayList<Espacio> listaEspacios;
    public Facultad(String identificador,String nombre){
        this.identificador=identificador;
        this.nombre=nombre;
        this.listaEspacios=new ArrayList<>();
    }
    public String getIdentificador() {
        return identificador;
    }

    public Facultad setIdentificador(String identificador) {
        this.identificador = identificador;
        return this;
    }

    public String getNombre() {
        return nombre;
    }

    public Facultad setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public void addEspacio(Espacio espacio) {
        if (!this.listaEspacios.contains(espacio)) {
            this.listaEspacios.add(espacio);
            System.out.println("Espacio añadido con éxito a " + this.nombre);
        } else {
            System.out.println("Error: Este Espacio ya existe en esta Facultad.");
        }
    }

}
