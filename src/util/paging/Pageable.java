package util.paging;

/** Describes one page in a paginated query. */
public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    /**
     * Creates a page request.
     *
     * @param pageNumber zero-based page number
     * @param pageSize number of elements on a page
     * @throws IllegalArgumentException if {@code pageNumber} is negative or {@code pageSize} is not positive
     */
    public Pageable(int pageNumber, int pageSize) {
        if (pageNumber < 0) throw new IllegalArgumentException("The page number cannot be negative!");
        if (pageSize <= 0) throw new IllegalArgumentException("The page size must be positive!");
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /** @return the zero-based page number */
    public int getPageNumber() { return pageNumber; }

    /** @return the number of elements per page */
    public int getPageSize() { return pageSize; }

    /** @return the zero-based SQL offset */
    public int getOffset() { return pageNumber * pageSize; }
}
