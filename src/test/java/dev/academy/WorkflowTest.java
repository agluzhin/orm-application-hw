package dev.academy;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class WorkflowTest extends ApiSupport {
  @Test
  void userAndProfileLifecycle() throws Exception {
    long user =
        create("/users", "{\"name\":\"Liz\",\"email\":\"liz@example.org\",\"role\":\"STUDENT\"}");
    String uri = "/users/" + user;
    call(
        "PUT",
        uri,
        0,
        "{\"name\":\"Liz A\",\"email\":\"liz@example.org\",\"role\":\"STUDENT\"}",
        200);
    assertThat(get(uri).get("name").asText()).isEqualTo("Liz A");
    call("PUT", uri + "/profile", 0, "{\"bio\":\"Hello\"}", 200);
    assertThat(get(uri + "/profile").get("bio").asText()).isEqualTo("Hello");
    call("DELETE", uri + "/profile", 0, null, 204);
    call("GET", uri + "/profile", 0, null, 404);
    call("DELETE", uri, 0, null, 204);
    call("GET", uri, 0, null, 404);
  }

  @Test
  void courseAndContentLifecycle() throws Exception {
    long category = create("/categories", "{\"name\":\"Design\"}");
    long tag = create("/tags", "{\"name\":\"Research\"}");
    long course =
        create(
            "/courses",
            "{\"title\":\"Design\",\"teacherId\":1,\"categoryId\":"
                + category
                + ",\"tagIds\":["
                + tag
                + "]}");
    long module =
        create("/courses/" + course + "/modules", "{\"title\":\"Tools\",\"orderIndex\":1}");
    long lesson = create("/modules/" + module + "/lessons", "{\"title\":\"Interview\"}");
    call("PUT", "/lessons/" + lesson, 0, "{\"title\":\"Write survey\"}", 200);
    call("PUT", "/modules/" + module, 0, "{\"title\":\"Research\",\"orderIndex\":2}", 200);
    assertThat(get("/courses/" + course).at("/modules/0/lessons/0/title").asText())
        .isEqualTo("Write survey");
    call("DELETE", "/courses/" + course, 0, null, 204);
    call("GET", "/courses/" + course, 0, null, 404);
    call("DELETE", "/tags/" + tag, 0, null, 204);
    call("DELETE", "/categories/" + category, 0, null, 204);
  }

  @Test
  void studentCompletesCourseAndHistorySurvivesLeaving() throws Exception {
    long user =
        create("/users", "{\"name\":\"Nora\",\"email\":\"nora@example.org\",\"role\":\"STUDENT\"}");
    int actor = Math.toIntExact(user);
    String path = "/users/" + user;
    create("/courses/1/enrollments", "{\"studentId\":" + user + "}");
    assertThat(get(path + "/enrollments").at("/0/course/id").asLong()).isOne();
    assertThat(get("/courses/1/enrollments").findValuesAsText("name")).contains("Nora");
    var work =
        call("POST", "/assignments/1/submissions", actor, "{\"content\":\"A stable ID\"}", 201);
    assertThat(work.get("score").isNull()).isTrue();
    call(
        "PUT",
        "/submissions/" + work.get("id") + "/grade",
        1,
        "{\"score\":0,\"feedback\":\"Try a generated key\"}",
        200);
    assertThat(get(path + "/submissions").at("/0/score").asText()).isEqualTo("0");
    assertThat(call("GET", "/assignments/1/submissions", 1, null, 200).findValuesAsText("content"))
        .contains("A stable ID");
    var result = call("POST", "/quizzes/1/attempts", actor, "{\"answers\":{\"1\":[1]}}", 201);
    assertThat(result.required("score").asInt()).isOne();
    call("POST", "/quizzes/1/attempts", actor, "{\"answers\":{}}", 201);
    assertThat(call("GET", "/courses/1/attempts", 1, null, 200).findValuesAsText("studentId"))
        .contains(Long.toString(user));
    call("POST", "/courses/1/reviews", actor, "{\"rating\":4,\"comment\":\"Helpful\"}", 201);
    assertThat(get("/courses/1/reviews").findValuesAsText("comment")).contains("Helpful");
    call("DELETE", "/courses/1/enrollments/" + user, 0, null, 204);
    assertThat(get(path + "/enrollments").size()).isZero();
    assertThat(get(path + "/attempts").size()).isEqualTo(2);
    assertThat(get(path + "/submissions").size()).isOne();
    call("POST", "/quizzes/1/attempts", actor, "{\"answers\":{}}", 403);
  }

  @Test
  void createQuizAndAssignment() throws Exception {
    var quiz =
        call(
            "POST",
            "/modules/2/quiz",
            1,
            "{\"title\":\"Review\",\"questions\":[{\"text\":\"Q\",\"type\":\"SINGLE_CHOICE\",\"options\":[{\"text\":\"A\",\"correct\":true},{\"text\":\"B\",\"correct\":false}]}]}",
            201);
    assertThat(quiz.at("/questions/0/options/0/id").isNumber()).isTrue();
    String update =
        "{\"title\":\"Revised\",\"questions\":[{\"text\":\"Q2\",\"type\":\"SINGLE_CHOICE\",\"options\":[{\"text\":\"Yes\",\"correct\":true},{\"text\":\"No\",\"correct\":false}]}]}";
    var revised = call("PUT", "/quizzes/" + quiz.get("id"), 1, update, 200);
    assertThat(revised.at("/questions/0/id").isNumber()).isTrue();
    assertThat(get("/quizzes/" + quiz.get("id")).at("/questions/0/text").asText()).isEqualTo("Q2");
    call("DELETE", "/quizzes/" + quiz.get("id"), 1, null, 204);
    var task =
        call(
            "POST",
            "/lessons/2/assignments",
            1,
            "{\"title\":\"Task\",\"description\":\"Explain loading\",\"maxScore\":5}",
            201);
    assertThat(get("/lessons/2/assignments").size()).isOne();
    call(
        "PUT",
        "/assignments/" + task.get("id"),
        1,
        "{\"title\":\"New task\",\"description\":\"Explain loading\",\"maxScore\":10}",
        200);
    assertThat(get("/assignments/" + task.get("id")).get("maxScore").asInt()).isEqualTo(10);
    call("DELETE", "/assignments/" + task.get("id"), 1, null, 204);
  }
}
