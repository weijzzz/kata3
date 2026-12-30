package software.ulpgc.katas.application.domain;

import java.util.List;

public record Report(List<Task> tasks, int total) {
    public record Task(int id, String title) {
    }
}