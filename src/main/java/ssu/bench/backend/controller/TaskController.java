package ssu.bench.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ssu.bench.backend.dtos.BidResponse;
import ssu.bench.backend.dtos.TaskResponse;
import ssu.bench.backend.service.TaskService;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService service;

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(@RequestBody PageRequest pageable) {
        return ResponseEntity
                .ok()
                .body(service.getAllTasks(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable("id") long taskId) {
        return ResponseEntity
                .ok()
                .body(service.getTaskById(taskId));
    }

    @GetMapping("/{id}/bids")
    public ResponseEntity<List<BidResponse>> getBidsByTaskId(@PathVariable("id") long taskId,
                                                             @RequestBody PageRequest pageable) {
        return ResponseEntity
                .ok()
                .body(service.getBidsByTaskId(taskId, pageable));
    }
}
