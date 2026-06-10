package models;

/**
 * BrandModel — POJO representing a single brand from the API response.
 *
 * <p>Maps to the brand objects inside the
 * {@code brands} array returned by {@code /api/brandsList}.</p>
 *
 * <p>Example JSON structure:</p>
 * <pre>
 * {
 *   "id": 1,
 *   "brand": "Polo"
 * }
 * </pre>
 *
 * @author ASMahrous
 */
public class BrandModel
{
    public int    id;
    public String brand;

    /** No-arg constructor required by GSON. */
    public BrandModel() {}

    @Override
    public String toString()
    {
        return "BrandModel{id=" + id + ", brand='" + brand + "'}";
    }
}
