package expert.nbt.nutrimind.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public final class GameApiClient {
    private final RequestSpecification request;

    public GameApiClient(RequestSpecification request) {
        this.request = request;
    }

    public Map<String, Object> questInfo(int questId) {
        Response response = given().spec(request).get("/quests/" + questId);
        if (response.statusCode() != 200)
            throw new IllegalStateException("Load quest failed with HTTP " + response.statusCode());
        return response.jsonPath().getMap("quest");
    }

    public String startSoloGame(RoomApiClient.Room room) {
        Response response = given().spec(request)
                .body(Map.of("starting_level", 1))
                .post(room.path() + "/game-start");
        if (response.statusCode() / 100 != 2)
            throw new IllegalStateException("Start solo game failed with HTTP " + response.statusCode());
        return response.asString();
    }

    public void configureStarter(RoomApiClient.Room room, Map<String, Object> player,
                                 int questId, int cardKitId) {
        player.putAll(Map.of(
                "name", "Player One",
                "rq_id", questId,
                "card_kit_id", cardKitId,
                "quest_list", List.of(questId),
                "is_ready", true));
        Response response = given().spec(request).body(player)
                .put(room.path() + "/players/" + player.get("player_id"));
        if (response.statusCode() / 100 != 2)
            throw new IllegalStateException("Save starter failed with HTTP " + response.statusCode());
    }
}
