package dev.academy.repo;

import dev.academy.domain.Assignment;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
  // Serialize edits with attempts so saved results refer to the material actually assessed.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<Assignment> findLockedById(Long id);

  List<Assignment> findByLessonIdOrderById(Long lessonId);
}
