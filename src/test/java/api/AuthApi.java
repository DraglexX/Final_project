package api;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthApi {

    public AuthResult signup(String email, String password, String name) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);
        body.put("submitPassword", password);
        if (name != null) body.put("name", name);

        Response resp = given()
                .spec(ApiSpec.spec())
                .body(body)
                .post("/signup")
                .then().extract().response();

        if (resp.statusCode() != 201 && resp.statusCode() != 200) {
            throw new IllegalStateException("Signup failed: " + resp.statusCode() + " " + resp.asString());
        }
        JsonPath jp = resp.jsonPath();
        AuthResult r = new AuthResult();
        r.id = jp.getInt("user.id");
        r.name = jp.getString("user.name");
        r.email = jp.getString("user.email");
        r.token = jp.getString("access_token.access_token"); // signup
        r.user = jp.getMap("user");
        return r;
    }

    public AuthResult signin(String email, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        Response resp = given()
                .spec(ApiSpec.spec())
                .body(body)
                .post("/signin")
                .then().extract().response();

        if (resp.statusCode() != 201 && resp.statusCode() != 200) {
            throw new IllegalStateException("Signin failed: " + resp.statusCode() + " " + resp.asString());
        }
        JsonPath jp = resp.jsonPath();
        AuthResult r = new AuthResult();
        r.id = jp.getInt("user.id");
        r.name = jp.getString("user.name");
        r.email = jp.getString("user.email");
        r.token = jp.getString("token.access_token"); // signin
        r.user = jp.getMap("user");
        return r;
    }

    public static class AuthResult {
        public Integer id;
        public String name;
        public String email;
        public String token;     // JWT
        public Map<String, Object> user;   // JSON user как строка
    }
}
