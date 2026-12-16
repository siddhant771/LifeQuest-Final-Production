
package com.lifequest.goal.dto;

import com.lifequest.goal.Goal;

public record GoalResponse(
        Long id,
        String title,
        String category,
        String targetDescription
) {
    public static GoalResponse from(Goal goal) {
        return new GoalResponse(
                goal.getId(),
                goal.getTitle(),
                goal.getCategory(),
                goal.getTargetDescription()
        );
    }
}
