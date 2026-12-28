package expert.nbt.nutrimind.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

public final class RoomApiClient {
    private final RequestSpecification request;

    public RoomApiClient(RequestSpecification request) {
        this.request = request;
    }

    public Room createSoloRoom() {
        Response response = given().spec(request).body(Map.of(
                "name", "API Solo " + UUID.randomUUID(),
                "maximum_players", 1,
                "type", "quest",
                "password", "",
                "password_required", false)).post("/rooms");
        String uuid = checked(response, "Create room").jsonPath().getString("room.uuid");
        return new Room(UUID.fromString(uuid).toString());
    }

    public Map<String, Object> createStarter(Room room) {
        Response response = given().spec(request).body(Map.of(
                "name", "Player One",
                "gender_id", 1,
                "is_ready", false,
                "is_newbie", false,
                "is_starter", true,
                "password", "")).post(room.path() + "/players");
        return checked(response, "Create starter").jsonPath().getMap("player");
    }

    public void delete(Room room) {
        checked(given().spec(request).delete(room.path()), "Delete solo room");
    }

    private static Response checked(Response response, String action) {
        if (response.statusCode() / 100 != 2)
            throw new IllegalStateException(action + " failed with HTTP " + response.statusCode());
        return response;
    }

    public record Room(String uuid) {
        public String path() {
            return "/rooms/" + uuid;
        }
    }
}
