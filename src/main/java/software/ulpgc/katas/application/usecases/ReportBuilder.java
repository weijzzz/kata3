package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.Report;
import software.ulpgc.katas.application.domain.Todo;

import java.util.List;

public class ReportBuilder {
    public Report build(List<Todo> todos) {
        List<String> titles = todos.stream()
                .filter(todo -> !todo.completed())
                .map(Todo::title)
                .toList();
        return new Report(titles, titles.size());
    }
}