package dev.academy;

import static dev.academy.service.AssessmentRules.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import dev.academy.domain.*;
import dev.academy.service.Failure;
import dev.academy.service.Inputs.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AssessmentRulesTest {
  private AnswerOption option(long id, boolean correct) {
    AnswerOption option = mock(AnswerOption.class);
    when(option.getId()).thenReturn(id);
    when(option.isCorrect()).thenReturn(correct);
    return option;
  }

  private Question question(QuestionType type) {
    Question q = mock(Question.class);
    when(q.getId()).thenReturn(1L);
    when(q.getType()).thenReturn(type);
    var options =
        List.of(
            option(10, true), option(11, false), option(12, type == QuestionType.MULTIPLE_CHOICE));
    when(q.getOptions()).thenReturn(options);
    return q;
  }

  private int points(QuestionType type, Long... ids) {
    return score(List.of(question(type)), Map.of(1L, Set.of(ids)));
  }

  @Test
  void singleCorrect() {
    assertThat(points(QuestionType.SINGLE_CHOICE, 10L)).isOne();
  }

  @Test
  void singleWrong() {
    assertThat(points(QuestionType.SINGLE_CHOICE, 11L)).isZero();
  }

  @Test
  void blank() {
    assertThat(score(List.of(question(QuestionType.SINGLE_CHOICE)), Map.of())).isZero();
  }

  @Test
  void exactMultiple() {
    assertThat(points(QuestionType.MULTIPLE_CHOICE, 12L, 10L)).isOne();
  }

  @Test
  void partialMultiple() {
    assertThat(points(QuestionType.MULTIPLE_CHOICE, 10L)).isZero();
  }

  @Test
  void extraIncorrectAnswer() {
    assertThat(points(QuestionType.MULTIPLE_CHOICE, 10L, 11L, 12L)).isZero();
  }

  @Test
  void unknownOption() {
    assertThatThrownBy(() -> points(QuestionType.SINGLE_CHOICE, 99L))
        .isInstanceOf(Failure.class)
        .hasMessageContaining("Option");
  }

  @Test
  void unknownQuestion() {
    assertThatThrownBy(
            () -> score(List.of(question(QuestionType.MULTIPLE_CHOICE)), Map.of(42L, Set.of(10L))))
        .isInstanceOf(Failure.class)
        .hasMessageContaining("Question");
  }

  @Test
  void tooManySelections() {
    assertThatThrownBy(() -> points(QuestionType.SINGLE_CHOICE, 10L, 11L))
        .isInstanceOf(Failure.class);
  }

  @Test
  void missingKey() {
    assertThatThrownBy(
            () ->
                validate(
                    new Prompt(
                        "Question",
                        QuestionType.MULTIPLE_CHOICE,
                        List.of(new Choice("A", false), new Choice("B", false)))))
        .hasMessageContaining("correct answer");
  }

  @Test
  void ambiguousSingleChoice() {
    assertThatThrownBy(
            () ->
                validate(
                    new Prompt(
                        "Question",
                        QuestionType.SINGLE_CHOICE,
                        List.of(new Choice("A", true), new Choice("B", true)))))
        .hasMessageContaining("exactly one");
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 5, 10})
  void validGrades(int score) {
    assertThatCode(() -> grade(score, 10)).doesNotThrowAnyException();
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 11})
  void invalidGrades(int score) {
    assertThatThrownBy(() -> grade(score, 10)).isInstanceOf(Failure.class);
  }
}
