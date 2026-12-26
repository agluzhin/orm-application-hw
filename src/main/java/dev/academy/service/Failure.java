package dev.academy.service;

import org.springframework.data.jpa.repository.JpaRepository;

public class Failure extends RuntimeException {
  public enum Kind {
    MISSING,
    INVALID,
    CONFLICT,
    FORBIDDEN
  }

  private final Kind kind;

  public Failure(Kind kind, String message) {
    super(message);
    this.kind = kind;
  }

  public Kind kind() {
    return kind;
  }

  public static <T> T require(JpaRepository<T, Long> repository, Long id, String resource) {
    return repository
        .findById(id)
        .orElseThrow(() -> new Failure(Kind.MISSING, resource + " " + id + " was not found"));
  }

  public static void check(boolean valid, String reason) {
    if (!valid) throw new Failure(Kind.INVALID, reason);
  }

  public static void conflict(boolean conflict, String reason) {
    if (conflict) throw new Failure(Kind.CONFLICT, reason);
  }
}
