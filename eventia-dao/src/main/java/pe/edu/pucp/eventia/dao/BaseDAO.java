package pe.edu.pucp.eventia.dao;

import java.util.List;

/**
 * Contrato base para los DAO del proyecto Eventia.
 * T  = tipo de la entidad (ej. Espacio, Asistente, Evento...)
 * ID = tipo de la llave primaria (ej. Integer, String...)
 *
 *   Create -> save
 *   Read   -> load / listAll
 *   Update -> update
 *   Delete -> remove
 */
public interface BaseDAO<T, ID> {
    T save(T t);
    T update(T t);
    boolean remove(ID id);
    T load(ID id);
    List<T> listAll();
}