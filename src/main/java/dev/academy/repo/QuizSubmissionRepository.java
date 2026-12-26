package dev.academy.repo;

import dev.academy.domain.QuizSubmission;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
  List<QuizSubmission> findByStudentIdOrderById(Long studentId);

  List<QuizSubmission> findByQuizIdOrderById(Long quizId);

  List<QuizSubmission> findByQuizModuleCourseIdOrderById(Long courseId);
}
