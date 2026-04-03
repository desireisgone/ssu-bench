package ssu.bench.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ssu.bench.backend.dtos.BidResponse;
import ssu.bench.backend.dtos.CreateTaskRequest;
import ssu.bench.backend.dtos.PaymentResponse;
import ssu.bench.backend.dtos.TaskResponse;
import ssu.bench.backend.enums.BidStatus;
import ssu.bench.backend.enums.TaskStatus;
import ssu.bench.backend.exceptions.BidNotFoundException;
import ssu.bench.backend.exceptions.NoPermissionsException;
import ssu.bench.backend.exceptions.TaskNotFoundException;
import ssu.bench.backend.models.Bid;
import ssu.bench.backend.models.Task;
import ssu.bench.backend.models.User;
import ssu.bench.backend.repository.BidRepository;
import ssu.bench.backend.repository.TasksRepository;
import ssu.bench.backend.repository.UsersRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {
    private final TasksRepository tasksRepository;
    private final UsersRepository usersRepository;
    private final BidRepository bidRepository;
    private final PaymentService paymentService;

    @Transactional
    public TaskResponse createTask(String username, CreateTaskRequest createTaskRequest) {
        User consumer = getUser(username);

        Task newTask = new Task();
        newTask.setTitle(createTaskRequest.getTitle());
        newTask.setDescription(createTaskRequest.getDescription());
        newTask.setPay(createTaskRequest.getPay());
        newTask.setStatus(TaskStatus.CREATED);
        newTask.setConsumer(consumer);
        newTask.setCreatedAt(OffsetDateTime.now());

        newTask = tasksRepository.save(newTask);

        log.atInfo()
                .setMessage("Created new task")
                .addKeyValue("task_id", newTask.getId())
                .log();

        return new TaskResponse(newTask);
    }

    @Transactional
    public TaskResponse submitTask(String username, long taskId, long bidId) {
        Task task = checkUserPermissions(username, taskId);
        checkTaskStatus(task, TaskStatus.COMPLETED);

        TaskResponse responseData = new TaskResponse(task);

        List<Bid> bids = bidRepository.findBidsByTaskId(taskId);
        bids.forEach(bid -> {
            bid.setStatus(bid.getId() == bidId
                    ? BidStatus.ACCEPTED
                    : BidStatus.REJECTED);
            if (bid.getId() == bidId) responseData.setExecutor(bid.getUser().getUsername());
        });

        if (responseData.getExecutor() == null) {
            log.atInfo()
                    .setMessage("Bid not found")
                    .addKeyValue("bid_id", bidId)
                    .log();
            throw new BidNotFoundException(bidId);
        }

        task.setStatus(TaskStatus.SUBMITTED);
        tasksRepository.save(task);
        bidRepository.saveAll(bids);

        log.atInfo()
                .setMessage("Task submitted successfully")
                .addKeyValue("task_id", taskId)
                .log();

        return responseData;
    }

    @Transactional
    public void rejectBidOnTask(String username, long taskId, long bidId) {
        checkUserPermissions(username, taskId);

        int rowsAffected = bidRepository.rejectBidByIdAndTaskId(bidId, taskId);
        if (rowsAffected == 0) {
            log.atInfo()
                    .setMessage("Bid not found")
                    .addKeyValue("bid_id", bidId)
                    .log();
            throw new BidNotFoundException(bidId);
        }

        log.atInfo()
                .setMessage("Reject bid")
                .addKeyValue("bid_id", bidId)
                .log();
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public PaymentResponse completeTask(String username, long taskId, long bidId) {
        Task task = checkUserPermissions(username, taskId);
        checkTaskStatus(task, TaskStatus.COMPLETED);

        Bid bid = bidRepository.findById(bidId).orElseThrow(() -> {
            log.atInfo()
                    .setMessage("Bid not found")
                    .addKeyValue("bid_id", bidId)
                    .log();
            return new BidNotFoundException(bidId);
        });

        if (bid.getTask().getId() != taskId || bid.getStatus() != BidStatus.ACCEPTED) {
            throw new NoPermissionsException("Invalid state of bid");
        }

        task.setStatus(TaskStatus.COMPLETED);
        tasksRepository.save(task);

        log.atInfo()
                .setMessage("Starting payment for task")
                .addKeyValue("task_id", taskId)
                .log();

        return paymentService.makePayment(task.getConsumer(), bid.getUser(), task);
    }

    @Transactional
    public TaskResponse cancelTask(String username, long taskId) {
        Task task = checkUserPermissions(username, taskId);
        checkTaskStatus(task, TaskStatus.COMPLETED);
        task.setStatus(TaskStatus.CANCELED);

        int rowsAffected = bidRepository.rejectWaitingBidByTaskId(taskId);
        tasksRepository.save(task);

        log.atInfo()
                .setMessage("Task canceled, bids rejected: " + rowsAffected)
                .addKeyValue("task_id", taskId)
                .log();

        return new TaskResponse(task);
    }

    public BidResponse bidOnTask(String username, long taskId) {
        User user = getUser(username);
        Task task = getTask(taskId);
        checkTaskStatus(task, TaskStatus.COMPLETED);
        checkTaskStatus(task, TaskStatus.CANCELED);

        Bid newBid = new Bid();
        newBid.setUser(user);
        newBid.setTask(task);
        newBid.setStatus(BidStatus.WAITING);
        newBid.setCreatedAt(OffsetDateTime.now());

        newBid = bidRepository.save(newBid);

        log.atInfo()
                .setMessage("Created new bid")
                .addKeyValue("bid_id", newBid.getId())
                .log();

        return new BidResponse(newBid);
    }

    public void sendOnReviewTask(String username, long taskId) {
        User user = getUser(username);
        Task task = getTask(taskId);

        if (!bidRepository.existsBidByTaskIdAndUserIdAndStatus(taskId, user.getId(), BidStatus.ACCEPTED)) {
            log.atInfo()
                    .setMessage("User's bid is not accepted")
                    .addKeyValue("username", username)
                    .addKeyValue("task_id", taskId)
                    .log();
            throw new NoPermissionsException("No permissions to send on review this task");
        }

        task.setStatus(TaskStatus.SENT);
        tasksRepository.save(task);

        log.atInfo()
                .setMessage("Task sent on review")
                .addKeyValue("task_id", taskId)
                .log();
    }

    public List<TaskResponse> getAllTasks(Pageable pageable) {
        Page<Task> tasks = tasksRepository.findAll(pageable);

        log.atInfo()
                .setMessage("Received tasks: " + tasks.getNumberOfElements())
                .log();

        return tasks
                .map(TaskResponse::new)
                .toList();
    }

    public TaskResponse getTaskById(long taskId) {
        Task task = getTask(taskId);
        String username = usersRepository.findExecutorUsernameByTaskId(taskId).orElse(null);
        return new TaskResponse(task, username);
    }

    public List<BidResponse> getBidsByTaskId(long taskId, Pageable pageable) {
        Page<Bid> bids = bidRepository.findBidsByTaskId(taskId, pageable);

        log.atInfo()
                .setMessage("Received bids: " + bids.getNumberOfElements())
                .addKeyValue("task_id", taskId)
                .log();

        return bids
                .map(BidResponse::new)
                .toList();
    }

    private User getUser(String username) {
        return usersRepository.findByUsername(username).orElseThrow(() -> {
            log.atInfo()
                    .setMessage("User not found")
                    .addKeyValue("username", username)
                    .log();
            return new UsernameNotFoundException(username);
        });
    }

    private Task getTask(long taskId) {
        return tasksRepository.findById(taskId).orElseThrow(() -> {
            log.atInfo()
                    .setMessage("Task not found")
                    .addKeyValue("task_id", taskId)
                    .log();
            return new TaskNotFoundException(taskId);
        });
    }

    private Task checkUserPermissions(String username, long taskId) {
        Task task = getTask(taskId);

        if (!task.getConsumer().getUsername().equals(username)) {
            log.atInfo()
                    .setMessage("Task is not owned by user")
                    .addKeyValue("username", username)
                    .addKeyValue("task_id", taskId)
                    .log();
            throw new NoPermissionsException("No permissions to manipulate this task");
        }
        return task;
    }

    private void checkTaskStatus(Task task, TaskStatus status) throws NoPermissionsException {
        if (status.equals(task.getStatus())) {
            log.atInfo()
                    .setMessage("Invalid action with task status: " + status.name())
                    .addKeyValue("task_id", task.getId())
                    .log();
            throw new NoPermissionsException("Cannot perform action with task in status: " + status.name());
        }
    }
}
