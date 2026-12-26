package dev.academy.api;

import dev.academy.service.ContentService;
import dev.academy.service.Inputs.*;
import dev.academy.service.Views.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ContentController {
  private final ContentService service;

  @PostMapping("/courses/{id}/modules")
  @ResponseStatus(HttpStatus.CREATED)
  public ModuleView createModule(
      @PathVariable @Positive Long id, @Valid @RequestBody ModuleData data) {
    return service.createModule(id, data);
  }

  @PutMapping("/modules/{id}")
  public ModuleView editModule(
      @PathVariable @Positive Long id, @Valid @RequestBody ModuleData data) {
    return service.editModule(id, data);
  }

  @DeleteMapping("/modules/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void removeModule(@PathVariable @Positive Long id) {
    service.removeModule(id);
  }

  @PostMapping("/modules/{id}/lessons")
  @ResponseStatus(HttpStatus.CREATED)
  public LessonView createLesson(
      @PathVariable @Positive Long id, @Valid @RequestBody LessonData data) {
    return service.createLesson(id, data);
  }

  @PutMapping("/lessons/{id}")
  public LessonView editLesson(
      @PathVariable @Positive Long id, @Valid @RequestBody LessonData data) {
    return service.editLesson(id, data);
  }

  @DeleteMapping("/lessons/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void removeLesson(@PathVariable @Positive Long id) {
    service.removeLesson(id);
  }
}
