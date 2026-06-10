package apis;

import io.qameta.allure.Allure;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.ConfigReader;

import static io.restassured.RestAssured.given;

/**
 * BaseAPI — Parent class for all API test classes.
 *
 * <p>Sets up Rest-Assured base URI once per suite, configures
 * Allure request/response logging so every API call is captured
 * in the HTML report, and prints suite/class banners to the console.</p>
 *
 * <h3>Lifecycle order:</h3>
 * <pre>
 *   @BeforeSuite  suiteSetup()        ← configure RestAssured base URI once
 *
 *     @BeforeClass  classSetup()      ← print class banner
 *       @BeforeMethod  methodSetup()  ← log test name to Allure
 *         @Test  yourTest()
 *       @AfterMethod   methodTeardown()
 *     @AfterClass   classTeardown()
 *
 *   @AfterSuite   suiteTeardown()
 * </pre>
 *
 * @author ASMahrous
 */
public class BaseAPI
{
    /** Tracks suite start time for duration reporting. */
    private static long suiteStartMs;

    // ========================
    // Suite Lifecycle
    // ========================

    @BeforeSuite
    public void suiteSetup()
    {
        suiteStartMs = System.currentTimeMillis();

        // Set base URI once — all tests inherit it
        RestAssured.baseURI = ConfigReader.get("base.url");

        // Enable global request/response logging to console
        RestAssured.filters(
                new RequestLoggingFilter(),
                new ResponseLoggingFilter()
        );

        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println(  "║        AutomationExercise — API Test Suite                   ║");
        System.out.println(  "╠══════════════════════════════════════════════════════════════╣");
        System.out.printf(   "║  Base URL : %-49s║%n", RestAssured.baseURI);
        System.out.printf(   "║  Started  : %-49s║%n", new java.util.Date());
        System.out.println(  "╚══════════════════════════════════════════════════════════════╝\n");
    }

    @AfterSuite
    public void suiteTeardown()
    {
        long elapsedSec = (System.currentTimeMillis() - suiteStartMs) / 1000;
        long min = elapsedSec / 60;
        long sec = elapsedSec % 60;

        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println(  "║        AutomationExercise — Suite Completed                  ║");
        System.out.println(  "╠══════════════════════════════════════════════════════════════╣");
        System.out.printf(   "║  Finished : %-49s║%n", new java.util.Date());
        System.out.printf(   "║  Duration : %d min %d sec%-39s║%n", min, sec, "");
        System.out.println(  "╚══════════════════════════════════════════════════════════════╝\n");
    }

    // ========================
    // Class Lifecycle
    // ========================

    @BeforeClass
    public void classSetup()
    {
        String className = getClass().getSimpleName();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.printf( "  ║  ▶ Starting : %-35s║%n", className);
        System.out.println("  ╚══════════════════════════════════════════════════╝");

        Allure.description("**Class:** `" + className + "`  \n" +
                "**Base URL:** " + RestAssured.baseURI);
    }

    @AfterClass
    public void classTeardown()
    {
        String className = getClass().getSimpleName();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.printf( "  ║  ✔ Finished : %-35s║%n", className);
        System.out.println("  ╚══════════════════════════════════════════════════╝\n");
    }

    // ========================
    // Method Lifecycle
    // ========================

    @BeforeMethod
    public void methodSetup(java.lang.reflect.Method method)
    {
        System.out.println("    ── Running: " + method.getName());
    }

    @AfterMethod
    public void methodTeardown(ITestResult result)
    {
        String status = result.getStatus() == ITestResult.SUCCESS ? "✔ PASS" : "✘ FAIL";
        System.out.println("    ── " + status + ": " + result.getMethod().getMethodName());
    }

    // ========================
    // Shared Request Spec
    // ========================

    /**
     * Returns a pre-configured {@link RequestSpecification} with:
     * <ul>
     *   <li>Allure filter — captures request + response in the HTML report</li>
     *   <li>Content-Type set to {@code application/x-www-form-urlencoded}</li>
     * </ul>
     *
     * <p>Use this as the starting point for every API call in subclasses:</p>
     * <pre>{@code
     * given(spec())
     *     .formParam("email", user.email)
     *     .formParam("password", user.password)
     * .when()
     *     .post(endpoint)
     * .then()
     *     .statusCode(200);
     * }</pre>
     *
     * @return a shared {@link RequestSpecification}
     */
    protected RequestSpecification spec()
    {
        return given()
                .filter(new AllureRestAssured())   // attach req+res to Allure report
                .contentType("application/x-www-form-urlencoded");
    }

    /**
     * Returns a spec with JSON content type.
     * Use when the API expects a JSON body instead of form-data.
     *
     * @return a shared {@link RequestSpecification} with JSON content type
     */
    protected RequestSpecification specJson()
    {
        return given()
                .filter(new AllureRestAssured())
                .contentType("application/json");
    }
}
