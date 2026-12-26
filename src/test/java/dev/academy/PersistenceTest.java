package dev.academy;

import static org.assertj.core.api.Assertions.*;

import dev.academy.domain.*;
import dev.academy.repo.*;
import dev.academy.service.*;
import dev.academy.service.Inputs.*;
import jakarta.persistence.EntityManager;
import java.util.Set;
import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

class PersistenceTest extends DatabaseTestSupport {
  @Autowired CourseRepository courses;
  @Autowired TagRepository tags;
  @Autowired CategoryRepository categories;
  @Autowired UserRepository users;
  @Autowired CourseModuleRepository modules;
  @Autowired LessonRepository lessons;
  @Autowired QuizRepository quizzes;
  @Autowired SubmissionRepository submissions;
  @Autowired EnrollmentRepository enrollments;
  @Autowired ProfileRepository profiles;
  @Autowired CatalogService catalog;
  @Autowired TransactionTemplate transaction;
  @Autowired EntityManager em;
  @Autowired DemoData seed;

  @Test
  void detachedCollectionFails() {
    Course course = transaction.execute(tx -> courses.findById(1L).orElseThrow());
    assertThat(Hibernate.isInitialized(course.getModules())).isFalse();
    assertThatThrownBy(() -> course.getModules().size())
        .isInstanceOf(LazyInitializationException.class);
  }

  @Test
  void dtoWorksOutsideTransaction() {
    var syllabus = catalog.detail(1L);
    assertThat(syllabus.modules()).hasSize(2);
    assertThat(syllabus.modules().get(0).lessons().get(0).title()).isEqualTo("Identifiers");
  }

  @Test
  void duplicateEnrollmentBlockedByDatabase() {
    Enrollment e = enrollments.findByUserIdAndCourseId(2L, 1L).orElseThrow();
    Enrollment duplicate = new Enrollment();
    duplicate.setCourse(e.getCourse());
    duplicate.setUser(e.getUser());
    duplicate.setStatus(e.getStatus());
    duplicate.setEnrollDate(e.getEnrollDate());
    assertThatThrownBy(() -> enrollments.saveAndFlush(duplicate))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void duplicateSubmissionBlockedByDatabase() {
    Submission s = submissions.findById(1L).orElseThrow();
    Submission other = new Submission();
    other.setAssignment(s.getAssignment());
    other.setStudent(s.getStudent());
    other.setSubmittedAt(s.getSubmittedAt());
    other.setContent("Another answer");
    assertThatThrownBy(() -> submissions.saveAndFlush(other))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void duplicateProfileBlockedByDatabase() {
    Profile p = new Profile();
    p.setUser(users.findById(1L).orElseThrow());
    assertThatThrownBy(() -> profiles.saveAndFlush(p))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void duplicateQuizBlockedByDatabase() {
    Quiz q = new Quiz();
    q.setTitle("Second quiz");
    q.setModule(modules.findById(1L).orElseThrow());
    assertThatThrownBy(() -> quizzes.saveAndFlush(q))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void demoIsRepeatable() {
    long before = users.count();
    seed.run(null);
    assertThat(users.count()).isEqualTo(before);
  }

  @Test
  @Transactional
  void cascadePersistsAndDeletesOnlyOwnedData() {
    Course c = new Course();
    c.setTitle("New course");
    c.setTeacher(users.findById(1L).orElseThrow());
    c.setCategory(categories.findById(1L).orElseThrow());
    c.getTags().add(tags.findById(1L).orElseThrow());
    CourseModule m = new CourseModule();
    m.setTitle("First");
    c.addModule(m);
    Lesson l = new Lesson();
    l.setTitle("Intro");
    m.addLesson(l);
    courses.saveAndFlush(c);
    em.clear();
    Course loaded = courses.findById(c.getId()).orElseThrow();
    assertThat(loaded.getModules().get(0).getLessons().get(0).getTitle()).isEqualTo("Intro");
    courses.delete(loaded);
    courses.flush();
    em.clear();
    assertThat(modules.existsById(m.getId())).isFalse();
    assertThat(lessons.existsById(l.getId())).isFalse();
    assertThat(users.existsById(1L)).isTrue();
    assertThat(tags.existsById(1L)).isTrue();
    assertThat(categories.existsById(1L)).isTrue();
  }

  @Test
  @Transactional
  void updateSurvivesReload() {
    var changed =
        catalog.save(2L, new CourseData("Renamed", "Updated", 1L, 1L, null, null, Set.of()));
    em.flush();
    em.clear();
    var actual = catalog.detail(changed.id()).course();
    assertThat(actual.title()).isEqualTo("Renamed");
    assertThat(actual.tags()).isEmpty();
    assertThat(catalog.detail(1L).course().tags()).hasSize(1);
  }

  @Test
  void wrongRoleRollsBack() {
    assertThatThrownBy(
            () -> catalog.save(2L, new CourseData("Invalid", null, 1L, 2L, null, null, null)))
        .isInstanceOf(Failure.class);
    assertThat(catalog.detail(2L).course().title()).isEqualTo("Spring services");
  }

  @Test
  void referencedCourseCannotBeDeleted() {
    assertThatThrownBy(() -> catalog.delete(1L)).isInstanceOf(Failure.class);
    assertThat(catalog.detail(1L).modules()).hasSize(2);
  }
}
