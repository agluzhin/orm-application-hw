package dev.academy.api;

import dev.academy.service.EnrollmentService;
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
public class EnrollmentController {
  private final EnrollmentService service;

  @PostMapping("/courses/{id}/enrollments")
  @ResponseStatus(HttpStatus.CREATED)
  public Registration enroll(@PathVariable @Positive Long id, @Valid @RequestBody Student data) {
    return service.enroll(id, data.studentId());
  }

  @GetMapping("/courses/{id}/enrollments")
  public List<Registration> roster(@PathVariable @Positive Long id) {
    return service.roster(id);
  }

  @DeleteMapping("/courses/{id}/enrollments/{studentId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void leave(@PathVariable @Positive Long id, @PathVariable @Positive Long studentId) {
    service.leave(id, studentId);
  }

  @GetMapping("/users/{id}/enrollments")
  public List<Registration> coursesFor(@PathVariable @Positive Long id) {
    return service.coursesFor(id);
  }

  @PostMapping("/courses/{id}/reviews")
  @ResponseStatus(HttpStatus.CREATED)
  public ReviewView review(
      @PathVariable @Positive Long id,
      @RequestHeader("X-User-Id") @Positive Long actor,
      @Valid @RequestBody Review data) {
    return service.review(id, actor, data);
  }

  @GetMapping("/courses/{id}/reviews")
  public List<ReviewView> reviews(@PathVariable @Positive Long id) {
    return service.reviews(id);
  }
}
