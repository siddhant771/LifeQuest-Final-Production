
package com.lifequest.roadmap;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoadmapItemRepository
        extends JpaRepository<RoadmapItem, Long> {

    List<RoadmapItem> findAllByRoadmapIdOrderByDayNumber(Long roadmapId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from RoadmapItem i where i.id = :id")
    Optional<RoadmapItem> lockForUpdate(@Param("id") Long id);
}
