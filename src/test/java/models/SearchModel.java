package models;

/**
 * SearchModel — POJO representing a product search request body.
 *
 * <p>Used when POSTing to {@code /api/searchProduct}.</p>
 *
 * <p>Example JSON:</p>
 * <pre>
 * {
 *   "search_product": "top"
 * }
 * </pre>
 *
 * @author ASMahrous
 */
public class SearchModel
{
    public String search_product;

    /** No-arg constructor required by GSON. */
    public SearchModel() {}

    /**
     * @param searchTerm the keyword to search for
     */
    public SearchModel(String searchTerm)
    {
        this.search_product = searchTerm;
    }

    @Override
    public String toString()
    {
        return "SearchModel{search_product='" + search_product + "'}";
    }
}
