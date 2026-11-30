package service;

import java.sql.SQLException;
import java.util.List;

/**
 * Generic CRUD service contract for domain entities in the Travel Booking System.
 *
 * @param <T>  the domain entity type
 * @param <ID> the entity identifier type
 */
public interface CrudService<T, ID> {

    /**
     * Persists a new entity.
     *
     * @param entity the entity to create
     * @throws SQLException if a database access error occurs
     */
    void create(T entity) throws SQLException;

    /**
     * Updates an existing entity.
     *
     * @param entity the entity with updated fields
     * @throws SQLException if a database access error occurs
     */
    void update(T entity) throws SQLException;

    /**
     * Deletes an entity by its identifier.
     *
     * @param id the entity identifier
     * @throws SQLException if a database access error occurs
     */
    void delete(ID id) throws SQLException;

    /**
     * Searches entities matching the given query string.
     *
     * @param query the search substring
     * @return list of matching entities
     * @throws SQLException if a database access error occurs
     */
    List<T> search(String query) throws SQLException;
}
