package ssu.bench.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssu.bench.backend.enums.TaskStatus;
import ssu.bench.backend.models.Task;

import java.time.OffsetDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TaskResponse {
    private long id;
    private String title;
    private String description;
    private long pay;
    private String consumer;
    private String executor;
    private TaskStatus status;
    private OffsetDateTime createdAt;

    public TaskResponse(Task task, String executorName) {
        this(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPay(),
                task.getConsumer().getUsername(),
                executorName,
                task.getStatus(),
                task.getCreatedAt()
        );
    }

    public TaskResponse(Task task) {
        this(task, null);
    }
}
