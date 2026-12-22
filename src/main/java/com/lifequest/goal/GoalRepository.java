
package com.lifequest.goal;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GoalRepository extends JpaRepository<Goal, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Goal g where g.id = :id")
    Optional<Goal> lockForUpdate(@Param("id") Long id);
    boolean existsByOwnerEmailAndTitleIgnoreCaseAndCategoryIgnoreCase(
            String ownerEmail, String title, String category);

    List<Goal> findAllByOwnerEmailOrderByCreatedAtDesc(String ownerEmail);

    Optional<Goal> findByIdAndOwnerEmail(Long id, String ownerEmail);
}
