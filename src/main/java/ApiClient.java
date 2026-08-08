import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.ext.web.client.WebClient;


public class ApiClient {

    private static final String HOST = "jsonplaceholder.typicode.com";
    private static final int HTTPS_PORT = 443;

    private final WebClient webClient;

    public ApiClient(Vertx vertx) {
        this.webClient = WebClient.create(vertx);
    }


    protected ApiClient() {
        this.webClient = null;
    }

    public Future<String> getPost() {
        return webClient
                .get(HTTPS_PORT, HOST, "/posts/1")
                .ssl(true)
                .send()
                .compose(response -> {
                    if (response.statusCode() >= 200 && response.statusCode() < 300) {
                        return Future.succeededFuture(response.bodyAsString());
                    }
                    return Future.failedFuture(
                            "Post API returned HTTP " + response.statusCode());
                });
    }

    public Future<String> getUser() {
        return webClient
                .get(HTTPS_PORT, HOST, "/users/1")
                .ssl(true)
                .send()
                .compose(response -> {
                    if (response.statusCode() >= 200 && response.statusCode() < 300) {
                        return Future.succeededFuture(response.bodyAsString());
                    }
                    return Future.failedFuture(
                            "User API returned HTTP " + response.statusCode());
                });
    }
}
