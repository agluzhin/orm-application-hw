package dev.academy.domain;

import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
    name = "modules",
    uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "order_index"}))
public class CourseModule extends BaseEntity {
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "course_id", nullable = false)
  private Course course;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "text")
  private String description;

  @Column(nullable = false)
  private int orderIndex;

  @OneToMany(mappedBy = "module", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  @OrderBy("id")
  private List<Lesson> lessons = new ArrayList<>();

  @OneToOne(mappedBy = "module", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Quiz quiz;

  public void addLesson(Lesson lesson) {
    lesson.setModule(this);
    lessons.add(lesson);
  }
}
