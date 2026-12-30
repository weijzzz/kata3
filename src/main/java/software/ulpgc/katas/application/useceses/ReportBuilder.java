package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.Report;
import software.ulpgc.katas.application.domain.Todo;

import java.util.List;

public class ReportBuilder {
    public Report build(List<Todo> todos) {
        List<Report.Task> tasks = todos.stream()
                .filter(todo -> !todo.completed())
                .map(todo -> new Report.Task(todo.id(), todo.title()))
                .toList();
        return new Report(tasks, tasks.size());
    }
}