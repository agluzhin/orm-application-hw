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
public class AssignmentService {
  private final LessonRepository lessons;
  private final AssignmentRepository assignments;
  private final SubmissionRepository submissions;
  private final EnrollmentService enrollment;
  private final UserRepository users;

  @Transactional
  public Task create(Long lessonId, Long teacherId, Homework data) {
    Lesson l = require(lessons, lessonId, "Lesson");
    AssessmentRules.teacher(l.getModule().getCourse(), teacherId);
    Assignment a = new Assignment();
    a.setLesson(l);
    return save(a, data);
  }

  private Assignment locked(Long id) {
    return assignments
        .findLockedById(id)
        .orElseThrow(() -> new Failure(Kind.MISSING, "Assignment " + id + " was not found"));
  }

  @Transactional
  public Task edit(Long id, Long actor, Homework data) {
    Assignment a = locked(id);
    AssessmentRules.teacher(course(a), actor);
    conflict(!a.getSubmissions().isEmpty(), "Assignment already has submissions");
    return save(a, data);
  }

  private Task save(Assignment a, Homework data) {
    a.setTitle(data.title());
    a.setDescription(data.description());
    a.setDueDate(data.dueDate());
    a.setMaxScore(data.maxScore());
    return Task.of(assignments.save(a));
  }

  public List<Task> tasks(Long lessonId) {
    require(lessons, lessonId, "Lesson");
    return assignments.findByLessonIdOrderById(lessonId).stream().map(Task::of).toList();
  }

  public Task get(Long id) {
    return Task.of(require(assignments, id, "Assignment"));
  }

  @Transactional
  public void remove(Long id, Long teacherId) {
    Assignment a = require(assignments, id, "Assignment");
    AssessmentRules.teacher(course(a), teacherId);
    assignments.delete(a);
    assignments.flush();
  }

  private Course course(Assignment a) {
    return a.getLesson().getModule().getCourse();
  }

  @Transactional
  public Solution submit(Long id, Long actor, Work data) {
    Assignment a = locked(id);
    User student = enrollment.activeStudent(actor, course(a).getId());
    conflict(
        submissions.existsByStudentIdAndAssignmentId(actor, id),
        "Already submitted for this assignment");
    Submission s = new Submission();
    s.setStudent(student);
    s.setAssignment(a);
    s.setContent(data.content());
    s.setSubmittedAt(Instant.now());
    return Solution.of(submissions.save(s));
  }

  @Transactional
  public Solution grade(Long id, Long actor, Grade data) {
    Submission s = require(submissions, id, "Submission");
    AssessmentRules.teacher(course(s.getAssignment()), actor);
    AssessmentRules.grade(data.score(), s.getAssignment().getMaxScore());
    s.setScore(data.score());
    s.setFeedback(data.feedback());
    return Solution.of(s);
  }

  public List<Solution> byAssignment(Long id, Long actor) {
    AssessmentRules.teacher(course(require(assignments, id, "Assignment")), actor);
    return submissions.findByAssignmentIdOrderById(id).stream().map(Solution::of).toList();
  }

  public List<Solution> byStudent(Long id) {
    require(users, id, "User");
    return submissions.findByStudentIdOrderById(id).stream().map(Solution::of).toList();
  }
}
