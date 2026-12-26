package dev.academy.repo;

import dev.academy.domain.Course;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
  @Override
  @EntityGraph(attributePaths = {"teacher", "category", "tags"})
  List<Course> findAll();
}
