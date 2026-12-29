package software.ulpgc.katas.application.ports;

import software.ulpgc.katas.application.domain.Todo;

import java.io.IOException;
import java.util.List;

public interface TodoLoader {
    List<Todo> load() throws IOException, InterruptedException;
}