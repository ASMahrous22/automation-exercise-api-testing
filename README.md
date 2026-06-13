# API Automation Testing Framework

A clean, structured REST API automation framework built on **Rest-Assured**,
**TestNG**, **Allure**, and **GSON** — targeting the
[AutomationExercise.com API](https://automationexercise.com/api_list).

---

## Table of Contents

1. [Tech Stack](#tech-stack)
2. [Project Structure](#project-structure)
3. [Setup & Installation](#setup--installation)
4. [Configuration](#configuration)
5. [Test Data](#test-data)
6. [API Endpoints Covered](#api-endpoints-covered)
7. [Running Tests](#running-tests)
8. [Viewing the Allure Report](#viewing-the-allure-report)
9. [Known Quirks & Fixes](#known-quirks--fixes)
10. [How to Add a New API Test Class](#how-to-add-a-new-api-test-class)

---

## Tech Stack

| Tool            | Version | Purpose                              |
|-----------------|---------|--------------------------------------|
| Java            | 24      | Language                             |
| Rest-Assured    | 5.5.7   | API request/response DSL             |
| TestNG          | 7.12.0  | Test runner and suite management     |
| Allure TestNG   | 2.35.1  | HTML reports                         |
| Allure RA       | 2.35.1  | Attach req/res to Allure report      |
| GSON            | 2.14.0  | JSON serialization/deserialization   |
| Maven           | 3.x     | Build and dependency management      |

---

## Project Structure

```
APIAutomation/
├── src/
│   └── test/
│       ├── java/
│       │   ├── apis/
│       │   │   ├── BaseAPI.java          ← parent for all API test classes
│       │   │   ├── ProductsAPI.java      ← products + brands + search tests
│       │   │   └── UserAccountAPI.java   ← user CRUD + login tests
│       │   │
│       │   ├── models/
│       │   │   ├── UserModel.java        ← POJO for user data
│       │   │   ├── ProductModel.java     ← POJO for product data
│       │   │   ├── BrandModel.java       ← POJO for brand data
│       │   │   └── SearchModel.java      ← POJO for search requests
│       │   │
│       │   └── utils/
│       │       ├── ConfigReader.java     ← reads config.properties
│       │       └── DataReader.java       ← reads JSON test data files
│       │
│       └── resources/
│           ├── config.properties         ← base URL + all endpoints
│           ├── allure.properties         ← allure results directory
│           └── testdata/
│               ├── createUser.json       ← full user registration data
│               ├── validLogin.json       ← valid email + password
│               ├── invalidLogin.json     ← wrong credentials
│               └── searchProduct.json   ← search keyword
│
├── testng-suites/
│   └── testng.xml                        ← register test classes here
│
├── target/
│   └── allure-results/                   ← auto-created by Allure
│
├── pom.xml
└── README.md
```

---

## Setup & Installation

### Prerequisites
- Java 24
- Maven 3.x
- IntelliJ IDEA
- [Allure CLI](https://allurereport.org/docs/install/) (for `allure serve`)

### Steps

```bash
# 1. Clone or extract the project
cd APIAutomation

# 2. Open in IntelliJ
#    File → Open → select folder → Open as Project

# 3. Load Maven dependencies
mvn dependency:resolve

# 4. Verify compilation
mvn test-compile
```

---

## Configuration

Edit `src/test/resources/config.properties`:

```properties
base.url=https://automationexercise.com

endpoint.getAllProducts=/api/productsList
endpoint.searchProduct=/api/searchProduct
endpoint.getAllBrands=/api/brandsList
endpoint.createAccount=/api/createAccount
endpoint.verifyLogin=/api/verifyLogin
endpoint.deleteAccount=/api/deleteAccount
endpoint.updateAccount=/api/updateAccount
endpoint.getUserDetail=/api/getUserDetailByEmail
```

Access any value in your test class:
```java
String baseUrl   = ConfigReader.get("base.url");
String endpoint  = ConfigReader.get("endpoint.getAllProducts");
```

---

## Test Data

All test data lives in `src/test/resources/testdata/` as JSON files.

### createUser.json — used by TC07, TC09, TC15
```json
{
  "name": "Ahmed Mahrous",
  "email": "ahmedmahrous_test@test.com",
  "password": "Test@1234",
  ...
}
```

> **Note:** The `email` field in `createUser.json` is intentionally a placeholder.
> `UserAccountAPI` overwrites it at runtime with a unique timestamped email — see
> [Known Quirks & Fixes](#known-quirks--fixes) for why.

### Reading in tests
```java
// Single object
UserModel user = DataReader.read("createUser.json", UserModel.class);

// Serialize back to JSON string (for logging/Allure)
String json = DataReader.toJson(user);
```

---

## API Endpoints Covered

### Products & Brands (`ProductsAPI.java`)

| # | Method | Endpoint | Expected Code | Test Name |
|---|--------|----------|---------------|-----------|
| TC01 | GET | /api/productsList | 200 | `getAllProducts` |
| TC02 | POST | /api/productsList | 405 | `postToProductsListShouldReturn405` |
| TC03 | GET | /api/brandsList | 200 | `getAllBrands` |
| TC04 | PUT | /api/brandsList | 405 | `putToBrandsListShouldReturn405` |
| TC05 | POST | /api/searchProduct | 200 | `searchProductWithValidKeyword` |
| TC06 | POST | /api/searchProduct (no param) | 400 | `searchProductWithoutParamShouldReturn400` |
| BONUS | POST | /api/searchProduct (tshirt) | 200 | `searchProductTshirt` |
| BONUS | POST | /api/searchProduct (jeans) | 200 | `searchProductJeans` |
| BONUS | POST | /api/searchProduct (no results) | 200 | `searchProductWithNoResults` |
| BONUS | GET | /api/productsList (field check) | 200 | `verifyProductListFields` |

### User Account (`UserAccountAPI.java`)

| # | Method | Endpoint | Expected Code | Test Name |
|---|--------|----------|---------------|-----------|
| TC07 | POST | /api/createAccount | 201 | `createUserAccount` |
| TC08 | DELETE | /api/deleteAccount | 200 | `deleteUserAccount` |
| TC09 | POST | /api/createAccount (exists) | 400 | `createUserAccountAlreadyExists` |
| TC10 | POST | /api/verifyLogin (valid) | 200 | `verifyLoginWithValidCredentials` |
| TC11 | POST | /api/verifyLogin (no email) | 400 | `verifyLoginWithoutEmailParam` |
| TC12 | DELETE | /api/verifyLogin | 405 | `deleteToVerifyLoginShouldReturn405` |
| TC13 | POST | /api/verifyLogin (invalid) | 404 | `verifyLoginWithInvalidCredentials` |
| TC14 | GET | /api/getUserDetailByEmail | 200 | `getUserDetailByEmail` |
| TC15 | PUT | /api/updateAccount | 200 | `updateUserAccount` |
| BONUS | DELETE | /api/deleteAccount (not exists) | 404 | `deleteNonExistentAccount` |
| BONUS | GET | /api/getUserDetailByEmail (invalid) | 404 | `getUserDetailWithInvalidEmail` |
| BONUS | POST | /api/verifyLogin (no password) | 400 | `verifyLoginWithoutPasswordParam` |

---

## Running Tests

```bash
# Run all tests in testng.xml
mvn test

# Run a specific test class
mvn test -Dtest=ProductsAPI

# Run a single test method
mvn test -Dtest=ProductsAPI#getAllProducts
```

---

## Viewing the Allure Report

```bash
# Recommended — generates and opens in browser
allure serve target/allure-results

# OR using Maven plugin
mvn allure:serve
```

The report shows:
- Pass / fail / skip breakdown per class
- Full request URL, headers, body for every API call
- Full response body and status code attached to each test
- Severity and story grouping via Allure annotations

---

## Known Quirks & Fixes

### 1. AutomationExercise API returns JSON with `text/html` Content-Type

The API always responds with `Content-Type: text/html; charset=UTF-8` even though
the body is pure JSON. Rest-Assured's default parser sees `text/html` and treats the
body as plain text, causing assertions like `.body("responseCode", equalTo(200))` to
fail with:

```
XML path responseCode doesn't match.
Expected: <200>
  Actual: <{"responseCode": 200, "products": [...]}> 
```

**Fix applied in `BaseAPI.spec()`:**

```java
protected RequestSpecification spec()
{
    // Register text/html as JSON for every request — must be done per-call,
    // not once in @BeforeSuite, because global RestAssured state can be
    // overwritten by filter chains.
    RestAssured.registerParser("text/html",                Parser.JSON);
    RestAssured.registerParser("text/html; charset=utf-8", Parser.JSON);
    RestAssured.registerParser("text/html; charset=UTF-8", Parser.JSON);
    RestAssured.defaultParser = Parser.JSON;

    return RestAssured.given()
            .filter(new AllureRestAssured())
            .log().all();
}
```

> **Why not in `@BeforeSuite`?**
> Setting `RestAssured.filters(...)` globally in `@BeforeSuite` replaces the entire
> filter chain and interferes with the per-request `AllureRestAssured` filter added
> in `spec()`. Keeping everything inside `spec()` makes it self-contained and
> matches the exact behavior of a plain `RestAssured.given()` call.

---

### 2. `createUserAccount` fails with `400 — Email already exists`

The AutomationExercise API is a shared public server. If a previous test run crashed
before `deleteUserAccount` could clean up, the email remains registered on the server
and the next run's `createUserAccount` gets a `400` instead of `201`.

**Fix applied in `UserAccountAPI`:**

A unique timestamped email is generated at the start of every run and shared across
all dependent tests via a class-level field:

```java
private String testEmail;

@Test(priority = 1)
public void createUserAccount()
{
    testEmail = "ahmedmahrous_" + System.currentTimeMillis() + "@test.com";

    spec()
        .formParam("email", testEmail)   // unique every run
        // ... other params
}
```

All dependent tests (`TC09`, `TC10`, `TC14`, `TC15`, `TC08`) then reference
`testEmail` directly instead of reading from `createUser.json`, so the entire
lifecycle — create → verify → update → delete — operates on the same fresh email
within a single run.

---

## How to Add a New API Test Class

1. Create `YourAPI.java` in `src/test/java/apis/`
2. Extend `BaseAPI`
3. Read the endpoint from `ConfigReader`
4. Use `spec()` as your request starting point
5. Register in `testng.xml`

```java
@Epic("AutomationExercise API")
@Feature("Your Feature")
public class YourAPI extends BaseAPI
{
    private final String endpoint = ConfigReader.get("endpoint.yourEndpoint");

    @Test
    @Story("Your Story")
    @Description("What this test verifies")
    public void yourTestMethod()
    {
        spec()
        .when()
            .get(endpoint)
        .then()
            .statusCode(200)
            .body("responseCode", equalTo(200));
    }
}
```

---

## Author

**ASMahrous** — EDGES Software Testing Diploma — API Automation Final Project.
