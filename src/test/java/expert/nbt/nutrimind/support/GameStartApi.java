package expert.nbt.nutrimind.support;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.RequestOptions;
import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.config.TestConfig;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Corrects the starter's persisted QUEST configuration before the UI starts the game. */
public final class GameStartApi {
    private final Page page;
    private final String apiBaseUrl;

    public GameStartApi(Page page, TestConfig config) {
        this.page = page;
        URI gameUrl = URI.create(config.game(""));
        String apiHost = gameUrl.getHost().replaceFirst("^play\\.", "api.");
        apiBaseUrl = gameUrl.getScheme() + "://" + apiHost + "/v1/en";
    }

    public void configureStarter(Credentials user, String roomUuid, int questId, int cardKitId) {
        String token = accessToken(user);
        Map<String, Object> player = starter(roomUuid, token);
        String playerId = required(player.get("player_id"), "starter player ID");
        Map<String, Object> configured = new LinkedHashMap<>(player);
        configured.put("rq_id", questId);
        configured.put("card_kit_id", cardKitId);
        configured.put("is_ready", true);
        configured.put("quest_list", List.of(questId));
        require(page.request().put(api("/rooms/" + roomUuid + "/players/" + playerId), request(token, configured)),
                "configure game starter");
        page.evaluate("player => sessionStorage.setItem('player', JSON.stringify(player))", configured);
    }

    private String accessToken(Credentials user) {
        APIResponse response = require(page.request().post(api("/user/login"), RequestOptions.create().setData(Map.of(
                "login", user.username(), "password", user.password(), "ref_id", ""))), "API login");
        return required(nested(json(response, "login response"), "data").get("access_token"), "access token");
    }

    private Map<String, Object> starter(String roomUuid, String token) {
        List<Map<String, Object>> players = list(json(require(page.request().get(api("/rooms/" + roomUuid + "/players"),
                request(token, null)), "read room players"), "players response").get("players"), "room players");
        return players.stream().filter(player -> Boolean.TRUE.equals(player.get("is_starter"))).findFirst()
                .orElseThrow(() -> new IllegalStateException("Room has no starter player"));
    }

    private RequestOptions request(String token, Object data) {
        RequestOptions options = RequestOptions.create().setHeader("Authorization", "Bearer " + token);
        return data == null ? options : options.setData(data);
    }

    private APIResponse require(APIResponse response, String operation) {
        if (!response.ok()) throw new IllegalStateException("API " + operation + " failed: HTTP " + response.status());
        return response;
    }

    private String api(String path) { return apiBaseUrl + path; }

    private Map<String, Object> json(APIResponse response, String description) {
        return object(page.evaluate("value => JSON.parse(value)", response.text()), description);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> object(Object value, String description) {
        if (!(value instanceof Map<?, ?> map)) throw new IllegalStateException("Unexpected " + description);
        return (Map<String, Object>) map;
    }

    private Map<String, Object> nested(Map<String, Object> source, String key) {
        return object(source.get(key), key);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> list(Object value, String description) {
        if (!(value instanceof List<?> list)) throw new IllegalStateException("Unexpected " + description);
        return (List<Map<String, Object>>) list;
    }

    private String required(Object value, String description) {
        if (value == null || value.toString().isBlank()) throw new IllegalStateException("Missing " + description);
        return value.toString();
    }
}
