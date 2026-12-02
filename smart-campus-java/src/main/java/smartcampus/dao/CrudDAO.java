package smartcampus.dao;

import java.util.List;
import smartcampus.util.CampusException;

/**
 * Generic DAO contract demonstrating Abstraction and Polymorphism.
 */
public interface CrudDAO<T, ID> {
    void create(T entity) throws CampusException;
    List<T> findAll() throws CampusException;
    void update(T entity) throws CampusException;
    void delete(ID id) throws CampusException;
    List<T> search(String keyword) throws CampusException;
}
