
package com.lifequest.mission.dto;

public record MissionResponse(
        Long missionId,
        Integer dayNumber,
        String title,
        String description,
        String status,
        String proofText,
        String proofUrl,
        String reviewerNote,
        Integer xpReward
) {}
