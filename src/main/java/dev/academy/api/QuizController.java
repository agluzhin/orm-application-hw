package dev.academy.api;

import dev.academy.service.Inputs.*;
import dev.academy.service.QuizService;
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
public class QuizController {
  private final QuizService service;

  @PostMapping("/modules/{id}/quiz")
  @ResponseStatus(HttpStatus.CREATED)
  public QuizView create(
      @PathVariable @Positive Long id,
      @RequestHeader("X-User-Id") @Positive Long actor,
      @Valid @RequestBody QuizData data) {
    return service.create(id, actor, data);
  }

  @GetMapping("/quizzes/{id}")
  public QuizView get(@PathVariable @Positive Long id) {
    return service.get(id);
  }

  @PutMapping("/quizzes/{id}")
  public QuizView edit(
      @PathVariable @Positive Long id,
      @RequestHeader("X-User-Id") @Positive Long actor,
      @Valid @RequestBody QuizData data) {
    return service.edit(id, actor, data);
  }

  @DeleteMapping("/quizzes/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void remove(
      @PathVariable @Positive Long id, @RequestHeader("X-User-Id") @Positive Long actor) {
    service.remove(id, actor);
  }

  @PostMapping("/quizzes/{id}/attempts")
  @ResponseStatus(HttpStatus.CREATED)
  public Result take(
      @PathVariable @Positive Long id,
      @RequestHeader("X-User-Id") @Positive Long actor,
      @Valid @RequestBody Attempt data) {
    return service.take(id, actor, data);
  }

  @GetMapping("/quizzes/{id}/attempts")
  public List<Result> byQuiz(
      @PathVariable @Positive Long id, @RequestHeader("X-User-Id") @Positive Long actor) {
    return service.byQuiz(id, actor);
  }

  @GetMapping("/users/{id}/attempts")
  public List<Result> byStudent(@PathVariable @Positive Long id) {
    return service.byStudent(id);
  }

  @GetMapping("/courses/{id}/attempts")
  public List<Result> byCourse(
      @PathVariable @Positive Long id, @RequestHeader("X-User-Id") @Positive Long actor) {
    return service.byCourse(id, actor);
  }
}
