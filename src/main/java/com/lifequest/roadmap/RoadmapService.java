
package com.lifequest.roadmap;

import com.lifequest.assessment.Assessment;
import com.lifequest.assessment.AssessmentRepository;
import com.lifequest.goal.Goal;
import com.lifequest.goal.GoalService;
import com.lifequest.goal.GoalRepository;
import com.lifequest.roadmap.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

@Service
public class RoadmapService {

    private final GoalService goalService;
    private final GoalRepository goalRepository;
    private final AssessmentRepository assessmentRepository;
    private final RoadmapRepository roadmapRepository;
    private final RoadmapItemRepository itemRepository;
    private final int missionXp;

    public RoadmapService(
            GoalService goalService,
            GoalRepository goalRepository,
            AssessmentRepository assessmentRepository,
            RoadmapRepository roadmapRepository,
            RoadmapItemRepository itemRepository,
            @Value("${app.mission.xp:50}") int missionXp
    ) {
        this.goalService = goalService;
        this.goalRepository = goalRepository;
        this.assessmentRepository = assessmentRepository;
        this.roadmapRepository = roadmapRepository;
        this.itemRepository = itemRepository;
        if (missionXp <= 0) throw new IllegalArgumentException("Mission XP must be positive");
        this.missionXp = missionXp;
    }

    @Transactional
    public RoadmapResponse generate(Long goalId, String email) {

        Goal goal = goalService.getOwnedGoal(goalId, email);
        goalRepository.lockForUpdate(goalId);

        Assessment assessment = assessmentRepository.findByGoalId(goalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Complete the assessment first"
                ));

        // Preserve mission IDs and submissions when generation is requested again.
        if (roadmapRepository.findByGoalId(goalId).isPresent()) {
            return getRoadmap(goalId, email);
        }

        Roadmap roadmap = roadmapRepository.save(
                new Roadmap(goal, goal.getTitle().substring(0, Math.min(142, goal.getTitle().length())) + " Roadmap")
        );

        List<String[]> template = getTemplate(
                goal.getCategory(),
                assessment.getCurrentLevel()
        );

        int estimatedMinutes = switch (assessment.getCurrentLevel()) {
            case "ADVANCED" -> 45;
            case "INTERMEDIATE" -> 60;
            default -> 90;
        };
        int dailyMinutes = assessment.getDailyMinutes();
        int day = 1;
        for (String[] step : template) {
            int sessions = (estimatedMinutes + dailyMinutes - 1) / dailyMinutes;
            for (int session = 1; session <= sessions; session++) {
                String title = sessions == 1 ? step[0] : step[0] + " (" + session + "/" + sessions + ")";
                String guidance = switch (assessment.getCurrentLevel()) {
                    case "ADVANCED" -> "Focus on independent practice and edge cases.";
                    case "INTERMEDIATE" -> "Apply the concepts in a small exercise.";
                    default -> "Start with examples and practice the basics.";
                };
                String description = step[1] + " Work for up to " + dailyMinutes + " minutes. " + guidance;
                itemRepository.save(new RoadmapItem(roadmap, day++, title, description, missionXp));
            }
        }

        return getRoadmap(goalId, email);
    }

    @Transactional(readOnly = true)
    public RoadmapResponse getRoadmap(Long goalId, String email) {

        goalService.getOwnedGoal(goalId, email);

        Roadmap roadmap = roadmapRepository.findByGoalId(goalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Roadmap not generated yet"
                ));

        List<RoadmapItemResponse> items =
                itemRepository.findAllByRoadmapIdOrderByDayNumber(roadmap.getId())
                        .stream()
                        .map(RoadmapItemResponse::from)
                        .toList();

        return new RoadmapResponse(
                goalId,
                roadmap.getTitle(),
                items
        );
    }

    private List<String[]> getTemplate(
            String category,
            String level
    ) {
        if ("DSA".equalsIgnoreCase(category)) {
            return List.of(
                    new String[]{"Arrays", "Learn array basics and solve 3 problems."},
                    new String[]{"Strings", "Practice string traversal and manipulation."},
                    new String[]{"Searching", "Learn linear and binary search."},
                    new String[]{"Sorting", "Understand common sorting algorithms."},
                    new String[]{"Two Pointers", "Solve 3 two-pointer problems."}
            );
        }

        if ("ANDROID".equalsIgnoreCase(category)) {
            return List.of(
                    new String[]{"Kotlin Basics", "Practice variables, functions and classes."},
                    new String[]{"Compose UI", "Build a simple screen using Compose."},
                    new String[]{"State", "Practice remember and mutableStateOf."},
                    new String[]{"ViewModel", "Move screen state into a ViewModel."},
                    new String[]{"API Integration", "Fetch and display data using Retrofit."}
            );
        }

        if ("JAVA".equalsIgnoreCase(category)) {
            return List.of(
                    new String[]{"Java Basics", "Practice variables, loops and methods."},
                    new String[]{"OOP", "Practice encapsulation and inheritance."},
                    new String[]{"Collections", "Use List, Set and Map."},
                    new String[]{"Exception Handling", "Write try-catch examples."},
                    new String[]{"Spring Boot", "Create a simple REST endpoint."}
            );
        }

        return List.of(
                new String[]{"Understand the Basics", "Study the basic concepts of your goal."},
                new String[]{"Build Fundamentals", "Practice the most important fundamentals."},
                new String[]{"Guided Practice", "Complete a small guided exercise."},
                new String[]{"Independent Practice", "Try an exercise without guidance."},
                new String[]{"Review", "Review your progress and identify weak areas."}
        );
    }
}
