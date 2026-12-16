
package com.lifequest.goal;

import com.lifequest.goal.dto.CreateGoalRequest;
import com.lifequest.goal.dto.GoalResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/goals")
public class GoalController {

    private final GoalService service;

    public GoalController(GoalService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GoalResponse create(
            @Valid @RequestBody CreateGoalRequest request,
            Authentication authentication
    ) {
        return service.create(authentication.getName(), request);
    }

    @GetMapping("/me")
    public List<GoalResponse> getMyGoals(Authentication authentication) {
        return service.getMyGoals(authentication.getName());
    }
}
