package pl.mclista.core.http;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import org.jetbrains.annotations.NotNull;

public final class HttpAccessor {

  private static final Duration TIMEOUT = Duration.ofSeconds(10);

  private static final Gson GSON = new Gson();
  private static final HttpClient CLIENT = HttpClient.newBuilder()
      .connectTimeout(TIMEOUT)
      .build();

  private HttpAccessor() {}

  public static <V> CompletableFuture<V> makeResponse(
      @NotNull String url,
      @NotNull BiFunction<JsonObject, Integer, V> bodyFunction
  ) {
    HttpRequest request;
    try {
      request = HttpRequest.newBuilder(URI.create(url))
          .timeout(TIMEOUT)
          .GET()
          .build();
    } catch (IllegalArgumentException exception) {
      CompletableFuture<V> failed = new CompletableFuture<>();
      failed.completeExceptionally(exception);
      return failed;
    }

    return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(response -> {
          JsonObject jsonObject = GSON.fromJson(response.body(), JsonObject.class);
          return bodyFunction.apply(jsonObject, response.statusCode());
        });
  }
}
