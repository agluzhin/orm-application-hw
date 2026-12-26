package dev.academy.service;

import dev.academy.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;
import org.hibernate.validator.constraints.URL;

public final class Inputs {
  private Inputs() {}

  public record Person(
      @NotBlank @Size(max = 255) String name,
      @NotBlank @Email @Size(max = 255) String email,
      @NotNull Role role) {}

  public record PersonalInfo(
      @Size(max = 5000) String bio, @URL @Size(max = 2048) String avatarUrl) {}

  public record Label(@NotBlank @Size(max = 255) String name) {}

  public record CourseData(
      @NotBlank @Size(max = 255) String title,
      @Size(max = 10000) String description,
      @NotNull @Positive Long categoryId,
      @NotNull @Positive Long teacherId,
      @Size(max = 255) String duration,
      LocalDate startDate,
      @Size(max = 50) Set<@NotNull @Positive Long> tagIds) {}

  public record ModuleData(
      @NotBlank @Size(max = 255) String title,
      @NotNull @PositiveOrZero Integer orderIndex,
      @Size(max = 10000) String description) {}

  public record LessonData(
      @NotBlank @Size(max = 255) String title,
      @Size(max = 100000) String content,
      @URL @Size(max = 2048) String videoUrl) {}

  public record Student(@NotNull @Positive Long studentId) {}

  public record Homework(
      @NotBlank @Size(max = 255) String title,
      @NotBlank @Size(max = 10000) String description,
      LocalDate dueDate,
      @NotNull @Positive Integer maxScore) {}

  public record Work(@NotBlank @Size(max = 100000) String content) {}

  public record Grade(@NotNull @PositiveOrZero Integer score, @Size(max = 10000) String feedback) {}

  public record Choice(@NotBlank @Size(max = 2000) String text, @NotNull Boolean correct) {}

  public record Prompt(
      @NotBlank @Size(max = 5000) String text,
      @NotNull QuestionType type,
      @NotNull @Size(min = 2, max = 20) List<@NotNull @Valid Choice> options) {}

  public record QuizData(
      @NotBlank @Size(max = 255) String title,
      @Positive Integer timeLimit,
      @NotEmpty @Size(max = 100) List<@NotNull @Valid Prompt> questions) {}

  public record Attempt(
      @NotNull @Size(max = 100)
          Map<@NotNull @Positive Long, @NotNull @Size(max = 20) Set<@NotNull @Positive Long>>
              answers) {}

  public record Review(@NotNull @Min(1) @Max(5) Integer rating, @Size(max = 5000) String comment) {}
}
