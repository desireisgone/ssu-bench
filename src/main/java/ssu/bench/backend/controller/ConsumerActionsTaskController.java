package ssu.bench.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ssu.bench.backend.dtos.CreateTaskRequest;
import ssu.bench.backend.dtos.PaymentResponse;
import ssu.bench.backend.dtos.TaskResponse;
import ssu.bench.backend.service.TaskService;

import java.security.Principal;

@RestController
@RequestMapping("/tasks")
@PreAuthorize("hasRole('CONSUMER')")
@RequiredArgsConstructor
public class ConsumerActionsTaskController {
    private final TaskService service;

    @PostMapping("/create")
    public ResponseEntity<TaskResponse> createTask(@RequestBody @Valid CreateTaskRequest request,
                                                   Principal principal) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createTask(principal.getName(), request));
    }

    @PostMapping("/{taskId}/submit/{bidId}")
    public ResponseEntity<TaskResponse> submitTask(@PathVariable("taskId") @Valid @Positive long taskId,
                                                   @PathVariable("bidId") @Valid @Positive long bidId,
                                                   Principal principal) {
        return ResponseEntity
                .ok()
                .body(service.submitTask(principal.getName(), taskId, bidId));
    }

    @PostMapping("/{taskId}/reject/{bidId}")
    public ResponseEntity<?> rejectTask(@PathVariable("taskId") @Valid @Positive long taskId,
                                        @PathVariable("bidId") @Valid @Positive long bidId,
                                        Principal principal) {
        service.rejectBidOnTask(principal.getName(), taskId, bidId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{taskId}/complete/{bidId}")
    public ResponseEntity<PaymentResponse> completeTask(@PathVariable("taskId") @Valid @Positive long taskId,
                                                        @PathVariable("bidId") @Valid @Positive long bidId,
                                                        Principal principal) {
        return ResponseEntity
                .ok()
                .body(service.completeTask(principal.getName(), taskId, bidId));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<TaskResponse> cancelTask(@PathVariable("id") @Valid @Positive long taskId,
                                                   Principal principal) {
        return ResponseEntity
                .ok()
                .body(service.cancelTask(principal.getName(), taskId));
    }
}
