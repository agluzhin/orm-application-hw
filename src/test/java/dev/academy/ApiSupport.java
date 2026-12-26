package dev.academy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.test.web.servlet.MockMvc;

abstract class ApiSupport extends DatabaseTestSupport {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;

  JsonNode call(String method, String path, int actor, String body, int expected) throws Exception {
    var req = request(HttpMethod.valueOf(method), "/api" + path);
    if (actor > 0) req.header("X-User-Id", actor);
    if (body != null) req.contentType(MediaType.APPLICATION_JSON).content(body);
    var result = mvc.perform(req).andExpect(status().is(expected)).andReturn().getResponse();
    return json.readTree(result.getContentAsByteArray());
  }

  JsonNode get(String path) throws Exception {
    return call("GET", path, 0, null, 200);
  }

  long create(String path, String body) throws Exception {
    return call("POST", path, 0, body, 201).required("id").asLong();
  }
}
