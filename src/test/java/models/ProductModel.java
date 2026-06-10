package models;

/**
 * ProductModel — POJO representing a single product from the API response.
 *
 * <p>Maps to the product objects inside the
 * {@code products} array returned by {@code /api/productsList}.</p>
 *
 * <p>Example JSON structure:</p>
 * <pre>
 * {
 *   "id": 1,
 *   "name": "Blue Top",
 *   "price": "Rs. 500",
 *   "brand": "Polo",
 *   "category": {
 *     "usertype": { "usertype": "Women" },
 *     "category": "Tops"
 *   }
 * }
 * </pre>
 *
 * @author ASMahrous
 */
public class ProductModel
{
    public int      id;
    public String   name;
    public String   price;
    public String   brand;
    public Category category;

    /** No-arg constructor required by GSON. */
    public ProductModel() {}

    // ── Nested classes matching the JSON structure ─────────────────────────

    public static class Category
    {
        public UserType usertype;
        public String   category;
    }

    public static class UserType
    {
        public String usertype;
    }

    @Override
    public String toString()
    {
        return "ProductModel{id=" + id + ", name='" + name + "', brand='" + brand + "'}";
    }
}
