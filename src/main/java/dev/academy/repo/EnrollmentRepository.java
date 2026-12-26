package dev.academy.repo;

import dev.academy.domain.Enrollment;
import dev.academy.domain.EnrollmentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
  boolean existsByUserIdAndCourseId(Long userId, Long courseId);

  boolean existsByUserIdAndCourseIdAndStatus(Long userId, Long courseId, EnrollmentStatus status);

  java.util.Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);

  @EntityGraph(attributePaths = {"course", "user"})
  List<Enrollment> findByCourseIdOrderById(Long courseId);

  @EntityGraph(attributePaths = {"course", "user"})
  List<Enrollment> findByUserIdOrderById(Long userId);
}
