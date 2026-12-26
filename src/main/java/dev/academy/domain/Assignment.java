package dev.academy.domain;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "assignments")
public class Assignment extends BaseEntity {
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "lesson_id", nullable = false)
  private Lesson lesson;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "text")
  private String description;

  private LocalDate dueDate;

  @Column(nullable = false)
  private int maxScore;

  @OneToMany(mappedBy = "assignment", fetch = FetchType.LAZY)
  @OrderBy("id")
  private List<Submission> submissions = new ArrayList<>();
}
