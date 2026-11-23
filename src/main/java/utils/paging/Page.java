package utils.paging;

/**
 * Represents a single page of elements along with the total count across all pages.
 * @param <E> the type of elements on the page
 */
public class Page<E> {
    private final Iterable<E> elementsOnPage;
    private final int totalNumberOfElements;

    /**
     * Creates a new {@code Page} instance.
     * @param elementsOnPage the elements contained on the current page
     * @param totalNumberOfElements the total number of elements available in storage
     */
    public Page(Iterable<E> elementsOnPage, int totalNumberOfElements) {
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * Returns the elements on this page.
     * @return an {@code Iterable} of elements
     */
    public Iterable<E> getElementsOnPage() {
        return elementsOnPage;
    }

    /**
     * Returns the total number of elements across all pages.
     * @return total element count
     */
    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }
}