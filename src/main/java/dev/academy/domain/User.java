package dev.academy.domain;

import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "users")
public class User extends BaseEntity {
  @Column(nullable = false)
  private String name;

  @Column(nullable = false, unique = true)
  private String email;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Role role;

  @OneToOne(
      mappedBy = "user",
      fetch = FetchType.LAZY,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  private Profile profile;

  @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
  private List<Course> coursesTaught = new ArrayList<>();

  @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
  @OrderBy("id")
  private List<Enrollment> enrollments = new ArrayList<>();

  @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
  @OrderBy("id")
  private List<Submission> submissions = new ArrayList<>();

  @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
  @OrderBy("id")
  private List<QuizSubmission> quizSubmissions = new ArrayList<>();

  @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
  @OrderBy("id")
  private List<CourseReview> courseReviews = new ArrayList<>();
}
