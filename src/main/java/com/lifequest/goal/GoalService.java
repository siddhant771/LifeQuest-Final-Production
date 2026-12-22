
package com.lifequest.goal;

import com.lifequest.goal.dto.CreateGoalRequest;
import com.lifequest.goal.dto.GoalResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Locale;

import java.util.List;

@Service
public class GoalService {

    private final GoalRepository repository;

    public GoalService(GoalRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public GoalResponse create(String email, CreateGoalRequest request) {
        String title = request.title().trim();
        String category = request.category().trim().toUpperCase(Locale.ROOT);
        if (repository.existsByOwnerEmailAndTitleIgnoreCaseAndCategoryIgnoreCase(email, title, category)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A goal with this title and category already exists");
        }
        Goal goal = new Goal(
                email,
                title,
                category,
                request.targetDescription()
        );

        try {
            return GoalResponse.from(repository.saveAndFlush(goal));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Goal could not be created", ex);
        }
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
