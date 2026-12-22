
package com.lifequest.progress;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserProgressRepository
        extends JpaRepository<UserProgress, Long> {

    Optional<UserProgress> findByOwnerEmail(String ownerEmail);

    @Modifying
    @Query(value = """
            INSERT INTO user_progress (owner_email, total_xp) VALUES (:email, :xp)
            ON CONFLICT (owner_email) DO UPDATE
            SET total_xp = user_progress.total_xp + EXCLUDED.total_xp
            """, nativeQuery = true)
    void incrementXp(@Param("email") String email, @Param("xp") int xp);
}
