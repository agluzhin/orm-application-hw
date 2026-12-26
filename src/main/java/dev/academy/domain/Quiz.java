package dev.academy.domain;

import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "quizzes")
public class Quiz extends BaseEntity {
  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "module_id", nullable = false, unique = true)
  private CourseModule module;

  @Column(nullable = false)
  private String title;

  private Integer timeLimit;

  @OneToMany(
      mappedBy = "quiz",
      fetch = FetchType.LAZY,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  @OrderBy("id")
  private List<Question> questions = new ArrayList<>();

  @OneToMany(mappedBy = "quiz", fetch = FetchType.LAZY)
  @OrderBy("id")
  private List<QuizSubmission> quizSubmissions = new ArrayList<>();
}
