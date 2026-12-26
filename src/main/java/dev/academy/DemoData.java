package dev.academy;

import dev.academy.domain.QuestionType;
import dev.academy.domain.Role;
import dev.academy.repo.UserRepository;
import dev.academy.service.*;
import dev.academy.service.Inputs.*;
import dev.academy.service.Views.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
@RequiredArgsConstructor
@Slf4j
public class DemoData implements ApplicationRunner {
  private final PeopleService people;
  private final UserRepository users;
  private final CatalogService catalog;
  private final ContentService content;
  private final EnrollmentService enrollment;
  private final AssignmentService assignments;
  private final QuizService quizzes;

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    if (users.count() != 0) return;
    Long teacher = people.create(new Person("Mira Chen", "mira@example.org", Role.TEACHER)).id();
    Long student = people.create(new Person("Alex Shaw", "alex@example.org", Role.STUDENT)).id();
    people.create(new Person("Sam Kim", "sam@example.org", Role.STUDENT));
    people.profile(teacher, new PersonalInfo("Database instructor", null));
    Long category = catalog.saveCategory(null, new Label("Software engineering")).id();
    Long tag = catalog.saveTag(null, new Label("Java")).id();
    Long course =
        catalog
            .save(
                null,
                new CourseData(
                    "Hibernate fundamentals",
                    "Map Java objects to relational data",
                    category,
                    teacher,
                    "4 weeks",
                    null,
                    Set.of(tag)))
            .id();
    catalog.save(
        null,
        new CourseData(
            "Spring services",
            "Design a transactional service",
            category,
            teacher,
            "2 weeks",
            null,
            Set.of(tag)));
    Long module =
        content.createModule(course, new ModuleData("Entities", 1, "Mapping objects")).id();
    Long next =
        content.createModule(course, new ModuleData("Transactions", 2, "Persistence context")).id();
    Long lesson =
        content
            .createLesson(
                module,
                new LessonData(
                    "Identifiers", "An identifier distinguishes one row from another.", null))
            .id();
    content.createLesson(
        next,
        new LessonData("Lazy loading", "Access lazy associations inside a transaction.", null));
    enrollment.enroll(course, student);
    Task task =
        assignments.create(
            lesson,
            teacher,
            new Homework("Choose an identifier", "Identify a primary key for a user.", null, 10));
    Solution solution = assignments.submit(task.id(), student, new Work("A generated numeric ID"));
    assignments.grade(solution.id(), teacher, new Grade(10, "Stable and unique."));
    Prompt prompt =
        new Prompt(
            "Which annotation marks a primary key?",
            QuestionType.SINGLE_CHOICE,
            List.of(new Choice("@Id", true), new Choice("@Table", false)));
    QuizView quiz =
        quizzes.create(module, teacher, new QuizData("Entity mapping", 5, List.of(prompt)));
    QuestionView question = quiz.questions().get(0);
    quizzes.take(
        quiz.id(),
        student,
        new Attempt(Map.of(question.id(), Set.of(question.options().get(0).id()))));
    log.info("Loaded demo course {} and quiz {}", course, quiz.id());
  }
}
