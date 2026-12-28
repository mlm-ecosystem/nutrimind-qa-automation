package expert.nbt.nutrimind.api;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.config.TestConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.net.URI;
import java.time.Instant;
import java.util.Map;

import static io.restassured.RestAssured.given;

public final class AuthApiClient {
    private final RequestSpecification api;

    public AuthApiClient(TestConfig config) {
        URI game = URI.create(config.game(""));
        api = new RequestSpecBuilder().setBaseUri(game.getScheme() + "://" +
                game.getAuthority().replaceFirst("^play\\.", "api.") + "/v1/en")
                .setContentType(ContentType.JSON).build();
    }

    public AuthenticatedSession login(Credentials account) {
        Response response = given().spec(api).body(Map.of(
                "login", account.username(), "password", account.password(), "ref_id", ""))
                .post("/user/login");
        Map<String, Object> user = checked(response, "Login").jsonPath().getMap("data");
        String token = (String) user.get("access_token");
        if (token == null || token.isBlank()) throw new IllegalStateException("Missing login token");
        user.putIfAbsent("expire_at", Instant.now().getEpochSecond()
                + ((Number) user.get("expires")).longValue());
        RequestSpecification session = new RequestSpecBuilder().addRequestSpecification(api)
                .addHeader("Authorization", "Bearer " + token).build();
        return new AuthenticatedSession(session, user);
    }

    private static Response checked(Response response, String action) {
        if (response.statusCode() / 100 != 2)
            throw new IllegalStateException(action + " failed with HTTP " + response.statusCode());
        return response;
    }

    public record AuthenticatedSession(RequestSpecification request, Map<String, Object> user) { }
}
