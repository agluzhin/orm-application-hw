package dev.academy.api;

import dev.academy.service.CatalogService;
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
public class CatalogController {
  private final CatalogService service;

  @GetMapping("/categories")
  public List<Named> categories() {
    return service.categories();
  }

  @PostMapping("/categories")
  @ResponseStatus(HttpStatus.CREATED)
  public Named saveCategory(@Valid @RequestBody Label data) {
    return service.saveCategory(null, data);
  }

  @PutMapping("/categories/{id}")
  public Named saveCategory(@PathVariable @Positive Long id, @Valid @RequestBody Label data) {
    return service.saveCategory(id, data);
  }

  @DeleteMapping("/categories/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteCategory(@PathVariable @Positive Long id) {
    service.deleteCategory(id);
  }

  @GetMapping("/tags")
  public List<Named> tags() {
    return service.tags();
  }

  @PostMapping("/tags")
  @ResponseStatus(HttpStatus.CREATED)
  public Named saveTag(@Valid @RequestBody Label data) {
    return service.saveTag(null, data);
  }

  @PutMapping("/tags/{id}")
  public Named saveTag(@PathVariable @Positive Long id, @Valid @RequestBody Label data) {
    return service.saveTag(id, data);
  }

  @DeleteMapping("/tags/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteTag(@PathVariable @Positive Long id) {
    service.deleteTag(id);
  }

  @GetMapping("/courses")
  public List<CourseView> list() {
    return service.list();
  }

  @PostMapping("/courses")
  @ResponseStatus(HttpStatus.CREATED)
  public CourseView save(@Valid @RequestBody CourseData data) {
    return service.save(null, data);
  }

  @GetMapping("/courses/{id}")
  public Syllabus detail(@PathVariable @Positive Long id) {
    return service.detail(id);
  }

  @PutMapping("/courses/{id}")
  public CourseView save(@PathVariable @Positive Long id, @Valid @RequestBody CourseData data) {
    return service.save(id, data);
  }

  @DeleteMapping("/courses/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable @Positive Long id) {
    service.delete(id);
  }
}
