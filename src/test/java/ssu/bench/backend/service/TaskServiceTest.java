package ssu.bench.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ssu.bench.backend.dtos.BidResponse;
import ssu.bench.backend.dtos.CreateTaskRequest;
import ssu.bench.backend.dtos.TaskResponse;
import ssu.bench.backend.enums.BidStatus;
import ssu.bench.backend.enums.TaskStatus;
import ssu.bench.backend.exceptions.NoPermissionsException;
import ssu.bench.backend.models.Bid;
import ssu.bench.backend.models.Task;
import ssu.bench.backend.models.User;
import ssu.bench.backend.repository.BidRepository;
import ssu.bench.backend.repository.TasksRepository;
import ssu.bench.backend.repository.UsersRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock private TasksRepository tasksRepository;
    @Mock
    private UsersRepository usersRepository;
    @Mock private BidRepository bidRepository;
    @Mock private PaymentService paymentService;

    @InjectMocks
    private TaskService taskService;

    private User consumer;
    private User executor;
    private Task task;
    private final String CONSUMER_NAME = "customer_user";
    private final String EXECUTOR_NAME = "executor_user";
    private final long TASK_ID = 123;

    @BeforeEach
    void before() {
        consumer = User.builder().id(1).username(CONSUMER_NAME).build();
        executor = User.builder().id(2).username(EXECUTOR_NAME).build();

        task = new Task();
        task.setId(TASK_ID);
        task.setTitle("task title");
        task.setConsumer(consumer);
        task.setStatus(TaskStatus.CREATED);
        task.setPay(1);
    }

    @Test
    @DisplayName("Successful task creation")
    void givenValidData_whenCreateTask_thenSuccess() {
        CreateTaskRequest request = new CreateTaskRequest("title", "description", 1);
        when(usersRepository.findByUsername(CONSUMER_NAME)).thenReturn(Optional.of(consumer));
        when(tasksRepository
                .save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.createTask(CONSUMER_NAME, request);

        assertNotNull(response);
        assertEquals(TaskStatus.CREATED, response.getStatus());
        verify(tasksRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("Successful submit task")
    void givenValidData_whenSubmitTask_thenSuccess() {
        long bidId = 1;
        Bid bid = new Bid();
        bid.setId(bidId);
        bid.setUser(executor);

        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));
        when(bidRepository.findBidsByTaskId(TASK_ID)).thenReturn(List.of(bid));

        TaskResponse response = taskService.submitTask(CONSUMER_NAME, TASK_ID, bidId);

        assertEquals(TaskStatus.SUBMITTED, task.getStatus());
        assertEquals(BidStatus.ACCEPTED, bid.getStatus());
        assertEquals(EXECUTOR_NAME, response.getExecutor());
        verify(bidRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("Consumer is not an owner of task")
    void givenUserIsNotOwnerOfTask_whenSubmitTask_thenThrowsException() {
        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));

        assertThrows(NoPermissionsException.class, () ->
                taskService.submitTask("invalid", TASK_ID, 1)
        );
    }

    @Test
    @DisplayName("Successful complete")
    void givenValidData_whenCompleteTask_thenSuccess() {
        long bidId = 1L;
        Bid acceptedBid = new Bid();
        acceptedBid.setId(bidId);
        acceptedBid.setTask(task);
        acceptedBid.setUser(executor);
        acceptedBid.setStatus(BidStatus.ACCEPTED);

        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));
        when(bidRepository.findById(bidId)).thenReturn(Optional.of(acceptedBid));

        taskService.completeTask(CONSUMER_NAME, TASK_ID, bidId);

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        verify(paymentService).makePayment(consumer, executor, task);
    }

    @Test
    @DisplayName("Complete task throws if bid status is not ACCEPTED")
    void givenNotAcceptedBid_whenCompleteTask_thenThrowsException() {
        long bidId = 1L;
        Bid waitingBid = new Bid();
        waitingBid.setId(bidId);
        waitingBid.setTask(task);
        waitingBid.setStatus(BidStatus.WAITING);

        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));
        when(bidRepository.findById(bidId)).thenReturn(Optional.of(waitingBid));

        assertThrows(NoPermissionsException.class, () ->
                taskService.completeTask(CONSUMER_NAME, TASK_ID, bidId)
        );
    }

    @Test
    @DisplayName("Successful cancel")
    void givenValidData_whenCancelTask_thenSuccess() {
        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));

        taskService.cancelTask(CONSUMER_NAME, TASK_ID);

        assertEquals(TaskStatus.CANCELED, task.getStatus());
        verify(bidRepository).rejectWaitingBidByTaskId(TASK_ID);
    }

    @Test
    @DisplayName("Cannot cancel completed task")
    void givenCompletedTask_whenCancelTask_thenThrowsException() {
        task.setStatus(TaskStatus.COMPLETED);
        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));

        assertThrows(NoPermissionsException.class, () ->
                taskService.cancelTask(CONSUMER_NAME, TASK_ID)
        );
    }

    @Test
    @DisplayName("Successful bid on task")
    void givenValidData_whenBidOnTask_thenSuccess() {
        when(usersRepository.findByUsername(EXECUTOR_NAME)).thenReturn(Optional.of(executor));
        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));
        when(bidRepository.save(any(Bid.class))).thenAnswer(i -> i.getArgument(0));

        BidResponse response = taskService.bidOnTask(EXECUTOR_NAME, TASK_ID);

        assertNotNull(response);
        verify(bidRepository).save(any(Bid.class));
    }

    @Test
    @DisplayName("Successful send on review")
    void givenValidData_whenSendOnReviewTask_thenSuccess() {
        when(usersRepository.findByUsername(EXECUTOR_NAME)).thenReturn(Optional.of(executor));
        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));
        when(bidRepository.existsBidByTaskIdAndUserIdAndStatus(TASK_ID, 2, BidStatus.ACCEPTED))
                .thenReturn(true);

        taskService.sendOnReviewTask(EXECUTOR_NAME, TASK_ID);

        assertEquals(TaskStatus.SENT, task.getStatus());
    }

    @Test
    @DisplayName("Executor cannot send on review another task")
    void givenBidNotOwnedByThisExecutor_whenSendOnReviewTask_thenThrowsException() {
        when(usersRepository.findByUsername(EXECUTOR_NAME)).thenReturn(Optional.of(executor));
        when(tasksRepository.findById(TASK_ID)).thenReturn(Optional.of(task));
        when(bidRepository.existsBidByTaskIdAndUserIdAndStatus(anyLong(), anyInt(), any()))
                .thenReturn(false);

        assertThrows(NoPermissionsException.class, () ->
                taskService.sendOnReviewTask(EXECUTOR_NAME, TASK_ID)
        );
    }
}
