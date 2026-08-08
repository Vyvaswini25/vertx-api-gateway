import io.vertx.core.CompositeFuture;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;


public class AggregationService {

    private final ApiClient apiClient;

    public AggregationService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public Future<JsonObject> aggregate() {
        // Both calls are initiated before waiting for either result.
        Future<String> postFuture = apiClient.getPost();
        Future<String> userFuture = apiClient.getUser();

        return CompositeFuture.all(postFuture, userFuture)
                .map(ignored -> {
                    JsonObject postJson = new JsonObject(postFuture.result());
                    JsonObject userJson = new JsonObject(userFuture.result());

                    return new JsonObject()
                            .put("post_title", postJson.getString("title"))
                            .put("author_name", userJson.getString("name"));
                });
    }
}
