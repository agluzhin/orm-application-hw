package dev.academy.api;

import dev.academy.service.Inputs.*;
import dev.academy.service.PeopleService;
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
public class PeopleController {
  private final PeopleService service;

  @GetMapping("/users")
  public List<UserView> list() {
    return service.list();
  }

  @PostMapping("/users")
  @ResponseStatus(HttpStatus.CREATED)
  public UserView create(@Valid @RequestBody Person data) {
    return service.create(data);
  }

  @GetMapping("/users/{id}")
  public UserView get(@PathVariable @Positive Long id) {
    return service.get(id);
  }

  @PutMapping("/users/{id}")
  public UserView update(@PathVariable @Positive Long id, @Valid @RequestBody Person data) {
    return service.update(id, data);
  }

  @DeleteMapping("/users/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable @Positive Long id) {
    service.delete(id);
  }

  @GetMapping("/users/{id}/profile")
  public ProfileView profile(@PathVariable @Positive Long id) {
    return service.profile(id);
  }

  @PutMapping("/users/{id}/profile")
  public ProfileView profile(
      @PathVariable @Positive Long id, @Valid @RequestBody PersonalInfo data) {
    return service.profile(id, data);
  }

  @DeleteMapping("/users/{id}/profile")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void removeProfile(@PathVariable @Positive Long id) {
    service.removeProfile(id);
  }
}
