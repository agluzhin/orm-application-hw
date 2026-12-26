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
public class ContentService {
  private final CourseRepository courses;
  private final CourseModuleRepository modules;
  private final LessonRepository lessons;

  @Transactional
  public ModuleView createModule(Long courseId, ModuleData data) {
    Course course = require(courses, courseId, "Course");
    conflict(
        modules.existsByCourseIdAndOrderIndex(courseId, data.orderIndex()),
        "Module position already used");
    CourseModule module = new CourseModule();
    module.setCourse(course);
    return saveModule(module, data);
  }

  @Transactional
  public ModuleView editModule(Long id, ModuleData data) {
    return saveModule(require(modules, id, "Module"), data);
  }

  private ModuleView saveModule(CourseModule module, ModuleData data) {
    module.setTitle(data.title());
    module.setOrderIndex(data.orderIndex());
    module.setDescription(data.description());
    return ModuleView.of(modules.save(module));
  }

  @Transactional
  public void removeModule(Long id) {
    modules.delete(require(modules, id, "Module"));
    modules.flush();
  }

  @Transactional
  public LessonView createLesson(Long moduleId, LessonData data) {
    Lesson lesson = new Lesson();
    lesson.setModule(require(modules, moduleId, "Module"));
    return saveLesson(lesson, data);
  }

  @Transactional
  public LessonView editLesson(Long id, LessonData data) {
    return saveLesson(require(lessons, id, "Lesson"), data);
  }

  private LessonView saveLesson(Lesson lesson, LessonData data) {
    lesson.setTitle(data.title());
    lesson.setContent(data.content());
    lesson.setVideoUrl(data.videoUrl());
    return LessonView.of(lessons.save(lesson));
  }

  @Transactional
  public void removeLesson(Long id) {
    lessons.delete(require(lessons, id, "Lesson"));
    lessons.flush();
  }
}
