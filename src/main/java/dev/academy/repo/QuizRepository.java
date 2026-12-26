package dev.academy.repo;

import dev.academy.domain.Quiz;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
  // Serialize edits with attempts so saved results refer to the material actually assessed.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<Quiz> findLockedById(Long id);

  boolean existsByModuleId(Long moduleId);
}
