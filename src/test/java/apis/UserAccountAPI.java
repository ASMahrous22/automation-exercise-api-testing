package apis;

import io.qameta.allure.*;
import io.restassured.response.Response;
import models.UserModel;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.ConfigReader;
import utils.DataReader;

import static org.hamcrest.Matchers.*;

/**
 * UserAccountAPI — Tests for all User Account endpoints.
 *
 * <p>Covers:</p>
 * <ul>
 *   <li>TC07  — POST Create/Register User Account</li>
 *   <li>TC08  — DELETE User Account</li>
 *   <li>TC09  — POST To Create/Register User Account (account already exists)</li>
 *   <li>TC10  — POST Verify Login with valid credentials</li>
 *   <li>TC11  — POST Verify Login without email parameter</li>
 *   <li>TC12  — DELETE To Verify Login (unsupported method)</li>
 *   <li>TC13  — POST Verify Login with invalid credentials</li>
 *   <li>TC14  — GET User Account Detail by Email</li>
 *   <li>TC15  — PUT Update User Account</li>
 *   <li>BONUS — Additional edge cases</li>
 * </ul>
 *
 * <p><b>Test order matters here</b> — create must run before login/update/delete.</p>
 *
 * @author ASMahrous
 */
@Epic("AutomationExercise API")
@Feature("User Account")
public class UserAccountAPI extends BaseAPI
{
    private final String createEndpoint     = ConfigReader.get("endpoint.createAccount");
    private final String loginEndpoint      = ConfigReader.get("endpoint.verifyLogin");
    private final String deleteEndpoint     = ConfigReader.get("endpoint.deleteAccount");
    private final String updateEndpoint     = ConfigReader.get("endpoint.updateAccount");
    private final String getUserEndpoint    = ConfigReader.get("endpoint.getUserDetail");

    // ========================
    // TC07 — Create Account
    // ========================

    @Test(priority = 1)
    @Story("Create User Account")
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC07 — POST /api/createAccount with valid data should return responseCode 201")
    public void createUserAccount()
    {
        UserModel user = DataReader.read("createUser.json", UserModel.class);

        spec()
            .formParam("name",         user.name)
            .formParam("email",        user.email)
            .formParam("password",     user.password)
            .formParam("title",        user.title)
            .formParam("birth_date",   user.birth_date)
            .formParam("birth_month",  user.birth_month)
            .formParam("birth_year",   user.birth_year)
            .formParam("firstname",    user.firstname)
            .formParam("lastname",     user.lastname)
            .formParam("company",      user.company)
            .formParam("address1",     user.address1)
            .formParam("address2",     user.address2)
            .formParam("country",      user.country)
            .formParam("zipcode",      user.zipcode)
            .formParam("state",        user.state)
            .formParam("city",         user.city)
            .formParam("mobile_number",user.mobile_number)
        .when()
            .post(createEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(201))
            .body("message", equalTo("User created!"));
    }

    // ========================
    // TC09 — Create Account that already exists
    // ========================

    @Test(priority = 2, dependsOnMethods = "createUserAccount")
    @Story("Create User Account")
    @Severity(SeverityLevel.NORMAL)
    @Description("TC09 — POST /api/createAccount with existing email should return responseCode 400")
    public void createUserAccountAlreadyExists()
    {
        UserModel user = DataReader.read("createUser.json", UserModel.class);

        spec()
            .formParam("name",         user.name)
            .formParam("email",        user.email)         // same email as TC07
            .formParam("password",     user.password)
            .formParam("title",        user.title)
            .formParam("birth_date",   user.birth_date)
            .formParam("birth_month",  user.birth_month)
            .formParam("birth_year",   user.birth_year)
            .formParam("firstname",    user.firstname)
            .formParam("lastname",     user.lastname)
            .formParam("company",      user.company)
            .formParam("address1",     user.address1)
            .formParam("address2",     user.address2)
            .formParam("country",      user.country)
            .formParam("zipcode",      user.zipcode)
            .formParam("state",        user.state)
            .formParam("city",         user.city)
            .formParam("mobile_number",user.mobile_number)
        .when()
            .post(createEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(400))
            .body("message", equalTo("Email already exists!"));
    }

    // ========================
    // TC10 — Verify Login (valid)
    // ========================

    @Test(priority = 3, dependsOnMethods = "createUserAccount")
    @Story("Verify Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC10 — POST /api/verifyLogin with valid credentials should return responseCode 200")
    public void verifyLoginWithValidCredentials()
    {
        UserModel user = DataReader.read("validLogin.json", UserModel.class);

        spec()
            .formParam("email",    user.email)
            .formParam("password", user.password)
        .when()
            .post(loginEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(200))
            .body("message", equalTo("User exists!"));
    }

    // ========================
    // TC11 — Verify Login without email
    // ========================

    @Test(priority = 4)
    @Story("Verify Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("TC11 — POST /api/verifyLogin without email param should return responseCode 400")
    public void verifyLoginWithoutEmailParam()
    {
        spec()
            .formParam("password", "Test@1234")
            // intentionally no email param
        .when()
            .post(loginEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(400))
            .body("message", containsString("Bad request"));
    }

    // ========================
    // TC12 — DELETE to verifyLogin (405)
    // ========================

    @Test(priority = 5)
    @Story("Verify Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("TC12 — DELETE /api/verifyLogin should return responseCode 405 — method not supported")
    public void deleteToVerifyLoginShouldReturn405()
    {
        spec()
        .when()
            .delete(loginEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(405))
            .body("message", containsString("This request method is not supported"));
    }

    // ========================
    // TC13 — Verify Login (invalid credentials)
    // ========================

    @Test(priority = 6)
    @Story("Verify Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("TC13 — POST /api/verifyLogin with invalid credentials should return responseCode 404")
    public void verifyLoginWithInvalidCredentials()
    {
        UserModel user = DataReader.read("invalidLogin.json", UserModel.class);

        spec()
            .formParam("email",    user.email)
            .formParam("password", user.password)
        .when()
            .post(loginEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(404))
            .body("message", equalTo("User not found!"));
    }

    // ========================
    // TC14 — GET User Detail by Email
    // ========================

    @Test(priority = 7, dependsOnMethods = "createUserAccount")
    @Story("Get User Detail")
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC14 — GET /api/getUserDetailByEmail should return user details for the given email")
    public void getUserDetailByEmail()
    {
        UserModel user = DataReader.read("validLogin.json", UserModel.class);

        spec()
            .queryParam("email", user.email)
        .when()
            .get(getUserEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode",  equalTo(200))
            .body("user",          notNullValue())
            .body("user.email",    equalTo(user.email));
    }

    // ========================
    // TC15 — PUT Update User Account
    // ========================

    @Test(priority = 8, dependsOnMethods = "createUserAccount")
    @Story("Update User Account")
    @Severity(SeverityLevel.NORMAL)
    @Description("TC15 — PUT /api/updateAccount with valid data should return responseCode 200")
    public void updateUserAccount()
    {
        UserModel user = DataReader.read("createUser.json", UserModel.class);

        spec()
            .formParam("name",         "Ahmed Updated")   // updated name
            .formParam("email",        user.email)
            .formParam("password",     user.password)
            .formParam("title",        user.title)
            .formParam("birth_date",   user.birth_date)
            .formParam("birth_month",  user.birth_month)
            .formParam("birth_year",   user.birth_year)
            .formParam("firstname",    "Ahmed")
            .formParam("lastname",     "Updated")
            .formParam("company",      user.company)
            .formParam("address1",     user.address1)
            .formParam("address2",     user.address2)
            .formParam("country",      user.country)
            .formParam("zipcode",      user.zipcode)
            .formParam("state",        user.state)
            .formParam("city",         user.city)
            .formParam("mobile_number",user.mobile_number)
        .when()
            .put(updateEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(200))
            .body("message", equalTo("User updated!"));
    }

    // ========================
    // TC08 — Delete Account (run last)
    // ========================

    @Test(priority = 9, dependsOnMethods = "createUserAccount")
    @Story("Delete User Account")
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC08 — DELETE /api/deleteAccount with valid credentials should return responseCode 200")
    public void deleteUserAccount()
    {
        UserModel user = DataReader.read("validLogin.json", UserModel.class);

        spec()
            .formParam("email",    user.email)
            .formParam("password", user.password)
        .when()
            .delete(deleteEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(200))
            .body("message", equalTo("Account deleted!"));
    }

    // ========================
    // BONUS — Delete non-existent account
    // ========================

    @Test(priority = 10)
    @Story("Delete User Account")
    @Severity(SeverityLevel.MINOR)
    @Description("BONUS — DELETE /api/deleteAccount with non-existent email should return responseCode 404")
    public void deleteNonExistentAccount()
    {
        spec()
            .formParam("email",    "doesnotexist@nowhere.com")
            .formParam("password", "whatever123")
        .when()
            .delete(deleteEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(404));
    }

    // ========================
    // BONUS — GET user detail with invalid email
    // ========================

    @Test(priority = 11)
    @Story("Get User Detail")
    @Severity(SeverityLevel.MINOR)
    @Description("BONUS — GET /api/getUserDetailByEmail with non-existent email should return 404")
    public void getUserDetailWithInvalidEmail()
    {
        spec()
            .queryParam("email", "notregistered@test.com")
        .when()
            .get(getUserEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(404))
            .body("message", containsString("Account not found"));
    }

    // ========================
    // BONUS — Verify login with missing password
    // ========================

    @Test(priority = 12)
    @Story("Verify Login")
    @Severity(SeverityLevel.MINOR)
    @Description("BONUS — POST /api/verifyLogin without password param should return responseCode 400")
    public void verifyLoginWithoutPasswordParam()
    {
        spec()
            .formParam("email", "someuser@test.com")
            // intentionally no password param
        .when()
            .post(loginEndpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(400));
    }
}
