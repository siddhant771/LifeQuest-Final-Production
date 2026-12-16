
package com.lifequest.roadmap.dto;

import com.lifequest.roadmap.RoadmapItem;

public record RoadmapItemResponse(
        Long id,
        Integer dayNumber,
        String title,
        String description,
        boolean completed
) {
    public static RoadmapItemResponse from(RoadmapItem item) {
        return new RoadmapItemResponse(
                item.getId(),
                item.getDayNumber(),
                item.getTitle(),
                item.getDescription(),
                item.isCompleted()
        );
    }
}
