package apis;

import io.qameta.allure.*;
import models.SearchModel;
import org.testng.annotations.Test;
import utils.ConfigReader;
import utils.DataReader;

import static org.hamcrest.Matchers.*;

/**
 * ProductsAPI — Tests for all Products and Brands endpoints.
 *
 * <p>Covers:</p>
 * <ul>
 *   <li>TC01 — GET All Products List</li>
 *   <li>TC02 — POST To All Products List (unsupported method)</li>
 *   <li>TC03 — GET All Brands List</li>
 *   <li>TC04 — PUT To All Brands List (unsupported method)</li>
 *   <li>TC05 — POST To Search Product</li>
 *   <li>TC06 — POST To Search Product without search_product parameter</li>
 *   <li>BONUS — Search with different keywords</li>
 * </ul>
 *
 * @author ASMahrous
 */
@Epic("AutomationExercise API")
@Feature("Products & Brands")
public class ProductsAPI extends BaseAPI
{
    private final String productsEndpoint = ConfigReader.get("endpoint.getAllProducts");
    private final String brandsEndpoint   = ConfigReader.get("endpoint.getAllBrands");
    private final String searchEndpoint   = ConfigReader.get("endpoint.searchProduct");

    // ========================
    // TC01 — GET All Products
    // ========================

    @Test(priority = 1)
    @Story("Get All Products")
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC01 — GET /api/productsList should return 200 and a non-empty products list")
    public void getAllProducts()
    {
        spec()
        .when()
            .get(productsEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(200))
            .body("products",     notNullValue())
            .body("products.size()", greaterThan(0));
    }

    // ========================
    // TC02 — POST to Products (405)
    // ========================

    @Test(priority = 2)
    @Story("Get All Products")
    @Severity(SeverityLevel.NORMAL)
    @Description("TC02 — POST /api/productsList should return responseCode 405 — method not supported")
    public void postToProductsListShouldReturn405()
    {
        spec()
        .when()
            .post(productsEndpoint)
        .then()
            .statusCode(200)                         // HTTP wrapper is 200
            .body("responseCode", equalTo(405))      // API-level code is 405
            .body("message", containsString("This request method is not supported"));
    }

    // ========================
    // TC03 — GET All Brands
    // ========================

    @Test(priority = 3)
    @Story("Get All Brands")
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC03 — GET /api/brandsList should return 200 and a non-empty brands list")
    public void getAllBrands()
    {
        spec()
        .when()
            .get(brandsEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(200))
            .body("brands",       notNullValue())
            .body("brands.size()", greaterThan(0));
    }

    // ========================
    // TC04 — PUT to Brands (405)
    // ========================

    @Test(priority = 4)
    @Story("Get All Brands")
    @Severity(SeverityLevel.NORMAL)
    @Description("TC04 — PUT /api/brandsList should return responseCode 405 — method not supported")
    public void putToBrandsListShouldReturn405()
    {
        spec()
        .when()
            .put(brandsEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(405))
            .body("message", containsString("This request method is not supported"));
    }

    // ========================
    // TC05 — POST Search Product
    // ========================

    @Test(priority = 5)
    @Story("Search Product")
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC05 — POST /api/searchProduct with valid search_product param should return matching products")
    public void searchProductWithValidKeyword()
    {
        SearchModel search = DataReader.read("searchProduct.json", SearchModel.class);

        spec()
            .formParam("search_product", search.search_product)
        .when()
            .post(searchEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode",    equalTo(200))
            .body("products",        notNullValue())
            .body("products.size()", greaterThan(0));
    }

    // ========================
    // TC06 — Search without param (400)
    // ========================

    @Test(priority = 6)
    @Story("Search Product")
    @Severity(SeverityLevel.NORMAL)
    @Description("TC06 — POST /api/searchProduct without search_product param should return responseCode 400")
    public void searchProductWithoutParamShouldReturn400()
    {
        spec()
        .when()
            .post(searchEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(400))
            .body("message", containsString("Bad request"));
    }

    // ========================
    // BONUS — Search different keywords
    // ========================

    @Test(priority = 7)
    @Story("Search Product")
    @Severity(SeverityLevel.MINOR)
    @Description("BONUS — Search for 'tshirt' should return results")
    public void searchProductTshirt()
    {
        spec()
            .formParam("search_product", "tshirt")
        .when()
            .post(searchEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode",    equalTo(200))
            .body("products.size()", greaterThan(0));
    }

    @Test(priority = 8)
    @Story("Search Product")
    @Severity(SeverityLevel.MINOR)
    @Description("BONUS — Search for 'jeans' should return results")
    public void searchProductJeans()
    {
        spec()
            .formParam("search_product", "jeans")
        .when()
            .post(searchEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode",    equalTo(200))
            .body("products.size()", greaterThan(0));
    }

    @Test(priority = 9)
    @Story("Search Product")
    @Severity(SeverityLevel.MINOR)
    @Description("BONUS — Search for a keyword that returns no results")
    public void searchProductWithNoResults()
    {
        spec()
            .formParam("search_product", "xyznonexistentproduct999")
        .when()
            .post(searchEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(200))   // API still returns 200
            .body("products",     notNullValue()); // but products list may be empty
    }

    @Test(priority = 10)
    @Story("Get All Products")
    @Severity(SeverityLevel.MINOR)
    @Description("BONUS — Verify products list contains expected fields: id, name, price, brand")
    public void verifyProductListFields()
    {
        spec()
        .when()
            .get(productsEndpoint)
        .then()
            .statusCode(200)
            .body("products[0].id",    notNullValue())
            .body("products[0].name",  notNullValue())
            .body("products[0].price", notNullValue())
            .body("products[0].brand", notNullValue());
    }
}
