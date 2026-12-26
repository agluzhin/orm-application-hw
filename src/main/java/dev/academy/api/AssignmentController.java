package dev.academy.api;

import dev.academy.service.AssignmentService;
import dev.academy.service.Inputs.*;
import dev.academy.service.Views.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssignmentController {
  private final AssignmentService service;

  @PostMapping("/lessons/{id}/assignments")
  @ResponseStatus(HttpStatus.CREATED)
  public Task create(
      @PathVariable @Positive Long id,
      @RequestHeader("X-User-Id") @Positive Long actor,
      @Valid @RequestBody Homework data) {
    return service.create(id, actor, data);
  }

  @GetMapping("/lessons/{id}/assignments")
  public List<Task> tasks(@PathVariable @Positive Long id) {
    return service.tasks(id);
  }

  @GetMapping("/assignments/{id}")
  public Task get(@PathVariable @Positive Long id) {
    return service.get(id);
  }

  @PutMapping("/assignments/{id}")
  public Task edit(
      @PathVariable @Positive Long id,
      @RequestHeader("X-User-Id") @Positive Long actor,
      @Valid @RequestBody Homework data) {
    return service.edit(id, actor, data);
  }

  @DeleteMapping("/assignments/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void remove(
      @PathVariable @Positive Long id, @RequestHeader("X-User-Id") @Positive Long actor) {
    service.remove(id, actor);
  }

  @PostMapping("/assignments/{id}/submissions")
  @ResponseStatus(HttpStatus.CREATED)
  public Solution submit(
      @PathVariable @Positive Long id,
      @RequestHeader("X-User-Id") @Positive Long actor,
      @Valid @RequestBody Work data) {
    return service.submit(id, actor, data);
  }

  @GetMapping("/assignments/{id}/submissions")
  public List<Solution> byAssignment(
      @PathVariable @Positive Long id, @RequestHeader("X-User-Id") @Positive Long actor) {
    return service.byAssignment(id, actor);
  }

  @PutMapping("/submissions/{id}/grade")
  public Solution grade(
      @PathVariable @Positive Long id,
      @RequestHeader("X-User-Id") @Positive Long actor,
      @Valid @RequestBody Grade data) {
    return service.grade(id, actor, data);
  }

  @GetMapping("/users/{id}/submissions")
  public List<Solution> byStudent(@PathVariable @Positive Long id) {
    return service.byStudent(id);
  }
}
