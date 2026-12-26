package dev.academy.repo;

import dev.academy.domain.Submission;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
  boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

  List<Submission> findByStudentIdOrderById(Long studentId);

  List<Submission> findByAssignmentIdOrderById(Long assignmentId);
}
