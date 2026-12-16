
package com.lifequest.roadmap;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoadmapRepository
        extends JpaRepository<Roadmap, Long> {

    Optional<Roadmap> findByGoalId(Long goalId);
}
