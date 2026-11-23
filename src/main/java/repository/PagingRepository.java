package repository;

import domain.entities.Entity;
import utils.paging.Page;
import utils.paging.Pageable;

/**
 * Extension of {@link Repository} supporting paginated retrieval of entities.
 * @param <ID> the type of the entity identifier
 * @param <E> the type of the entity
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * Retrieves a single page of entities according to the given {@link Pageable}.
     * @param pageable the pagination parameters
     * @return a {@link Page} containing the requested slice of entities and total count
     * @throws IllegalArgumentException if {@code pageable} is null
     */
    Page<E> findAllOnPage(Pageable pageable);
}