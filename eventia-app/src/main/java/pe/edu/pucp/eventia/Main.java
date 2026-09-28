package pe.edu.pucp.eventia;

import pe.edu.pucp.eventia.bl.EspacioBL;
import pe.edu.pucp.eventia.bl.impl.EspacioBLImpl;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Pruebas Entidad Espacio ===");
        
        EspacioBL espacioBL = new EspacioBLImpl();

        // 1. Crear un Espacio de prueba
        Espacio nuevoEspacio = new Espacio();
        nuevoEspacio.setNombre("Auditorio Ciencias");
        nuevoEspacio.setTipoEspacio(TipoEspacio.AUDITORIO);
        nuevoEspacio.setUbicacion("Pabellón de Ciencias - 1er Piso");
        nuevoEspacio.setCapacidadMaxima(200);
        nuevoEspacio.setEstado(TipoEstadoRecurso.DISPONIBLE);

        // 2. Insertar Espacio
        System.out.println("Insertando espacio...");
        Espacio insertado = espacioBL.save(nuevoEspacio);
        System.out.println("Espacio insertado con ID: " + insertado.getIdEspacio());

        // 3. Listar Espacios
        System.out.println("Listando espacios disponibles:");
        List<Espacio> espacios = espacioBL.listarEspaciosDisponibles();
        for(Espacio e : espacios) {
            System.out.println("- " + e.getNombre() + " (Capacidad: " + e.getCapacidadMaxima() + ")");
        }
    }
}