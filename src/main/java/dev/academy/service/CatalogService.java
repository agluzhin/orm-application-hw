package dev.academy.service;

import static dev.academy.service.Failure.*;

import dev.academy.domain.*;
import dev.academy.repo.*;
import dev.academy.service.Inputs.*;
import dev.academy.service.Views.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogService {
  private final CategoryRepository categories;
  private final TagRepository tags;
  private final UserRepository users;
  private final CourseRepository courses;

  public List<Named> categories() {
    return categories.findAll().stream().map(c -> new Named(c.getId(), c.getName())).toList();
  }

  @Transactional
  public Named saveCategory(Long id, Label label) {
    Category category = id == null ? new Category() : require(categories, id, "Category");
    category.setName(label.name().strip());
    categories.save(category);
    return new Named(category.getId(), category.getName());
  }

  @Transactional
  public void deleteCategory(Long id) {
    categories.delete(require(categories, id, "Category"));
    categories.flush();
  }

  public List<Named> tags() {
    return tags.findAll().stream().map(t -> new Named(t.getId(), t.getName())).toList();
  }

  @Transactional
  public Named saveTag(Long id, Label label) {
    Tag tag = id == null ? new Tag() : require(tags, id, "Tag");
    tag.setName(label.name().strip());
    tags.save(tag);
    return new Named(tag.getId(), tag.getName());
  }

  @Transactional
  public void deleteTag(Long id) {
    tags.delete(require(tags, id, "Tag"));
    tags.flush();
  }

  public List<CourseView> list() {
    return courses.findAll().stream().map(CourseView::of).toList();
  }

  public Syllabus detail(Long id) {
    Course course = require(courses, id, "Course");
    return new Syllabus(
        CourseView.of(course), course.getModules().stream().map(ModuleView::of).toList());
  }

  @Transactional
  public CourseView save(Long id, CourseData data) {
    Course course = id == null ? new Course() : require(courses, id, "Course");
    User teacher = require(users, data.teacherId(), "Teacher");
    check(teacher.getRole() == Role.TEACHER, "Course teacher must have role TEACHER");
    course.setTeacher(teacher);
    course.setCategory(require(categories, data.categoryId(), "Category"));
    course.setTitle(data.title().strip());
    course.setDescription(data.description());
    course.setDuration(data.duration());
    course.setStartDate(data.startDate());
    course.getTags().clear();
    if (data.tagIds() != null)
      for (Long key : data.tagIds()) course.getTags().add(require(tags, key, "Tag"));
    return CourseView.of(courses.save(course));
  }

  @Transactional
  public void delete(Long id) {
    Course course = require(courses, id, "Course");
    conflict(
        !course.getEnrollments().isEmpty() || !course.getCourseReviews().isEmpty(),
        "Course has enrollments or reviews");
    // Submission and attempt foreign keys protect historical results, even after unenrollment.
    courses.delete(course);
    courses.flush();
  }
}
