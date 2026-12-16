
package com.lifequest.assessment;

import com.lifequest.assessment.dto.AssessmentRequest;
import com.lifequest.goal.Goal;
import com.lifequest.goal.GoalService;
import org.springframework.stereotype.Service;

@Service
public class AssessmentService {

    private final AssessmentRepository repository;
    private final GoalService goalService;

    public AssessmentService(
            AssessmentRepository repository,
            GoalService goalService
    ) {
        this.repository = repository;
        this.goalService = goalService;
    }

    public void save(
            Long goalId,
            String email,
            AssessmentRequest request
    ) {
        Goal goal = goalService.getOwnedGoal(goalId, email);

        Assessment assessment = repository.findByGoalId(goalId)
                .orElseGet(() -> new Assessment(
                        goal,
                        request.currentLevel(),
                        request.dailyMinutes()
                ));

        assessment.update(request.currentLevel(), request.dailyMinutes());

        repository.save(assessment);
    }
}
