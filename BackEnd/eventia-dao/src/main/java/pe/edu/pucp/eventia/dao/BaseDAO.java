package pe.edu.pucp.eventia.dao;

import java.util.List;


public interface BaseDAO<T, ID> {
    T save(T t);
    T update(T t);
    boolean remove(ID id);
    T load(ID id);
    List<T> listAll();
}