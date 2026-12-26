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
public class EnrollmentService {
  private final UserRepository users;
  private final CourseRepository courses;
  private final EnrollmentRepository enrollments;
  private final CourseReviewRepository reviews;

  private User student(Long id) {
    User u = require(users, id, "User");
    check(u.getRole() == Role.STUDENT, "Only students can enroll");
    return u;
  }

  public User activeStudent(Long studentId, Long courseId) {
    User u = student(studentId);
    if (!enrollments.existsByUserIdAndCourseIdAndStatus(
        studentId, courseId, EnrollmentStatus.ACTIVE))
      throw new Failure(Kind.FORBIDDEN, "Student needs an active enrollment in this course");
    return u;
  }

  @Transactional
  public Registration enroll(Long courseId, Long studentId) {
    Enrollment e = new Enrollment();
    e.setCourse(require(courses, courseId, "Course"));
    e.setUser(student(studentId));
    conflict(
        enrollments.existsByUserIdAndCourseId(studentId, courseId), "Student already enrolled");
    e.setEnrollDate(LocalDate.now(ZoneOffset.UTC));
    e.setStatus(EnrollmentStatus.ACTIVE);
    return Registration.of(enrollments.save(e));
  }

  @Transactional
  public void leave(Long courseId, Long studentId) {
    Enrollment e =
        enrollments
            .findByUserIdAndCourseId(studentId, courseId)
            .orElseThrow(() -> new Failure(Kind.MISSING, "Enrollment not found"));
    enrollments.delete(e);
  }

  public List<Registration> roster(Long courseId) {
    require(courses, courseId, "Course");
    return enrollments.findByCourseIdOrderById(courseId).stream().map(Registration::of).toList();
  }

  public List<Registration> coursesFor(Long id) {
    student(id);
    return enrollments.findByUserIdOrderById(id).stream().map(Registration::of).toList();
  }

  @Transactional
  public ReviewView review(Long courseId, Long studentId, Review data) {
    CourseReview review = new CourseReview();
    review.setCourse(require(courses, courseId, "Course"));
    review.setStudent(activeStudent(studentId, courseId));
    review.setRating(data.rating());
    review.setComment(data.comment());
    review.setCreatedAt(Instant.now());
    return ReviewView.of(reviews.save(review));
  }

  public List<ReviewView> reviews(Long courseId) {
    require(courses, courseId, "Course");
    return reviews.findByCourseIdOrderById(courseId).stream().map(ReviewView::of).toList();
  }
}
