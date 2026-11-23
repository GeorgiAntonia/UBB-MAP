package util.paging;

import java.util.Collections;
import java.util.List;

/** Holds the elements and total element count for one page. */
public class Page<E> {
    private final List<E> elementsOnPage;
    private final long totalNumberOfElements;

    /**
     * Creates a page.
     *
     * @param elementsOnPage elements on the current page
     * @param totalNumberOfElements total number of matching elements
     */
    public Page(List<E> elementsOnPage, long totalNumberOfElements) {
        this.elementsOnPage = elementsOnPage == null ? Collections.emptyList() : List.copyOf(elementsOnPage);
        this.totalNumberOfElements = Math.max(0, totalNumberOfElements);
    }

    /** @return the elements on the current page */
    public List<E> getElementsOnPage() { return elementsOnPage; }

    /** @return the elements on the current page */
    public List<E> getContent() { return elementsOnPage; }

    /** @return the elements on the current page */
    public List<E> getElements() { return elementsOnPage; }

    /** @return the total number of matching elements */
    public long getTotalNumberOfElements() { return totalNumberOfElements; }

    /** @return the total number of matching elements */
    public long getTotalElements() { return totalNumberOfElements; }

    /** @return the page number, based on the supplied page size */
    public int getTotalNumberOfPages(int pageSize) {
        if (pageSize <= 0) throw new IllegalArgumentException("The page size must be positive!");
        return (int) ((totalNumberOfElements + pageSize - 1) / pageSize);
    }

    /** @return {@code true} if no elements are present on this page */
    public boolean isEmpty() { return elementsOnPage.isEmpty(); }
}
