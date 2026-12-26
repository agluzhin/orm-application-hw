package dev.academy.domain;

import jakarta.persistence.*;
import java.time.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
    name = "course_reviews",
    uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "student_id"}))
public class CourseReview extends BaseEntity {
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "course_id", nullable = false)
  private Course course;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "student_id", nullable = false)
  private User student;

  @Column(nullable = false)
  private int rating;

  @Column(columnDefinition = "text")
  private String comment;

  @Column(nullable = false)
  private Instant createdAt;
}
