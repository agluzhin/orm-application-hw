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
public class QuizService {
  private final CourseModuleRepository modules;
  private final QuizRepository quizzes;
  private final QuizSubmissionRepository results;
  private final UserRepository users;
  private final CourseRepository courses;
  private final EnrollmentService enrollment;

  @Transactional
  public QuizView create(Long moduleId, Long actor, QuizData data) {
    CourseModule module = require(modules, moduleId, "Module");
    AssessmentRules.teacher(module.getCourse(), actor);
    conflict(quizzes.existsByModuleId(moduleId), "Module already has a quiz");
    Quiz quiz = new Quiz();
    quiz.setModule(module);
    return save(quiz, data);
  }

  private Quiz locked(Long id) {
    return quizzes
        .findLockedById(id)
        .orElseThrow(() -> new Failure(Kind.MISSING, "Quiz " + id + " was not found"));
  }

  @Transactional
  public QuizView edit(Long id, Long actor, QuizData data) {
    Quiz quiz = locked(id);
    AssessmentRules.teacher(quiz.getModule().getCourse(), actor);
    conflict(!quiz.getQuizSubmissions().isEmpty(), "Quiz already has attempts");
    quiz.getQuestions().clear();
    return save(quiz, data);
  }

  private QuizView save(Quiz quiz, QuizData data) {
    quiz.setTitle(data.title());
    quiz.setTimeLimit(data.timeLimit());
    for (Prompt prompt : data.questions()) addQuestion(quiz, prompt);
    quizzes.saveAndFlush(quiz);
    return QuizView.of(quiz);
  }

  private void addQuestion(Quiz quiz, Prompt prompt) {
    AssessmentRules.validate(prompt);
    Question question = new Question();
    question.setQuiz(quiz);
    question.setText(prompt.text());
    question.setType(prompt.type());
    for (Choice choice : prompt.options()) {
      AnswerOption option = new AnswerOption();
      option.setQuestion(question);
      option.setText(choice.text());
      option.setCorrect(choice.correct());
      question.getOptions().add(option);
    }
    quiz.getQuestions().add(question);
  }

  public QuizView get(Long id) {
    return QuizView.of(require(quizzes, id, "Quiz"));
  }

  @Transactional
  public void remove(Long id, Long actor) {
    Quiz quiz = require(quizzes, id, "Quiz");
    AssessmentRules.teacher(quiz.getModule().getCourse(), actor);
    conflict(!quiz.getQuizSubmissions().isEmpty(), "Quiz has recorded results");
    quiz.getModule().setQuiz(null);
    quizzes.delete(quiz);
    quizzes.flush();
  }

  @Transactional
  public Result take(Long id, Long actor, Attempt data) {
    Quiz quiz = locked(id);
    User student = enrollment.activeStudent(actor, quiz.getModule().getCourse().getId());
    int score = AssessmentRules.score(quiz.getQuestions(), data.answers());
    QuizSubmission result = new QuizSubmission();
    result.setQuiz(quiz);
    result.setStudent(student);
    result.setTakenAt(Instant.now());
    result.setScore(score);
    return Result.of(results.save(result));
  }

  public List<Result> byStudent(Long id) {
    require(users, id, "User");
    return results.findByStudentIdOrderById(id).stream().map(Result::of).toList();
  }

  public List<Result> byQuiz(Long id, Long actor) {
    AssessmentRules.teacher(require(quizzes, id, "Quiz").getModule().getCourse(), actor);
    return results.findByQuizIdOrderById(id).stream().map(Result::of).toList();
  }

  public List<Result> byCourse(Long id, Long actor) {
    AssessmentRules.teacher(require(courses, id, "Course"), actor);
    return results.findByQuizModuleCourseIdOrderById(id).stream().map(Result::of).toList();
  }
}
