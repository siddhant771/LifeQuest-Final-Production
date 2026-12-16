
package com.lifequest.goal;

import com.lifequest.goal.dto.CreateGoalRequest;
import com.lifequest.goal.dto.GoalResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class GoalService {

    private final GoalRepository repository;

    public GoalService(GoalRepository repository) {
        this.repository = repository;
    }

    public GoalResponse create(String email, CreateGoalRequest request) {
        Goal goal = new Goal(
                email,
                request.title().trim(),
                request.category().trim().toUpperCase(),
                request.targetDescription()
        );

        return GoalResponse.from(repository.save(goal));
    }

    public List<GoalResponse> getMyGoals(String email) {
        return repository.findAllByOwnerEmailOrderByCreatedAtDesc(email)
                .stream()
                .map(GoalResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Goal getOwnedGoal(Long id, String email) {
        return repository.findByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Goal not found"
                ));
    }
}
