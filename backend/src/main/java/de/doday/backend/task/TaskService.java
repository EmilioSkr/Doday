package de.doday.backend.task;

import de.doday.backend.exceptions.NotFoundException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> findAll() {
        return repo.findAll(Sort.by("id"));
    }

    public Task findById(Long id) {
        return repo.findById(id).orElseThrow(
                () -> new NotFoundException("Aufgabe mit der ID " + id + " wurde nicht gefunden."));
    }

    public Task create(TaskRequest request) {
        TaskStatus status = resolveStatus(request, TaskStatus.OPEN);
        return repo.save(new Task(null, request.title().trim(), request.dueDate(), request.priority(), status));
    }

    public Task update(Long id, TaskRequest request) {
        Task existing = findById(id);
        existing.setTitle(request.title().trim());
        existing.setDueDate(request.dueDate());
        existing.setPriority(request.priority());
        existing.setStatus(resolveStatus(request, existing.getStatus()));
        return repo.save(existing);
    }

    /** Ändert nur den Status, damit gleichzeitige Änderungen an Titel oder Datum nicht überschrieben werden. */
    public Task updateStatus(Long id, TaskStatus status) {
        Task existing = findById(id);
        existing.setStatus(status);
        return repo.save(existing);
    }

    public void delete(Long id) {
        findById(id);
        repo.deleteById(id);
    }

    private static TaskStatus resolveStatus(TaskRequest request, TaskStatus current) {
        if (request.status() != null) {
            return request.status();
        }
        if (request.done() == null) {
            return current;
        }
        if (request.done()) {
            return TaskStatus.DONE;
        }
        return current == TaskStatus.DONE ? TaskStatus.OPEN : current;
    }
}
