
package com.lifequest.roadmap.dto;

import java.util.List;

public record RoadmapResponse(
        Long goalId,
        String title,
        List<RoadmapItemResponse> items
) {}
