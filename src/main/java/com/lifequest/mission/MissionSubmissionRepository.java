
package com.lifequest.mission;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MissionSubmissionRepository
        extends JpaRepository<MissionSubmission, Long> {

    Optional<MissionSubmission> findByRoadmapItemId(Long roadmapItemId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from MissionSubmission s where s.roadmapItemId = :id")
    Optional<MissionSubmission> lockByRoadmapItemId(@Param("id") Long id);
}
