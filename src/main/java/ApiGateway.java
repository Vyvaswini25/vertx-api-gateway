import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.json.JsonObject;


public class ApiGateway {

    private final AggregationService aggregationService;

    public ApiGateway(AggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    public void start(Vertx vertx) {
        HttpServer server = vertx.createHttpServer();

        server.requestHandler(request -> {
            if ("GET".equals(request.method().name()) && "/aggregate".equals(request.path())) {
                handleAggregate(request);
                return;
            }

            sendJson(request, 404, new JsonObject()
                    .put("error", "Endpoint not found")
                    .put("path", request.path()));
        });

        server.listen(8080)
                .onSuccess(serverInstance ->
                        System.out.println("API Gateway started on http://localhost:8080"))
                .onFailure(error ->
                        System.err.println("Failed to start server: " + error.getMessage()));
    }

    private void handleAggregate(HttpServerRequest request) {
        aggregationService.aggregate()
                .onSuccess(result -> sendJson(request, 200, result))
                .onFailure(error -> sendJson(request, 502, new JsonObject()
                        .put("error", "Failed to aggregate API responses")
                        .put("message", error.getMessage() == null
                                ? "Unknown downstream API error"
                                : error.getMessage())));
    }

    private void sendJson(HttpServerRequest request, int statusCode, JsonObject body) {
        request.response()
                .setStatusCode(statusCode)
                .putHeader("content-type", "application/json; charset=utf-8")
                .end(body.encodePrettily());
    }

    public static void main(String[] args) {
        Vertx vertx = Vertx.vertx();
        ApiClient apiClient = new ApiClient(vertx);
        AggregationService service = new AggregationService(apiClient);
        new ApiGateway(service).start(vertx);
    }
}
