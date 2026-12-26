package dev.academy;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RestApiTest extends ApiSupport {
  @Test
  void courseIncludesStructure() throws Exception {
    var view = get("/courses/1");
    assertThat(view.at("/course/teacher/name").asText()).isEqualTo("Mira Chen");
    assertThat(view.at("/modules/0/lessons/0/title").asText()).isEqualTo("Identifiers");
  }

  @Test
  void missingCourse() throws Exception {
    assertThat(call("GET", "/courses/999999", 0, null, 404).get("detail").asText())
        .contains("Course");
  }

  @Test
  void invalidPath() throws Exception {
    call("GET", "/courses/0", 0, null, 400);
  }

  @Test
  void badEmail() throws Exception {
    var error =
        call(
            "POST", "/users", 0, "{\"name\":\"Test\",\"email\":\"bad\",\"role\":\"STUDENT\"}", 400);
    assertThat(error.get("detail").asText()).contains("email");
  }

  @Test
  void duplicateEmailCaseInsensitive() throws Exception {
    call(
        "POST",
        "/users",
        0,
        "{\"name\":\"New\",\"email\":\"ALEX@example.org\",\"role\":\"STUDENT\"}",
        409);
  }

  @Test
  void unknownFieldsAreRejected() throws Exception {
    call("POST", "/tags", 0, "{\"name\":\"Valid\",\"typo\":true}", 400);
  }

  @Test
  void teacherCannotEnroll() throws Exception {
    call("POST", "/courses/1/enrollments", 0, "{\"studentId\":1}", 400);
  }

  @Test
  void enrollmentConflict() throws Exception {
    call("POST", "/courses/1/enrollments", 0, "{\"studentId\":2}", 409);
  }

  @Test
  void duplicateHomework() throws Exception {
    call("POST", "/assignments/1/submissions", 2, "{\"content\":\"Again\"}", 409);
  }

  @Test
  void missingActor() throws Exception {
    call("POST", "/assignments/1/submissions", 0, "{\"content\":\"Try\"}", 400);
  }

  @Test
  void cannotSubmitWithoutEnrollment() throws Exception {
    call("POST", "/assignments/1/submissions", 3, "{\"content\":\"Try\"}", 403);
  }

  @Test
  void gradeAboveLimit() throws Exception {
    call("PUT", "/submissions/1/grade", 1, "{\"score\":11}", 400);
  }

  @Test
  void onlyCourseTeacherGrades() throws Exception {
    call("PUT", "/submissions/1/grade", 2, "{\"score\":10}", 403);
  }

  @Test
  void invalidReview() throws Exception {
    call("POST", "/courses/1/reviews", 2, "{\"rating\":6}", 400);
  }

  @Test
  void quizHidesAnswerKey() throws Exception {
    var options = get("/quizzes/1").at("/questions/0/options");
    assertThat(options.size()).isEqualTo(2);
    assertThat(options.toString()).doesNotContain("correct", "isCorrect");
  }

  @Test
  void quizChecksNestedFields() throws Exception {
    call(
        "POST",
        "/modules/2/quiz",
        1,
        "{\"title\":\"New\",\"questions\":[{\"text\":\"Q\",\"type\":\"SINGLE_CHOICE\",\"options\":[]}]}",
        400);
  }

  @Test
  void unknownOptionCreatesNoAttempt() throws Exception {
    var before = get("/users/2/attempts");
    call("POST", "/quizzes/1/attempts", 2, "{\"answers\":{\"1\":[99999]}}", 400);
    assertThat(get("/users/2/attempts")).isEqualTo(before);
  }

  @Test
  void protectedCourse() throws Exception {
    call("DELETE", "/courses/1", 0, null, 409);
  }

  @Test
  void viewDemoProfile() throws Exception {
    assertThat(get("/users/1/profile").get("bio").asText()).isEqualTo("Database instructor");
  }

  @Test
  void submittedAssignmentIsLocked() throws Exception {
    call(
        "PUT",
        "/assignments/1",
        1,
        "{\"title\":\"Edited\",\"description\":\"Updated\",\"maxScore\":3}",
        409);
    call("DELETE", "/assignments/1", 1, null, 409);
    assertThat(get("/assignments/1").get("maxScore").asInt()).isEqualTo(10);
  }

  @Test
  void attemptedQuizIsLocked() throws Exception {
    call(
        "PUT",
        "/quizzes/1",
        1,
        "{\"title\":\"Updated\",\"questions\":[{\"text\":\"Q\",\"type\":\"SINGLE_CHOICE\",\"options\":[{\"text\":\"A\",\"correct\":true},{\"text\":\"B\",\"correct\":false}]}]}",
        409);
    call("DELETE", "/quizzes/1", 1, null, 409);
    assertThat(get("/quizzes/1").get("title").asText()).isEqualTo("Entity mapping");
  }
}
