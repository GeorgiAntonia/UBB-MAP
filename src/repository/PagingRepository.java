package repository;

import util.paging.Page;
import util.paging.Pageable;

/** Repository that supports database-style paging. */
public interface PagingRepository<ID, E> extends Repository<ID, E> {
    /**
     * Finds one page of entities.
     *
     * @param pageable the requested page
     * @return the requested page and the total number of entities
     * @throws IllegalArgumentException if {@code pageable} is invalid or null
     */
    Page<E> findAllOnPage(Pageable pageable);
}
