package software.ulpgc.katas;

import com.google.gson.JsonParseException;
import software.ulpgc.katas.application.domain.Report;
import software.ulpgc.katas.application.ports.ReportWriter;
import software.ulpgc.katas.application.ports.TodoLoader;
import software.ulpgc.katas.application.usecases.ReportBuilder;
import software.ulpgc.katas.infrastructure.adapters.HttpTodoLoader;
import software.ulpgc.katas.infrastructure.adapters.JsonReportWriter;

import java.io.IOException;
import java.net.ConnectException;
import java.net.http.HttpTimeoutException;
import java.nio.file.Path;
import java.time.Duration;

public class Main {
    private static final String SERVICE = "https://jsonplaceholder.typicode.com";
    private static final Path OUTPUT = Path.of("resultado.json");

    public static void main(String[] args) throws InterruptedException {
        consult(SERVICE + "/todos?userId=1");
        consult(SERVICE + "/no_existe");
        consult(SERVICE + "/");
        consult("http://localhost:1/todos");
    }

    private static void consult(String url) throws InterruptedException {
        TodoLoader loader = new HttpTodoLoader(url, Duration.ofSeconds(10));
        ReportWriter writer = new JsonReportWriter(OUTPUT);
        System.out.println("GET " + url);
        try {
            Report report = new ReportBuilder().build(loader.load());
            writer.write(report);
            System.out.println("Guardadas " + report.total() + " tareas en " + OUTPUT);
        } catch (HttpTimeoutException e) {
            System.out.println("Error de tiempo de espera: el servicio no responde");
        } catch (ConnectException e) {
            System.out.println("Error de conexión: no se puede acceder al servicio");
        } catch (JsonParseException e) {
            System.out.println("Error de formato: la respuesta no es el JSON esperado");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
