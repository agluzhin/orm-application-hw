package dev.academy.repo;

import dev.academy.domain.CourseReview;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
  List<CourseReview> findByCourseIdOrderById(Long courseId);
}
