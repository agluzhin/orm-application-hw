package dev.academy.service;

import static dev.academy.service.Failure.*;

import dev.academy.domain.*;
import dev.academy.service.Inputs.*;
import java.util.*;
import java.util.stream.Collectors;

public final class AssessmentRules {
  private AssessmentRules() {}

  public static void teacher(Course course, Long actor) {
    if (!course.getTeacher().getId().equals(actor))
      throw new Failure(Kind.FORBIDDEN, "Only the course teacher can perform this operation");
  }

  public static void grade(int score, int maxScore) {
    check(score >= 0 && score <= maxScore, "Score must be between 0 and " + maxScore);
  }

  public static void validate(Prompt prompt) {
    long count = prompt.options().stream().filter(Choice::correct).count();
    check(count > 0, "A question needs a correct answer");
    check(
        prompt.type() != QuestionType.SINGLE_CHOICE || count == 1,
        "Single choice requires exactly one correct option");
  }

  public static int score(List<Question> questions, Map<Long, Set<Long>> answers) {
    Set<Long> unknown = new HashSet<>(answers.keySet());
    int total = 0;
    for (Question question : questions) {
      unknown.remove(question.getId());
      Set<Long> selected = answers.getOrDefault(question.getId(), Set.of());
      check(
          question.getType() != QuestionType.SINGLE_CHOICE || selected.size() <= 1,
          "Select at most one option");
      Set<Long> allowed =
          question.getOptions().stream().map(AnswerOption::getId).collect(Collectors.toSet());
      check(allowed.containsAll(selected), "Option does not belong to this question");
      Set<Long> correct =
          question.getOptions().stream()
              .filter(AnswerOption::isCorrect)
              .map(AnswerOption::getId)
              .collect(Collectors.toSet());
      if (!correct.isEmpty() && correct.equals(selected)) total++;
    }
    check(unknown.isEmpty(), "Question does not belong to this quiz");
    return total;
  }
}
