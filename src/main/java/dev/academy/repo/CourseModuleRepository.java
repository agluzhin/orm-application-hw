package dev.academy.repo;

import dev.academy.domain.CourseModule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {
  boolean existsByCourseIdAndOrderIndex(Long courseId, int orderIndex);
}
