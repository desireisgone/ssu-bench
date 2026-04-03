package ssu.bench.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ssu.bench.backend.dtos.BidResponse;
import ssu.bench.backend.service.TaskService;

import java.security.Principal;

@RestController
@RequestMapping("/tasks")
@PreAuthorize("hasRole('EXECUTOR')")
@RequiredArgsConstructor
public class ExecutorActionsTaskController {
    private final TaskService service;

    @PostMapping("/{id}/bid")
    public ResponseEntity<BidResponse> bidOnTask(@PathVariable("id") long taskId,
                                                 Principal principal) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.bidOnTask(principal.getName(), taskId));
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<?> sendOnReviewTask(@PathVariable("id") long taskId,
                                           Principal principal) {
        service.sendOnReviewTask(principal.getName(), taskId);
        return ResponseEntity.ok().build();
    }
}
