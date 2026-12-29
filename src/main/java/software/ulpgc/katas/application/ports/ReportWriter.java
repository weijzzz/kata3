package software.ulpgc.katas.application.ports;

import software.ulpgc.katas.application.domain.Report;

import java.io.IOException;

public interface ReportWriter {
    void write(Report report) throws IOException;
}