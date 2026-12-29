package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.katas.application.domain.Todo;
import software.ulpgc.katas.application.ports.TodoLoader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class HttpTodoLoader implements TodoLoader {
    private final String url;
    private final Duration timeout;
    private final HttpClient client;

    public HttpTodoLoader(String url, Duration timeout) {
        this.url = url;
        this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public List<Todo> load() throws IOException, InterruptedException {
        HttpResponse<String> response = client.send(request(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("el servicio ha respondido con el estado " + response.statusCode());
        }
        return deserialize(response.body());
    }

    private HttpRequest request() {
        return HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(url))
                .timeout(timeout)
                .build();
    }

    private List<Todo> deserialize(String json) {
        Todo[] todos = new Gson().fromJson(json, Todo[].class);
        if (todos == null) {
            throw new JsonParseException("la respuesta está vacía");
        }
        return List.of(todos);
    }
}
