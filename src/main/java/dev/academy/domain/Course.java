package dev.academy.domain;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "courses")
public class Course extends BaseEntity {
  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "text")
  private String description;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "category_id", nullable = false)
  private Category category;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "teacher_id", nullable = false)
  private User teacher;

  private String duration;
  private LocalDate startDate;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "course_tag",
      joinColumns = @JoinColumn(name = "course_id"),
      inverseJoinColumns = @JoinColumn(name = "tag_id"))
  private Set<Tag> tags = new LinkedHashSet<>();

  @OneToMany(mappedBy = "course", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  @OrderBy("orderIndex")
  private List<CourseModule> modules = new ArrayList<>();

  @OneToMany(mappedBy = "course", fetch = FetchType.LAZY)
  @OrderBy("id")
  private List<Enrollment> enrollments = new ArrayList<>();

  @OneToMany(mappedBy = "course", fetch = FetchType.LAZY)
  @OrderBy("id")
  private List<CourseReview> courseReviews = new ArrayList<>();

  public void addModule(CourseModule module) {
    module.setCourse(this);
    modules.add(module);
  }
}
