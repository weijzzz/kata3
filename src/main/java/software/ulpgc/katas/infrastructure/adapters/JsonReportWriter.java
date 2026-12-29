package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.katas.application.domain.Report;
import software.ulpgc.katas.application.ports.ReportWriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonReportWriter implements ReportWriter {
    private final Path path;

    public JsonReportWriter(Path path) {
        this.path = path;
    }

    @Override
    public void write(Report report) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        Files.writeString(path, gson.toJson(report), StandardCharsets.UTF_8);
    }
}