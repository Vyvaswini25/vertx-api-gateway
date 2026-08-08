import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AggregationServiceTest {

    @Test
    void shouldAggregatePostAndUserResponses() throws Exception {
        ApiClient fakeClient = new ApiClient() {
            @Override
            public Future<String> getPost() {
                return Future.succeededFuture(
                        new JsonObject().put("title", "Test Post").encode());
            }

            @Override
            public Future<String> getUser() {
                return Future.succeededFuture(
                        new JsonObject().put("name", "John Doe").encode());
            }
        };

        JsonObject result = new AggregationService(fakeClient)
                .aggregate()
                .toCompletionStage()
                .toCompletableFuture()
                .get();

        assertEquals("Test Post", result.getString("post_title"));
        assertEquals("John Doe", result.getString("author_name"));
    }

    @Test
    void shouldFailWhenDownstreamCallFails() {
        ApiClient fakeClient = new ApiClient() {
            @Override
            public Future<String> getPost() {
                return Future.failedFuture("Post API unavailable");
            }

            @Override
            public Future<String> getUser() {
                return Future.succeededFuture(
                        new JsonObject().put("name", "John Doe").encode());
            }
        };

        CompletableFuture<JsonObject> future = new AggregationService(fakeClient)
                .aggregate()
                .toCompletionStage()
                .toCompletableFuture();

        java.util.concurrent.CompletionException exception =
                org.junit.jupiter.api.Assertions.assertThrows(
                        java.util.concurrent.CompletionException.class,
                        future::join);

        assertEquals("Post API unavailable", exception.getCause().getMessage());
    }
}
