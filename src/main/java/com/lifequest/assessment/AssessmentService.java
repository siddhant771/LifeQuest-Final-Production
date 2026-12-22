
package com.lifequest.assessment;

import com.lifequest.assessment.dto.AssessmentRequest;
import com.lifequest.goal.Goal;
import com.lifequest.goal.GoalService;
import com.lifequest.goal.GoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AssessmentService {

    private final AssessmentRepository repository;
    private final GoalService goalService;
    private final GoalRepository goalRepository;

    public AssessmentService(
            AssessmentRepository repository,
            GoalService goalService,
            GoalRepository goalRepository
    ) {
        this.repository = repository;
        this.goalService = goalService;
        this.goalRepository = goalRepository;
    }

    @Transactional
    public void save(
            Long goalId,
            String email,
            AssessmentRequest request
    ) {
        Goal goal = goalService.getOwnedGoal(goalId, email);
        goalRepository.lockForUpdate(goalId);

        Assessment assessment = repository.findByGoalId(goalId)
                .orElseGet(() -> new Assessment(
                        goal,
                        request.currentLevel(),
                        request.dailyMinutes()
                ));

        assessment.update(request.currentLevel(), request.dailyMinutes());

        repository.save(assessment);
    }

    @Transactional(readOnly = true)
    public AssessmentRequest get(Long goalId, String email) {
        goalService.getOwnedGoal(goalId, email);
        Assessment assessment = repository.findByGoalId(goalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found"));
        return new AssessmentRequest(assessment.getCurrentLevel(), assessment.getDailyMinutes());
    }
}
