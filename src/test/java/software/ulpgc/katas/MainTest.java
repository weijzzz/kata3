package software.ulpgc.katas;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.application.ports.TodoLoader;
import software.ulpgc.katas.application.usecases.ReportBuilder;
import software.ulpgc.katas.infrastructure.adapters.HttpTodoLoader;
import software.ulpgc.katas.infrastructure.adapters.JsonReportWriter;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MainTest {
    private static final String INPUT = """
            [
              {"userId": 1, "id": 1, "title": "Comprar café", "completed": false},
              {"userId": 1, "id": 2, "title": "Estudiar IS2", "completed": true},
              {"userId": 1, "id": 3, "title": "Llamar al médico", "completed": false}
            ]
            """;

    private static final String EXPECTED = """
            {
              "tasks": [
                {"id": 1, "title": "Comprar café"},
                {"id": 3, "title": "Llamar al médico"}
              ],
              "total": 2
            }
            """;

    private static final String EMPTY = """
            {"tasks": [], "total": 0}
            """;

    private HttpServer server;

    @TempDir
    Path folder;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void knownResponse() throws Exception {
        assertJson(EXPECTED, resultOf(serve(200, INPUT)));
    }

    @Test
    void emptyList() throws Exception {
        assertJson(EMPTY, resultOf(serve(200, "[]")));
    }

    @Test
    void httpError() throws IOException {
        TodoLoader loader = loader(serve(500, "{}"));
        IOException error = assertThrows(IOException.class, loader::load);
        assertEquals("el servicio ha respondido con el estado 500", error.getMessage());
    }

    @Test
    void invalidJson() throws IOException {
        TodoLoader loader = loader(serve(200, "<html>Esto no es JSON</html>"));
        assertThrows(JsonParseException.class, loader::load);
    }

    @Test
    void emptyBody() throws IOException {
        TodoLoader loader = loader(serve(200, ""));
        assertThrows(JsonParseException.class, loader::load);
    }

    @Test
    void connectionError() {
        TodoLoader loader = loader("http://localhost:1/todos");
        assertThrows(ConnectException.class, loader::load);
    }

    @Test
    void timeout() throws IOException {
        try (ServerSocket silent = new ServerSocket(0)) {
            String url = "http://localhost:" + silent.getLocalPort();
            TodoLoader loader = new HttpTodoLoader(url, Duration.ofMillis(500));
            assertThrows(HttpTimeoutException.class, loader::load);
        }
    }

    private TodoLoader loader(String url) {
        return new HttpTodoLoader(url, Duration.ofSeconds(5));
    }

    private String resultOf(String url) throws Exception {
        Path path = folder.resolve("resultado.json");
        new JsonReportWriter(path).write(new ReportBuilder().build(loader(url).load()));
        return Files.readString(path);
    }

    private void assertJson(String expected, String actual) {
        assertEquals(JsonParser.parseString(expected), JsonParser.parseString(actual));
    }

    private String serve(int status, String body) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        return "http://localhost:" + server.getAddress().getPort();
    }

}