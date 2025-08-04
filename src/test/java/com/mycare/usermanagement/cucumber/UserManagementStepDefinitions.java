package com.mycare.usermanagement.cucumber;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycare.usermanagement.dto.UserLoginDto;
import com.mycare.usermanagement.dto.UserRegistrationDto;
import com.mycare.usermanagement.entity.User;
import com.mycare.usermanagement.repository.UserRepository;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class UserManagementStepDefinitions {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private Response response;
    private String adminAuth = "admin:admin123";
    private String regularUserEmail = "regularuser@example.com";
    private String regularUserPassword = "password123";

    @Before
    public void setUp() {
        // Clean up database before each scenario
        userRepository.deleteAll();
        userRepository.flush();
    }

    @Given("the application is running")
    public void theApplicationIsRunning() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    @When("I register a new user with the following details:")
    public void iRegisterANewUserWithTheFollowingDetails(DataTable dataTable) {
        List<Map<String, String>> userData = dataTable.asMaps(String.class, String.class);
        Map<String, String> user = userData.get(0);

        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
                .name(user.get("name"))
                .email(user.get("email"))
                .password(user.get("password"))
                .gender(User.Gender.valueOf(user.get("gender")))
                .build();

        response = given()
                .contentType(ContentType.JSON)
                .body(registrationDto)
                .when()
                .post("/api/users/register");
    }

    @When("I register a new user with email {string}")
    public void iRegisterANewUserWithEmail(String email) {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
                .name("Test User")
                .email(email)
                .password("password123")
                .gender(User.Gender.MALE)
                .build();

        response = given()
                .contentType(ContentType.JSON)
                .body(registrationDto)
                .when()
                .post("/api/users/register");
    }

    @Given("a user exists with email {string}")
    public void aUserExistsWithEmail(String email) {
        User user = User.builder()
                .name("Existing User")
                .email(email)
                .password(passwordEncoder.encode("password123"))
                .gender(User.Gender.MALE)
                .ipAddress("192.168.1.1")
                .country("United States")
                .role(User.Role.USER)
                .build();
        userRepository.save(user);
    }

    @Given("a user exists with email {string} and password {string}")
    public void aUserExistsWithEmailAndPassword(String email, String password) {
        User user = User.builder()
                .name("Test User")
                .email(email)
                .password(passwordEncoder.encode(password))
                .gender(User.Gender.MALE)
                .ipAddress("192.168.1.1")
                .country("United States")
                .role(User.Role.USER)
                .build();
        userRepository.save(user);
    }

    @When("I login with email {string} and password {string}")
    public void iLoginWithEmailAndPassword(String email, String password) {
        UserLoginDto loginDto = UserLoginDto.builder()
                .email(email)
                .password(password)
                .build();

        response = given()
                .contentType(ContentType.JSON)
                .body(loginDto)
                .when()
                .post("/api/users/login");
    }

    @Given("I am authenticated as an admin")
    public void iAmAuthenticatedAsAnAdmin() {
        // Admin credentials are configured in application-test.properties
    }

    @Given("I am authenticated as a regular user")
    public void iAmAuthenticatedAsARegularUser() {
        // Create a regular user for authentication if not exists
        if (!userRepository.existsByEmail(regularUserEmail)) {
            User user = User.builder()
                    .name("Regular User")
                    .email(regularUserEmail)
                    .password(passwordEncoder.encode(regularUserPassword))
                    .gender(User.Gender.MALE)
                    .ipAddress("192.168.1.1")
                    .country("United States")
                    .role(User.Role.USER)
                    .build();
            userRepository.save(user);
        }
    }

    @Given("there are multiple users in the system")
    public void thereAreMultipleUsersInTheSystem() {
        User user1 = User.builder()
                .name("User One")
                .email("user1@example.com")
                .password(passwordEncoder.encode("password123"))
                .gender(User.Gender.MALE)
                .ipAddress("192.168.1.1")
                .country("United States")
                .role(User.Role.USER)
                .build();

        User user2 = User.builder()
                .name("User Two")
                .email("user2@example.com")
                .password(passwordEncoder.encode("password123"))
                .gender(User.Gender.FEMALE)
                .ipAddress("192.168.1.2")
                .country("Canada")
                .role(User.Role.USER)
                .build();

        userRepository.save(user1);
        userRepository.save(user2);
    }

    @When("I request all users")
    public void iRequestAllUsers() {
        response = given()
                .auth().preemptive().basic("admin", "admin123")
                .when()
                .get("/api/users");
    }

    @When("I request all users as regular user")
    public void iRequestAllUsersAsRegularUser() {
        response = given()
                .auth().preemptive().basic(regularUserEmail, regularUserPassword)
                .when()
                .get("/api/users");
    }

    @When("I delete the user with email {string}")
    public void iDeleteTheUserWithEmail(String email) {
        response = given()
                .auth().preemptive().basic("admin", "admin123")
                .when()
                .delete("/api/users/" + email);
    }

    @When("I delete the user with email {string} as regular user")
    public void iDeleteTheUserWithEmailAsRegularUser(String email) {
        response = given()
                .auth().preemptive().basic(regularUserEmail, regularUserPassword)
                .when()
                .delete("/api/users/" + email);
    }

    @Then("the registration should be successful")
    public void theRegistrationShouldBeSuccessful() {
        response.then().statusCode(201);
    }

    @Then("the response should contain user details")
    public void theResponseShouldContainUserDetails() {
        response.then()
                .body("name", notNullValue())
                .body("email", notNullValue())
                .body("gender", notNullValue())
                .body("role", equalTo("USER"));
    }

    @Then("the user should have an IP address and country")
    public void theUserShouldHaveAnIPAddressAndCountry() {
        response.then()
                .body("ipAddress", notNullValue())
                .body("country", notNullValue());
    }

    @Then("the registration should fail with duplicate email error")
    public void theRegistrationShouldFailWithDuplicateEmailError() {
        response.then()
                .statusCode(400)
                .body("message", containsString("Email already registered"));
    }

    @Then("the login should be successful")
    public void theLoginShouldBeSuccessful() {
        response.then().statusCode(200);
    }

    @Then("the login should fail with invalid credentials error")
    public void theLoginShouldFailWithInvalidCredentialsError() {
        response.then()
                .statusCode(401)
                .body("message", containsString("Invalid email or password"));
    }

    @Then("I should receive a list of all users")
    public void iShouldReceiveAListOfAllUsers() {
        response.then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Then("I should receive an unauthorized error")
    public void iShouldReceiveAnUnauthorizedError() {
        response.then().statusCode(401);
    }

    @Then("the user should be deleted successfully")
    public void theUserShouldBeDeletedSuccessfully() {
        response.then().statusCode(204);
    }

    @Then("I should receive a user not found error")
    public void iShouldReceiveAUserNotFoundError() {
        response.then()
                .statusCode(404)
                .body("message", containsString("User not found"));
    }
}