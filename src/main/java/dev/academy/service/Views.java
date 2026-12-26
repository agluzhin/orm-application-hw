package dev.academy.service;

import dev.academy.domain.*;
import java.time.*;
import java.util.List;

public final class Views {
  private Views() {}

  public record UserView(Long id, String name, String email, Role role) {
    public static UserView of(User u) {
      return new UserView(u.getId(), u.getName(), u.getEmail(), u.getRole());
    }
  }

  public record ProfileView(Long id, Long userId, String bio, String avatarUrl) {}

  public record Named(Long id, String name) {}

  public record CourseView(
      Long id,
      String title,
      String description,
      Named category,
      Named teacher,
      String duration,
      LocalDate startDate,
      List<Named> tags) {
    public static CourseView of(Course c) {
      return new CourseView(
          c.getId(),
          c.getTitle(),
          c.getDescription(),
          new Named(c.getCategory().getId(), c.getCategory().getName()),
          new Named(c.getTeacher().getId(), c.getTeacher().getName()),
          c.getDuration(),
          c.getStartDate(),
          c.getTags().stream().map(t -> new Named(t.getId(), t.getName())).toList());
    }
  }

  public record Syllabus(CourseView course, List<ModuleView> modules) {}

  public record ModuleView(
      Long id,
      String title,
      int orderIndex,
      String description,
      List<LessonView> lessons,
      Long quizId) {
    public static ModuleView of(CourseModule m) {
      return new ModuleView(
          m.getId(),
          m.getTitle(),
          m.getOrderIndex(),
          m.getDescription(),
          m.getLessons().stream().map(LessonView::of).toList(),
          m.getQuiz() == null ? null : m.getQuiz().getId());
    }
  }

  public record LessonView(Long id, String title, String content, String videoUrl) {
    public static LessonView of(Lesson l) {
      return new LessonView(l.getId(), l.getTitle(), l.getContent(), l.getVideoUrl());
    }
  }

  public record Registration(
      Long id, Named student, Named course, LocalDate enrollDate, EnrollmentStatus status) {
    public static Registration of(Enrollment e) {
      return new Registration(
          e.getId(),
          new Named(e.getUser().getId(), e.getUser().getName()),
          new Named(e.getCourse().getId(), e.getCourse().getTitle()),
          e.getEnrollDate(),
          e.getStatus());
    }
  }

  public record Task(
      Long id, Long lessonId, String title, String description, LocalDate dueDate, int maxScore) {
    public static Task of(Assignment a) {
      return new Task(
          a.getId(),
          a.getLesson().getId(),
          a.getTitle(),
          a.getDescription(),
          a.getDueDate(),
          a.getMaxScore());
    }
  }

  public record Solution(
      Long id,
      Long assignmentId,
      Long studentId,
      Instant submittedAt,
      String content,
      Integer score,
      String feedback) {
    public static Solution of(Submission s) {
      return new Solution(
          s.getId(),
          s.getAssignment().getId(),
          s.getStudent().getId(),
          s.getSubmittedAt(),
          s.getContent(),
          s.getScore(),
          s.getFeedback());
    }
  }

  public record OptionView(Long id, String text) {}

  public record QuestionView(Long id, String text, QuestionType type, List<OptionView> options) {}

  public record QuizView(
      Long id, Long moduleId, String title, Integer timeLimit, List<QuestionView> questions) {
    public static QuizView of(Quiz q) {
      return new QuizView(
          q.getId(),
          q.getModule().getId(),
          q.getTitle(),
          q.getTimeLimit(),
          q.getQuestions().stream()
              .map(
                  p ->
                      new QuestionView(
                          p.getId(),
                          p.getText(),
                          p.getType(),
                          p.getOptions().stream()
                              .map(o -> new OptionView(o.getId(), o.getText()))
                              .toList()))
              .toList());
    }
  }

  public record Result(Long id, Long quizId, Long studentId, int score, Instant takenAt) {
    public static Result of(QuizSubmission s) {
      return new Result(
          s.getId(), s.getQuiz().getId(), s.getStudent().getId(), s.getScore(), s.getTakenAt());
    }
  }

  public record ReviewView(
      Long id, Long courseId, Long studentId, int rating, String comment, Instant createdAt) {
    public static ReviewView of(CourseReview r) {
      return new ReviewView(
          r.getId(),
          r.getCourse().getId(),
          r.getStudent().getId(),
          r.getRating(),
          r.getComment(),
          r.getCreatedAt());
    }
  }
}
