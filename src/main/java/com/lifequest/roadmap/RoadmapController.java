
package com.lifequest.roadmap;

import com.lifequest.assessment.AssessmentService;
import com.lifequest.assessment.dto.AssessmentRequest;
import com.lifequest.roadmap.dto.RoadmapResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/goals/{goalId}")
public class RoadmapController {

    private final AssessmentService assessmentService;
    private final RoadmapService roadmapService;

    public RoadmapController(
            AssessmentService assessmentService,
            RoadmapService roadmapService
    ) {
        this.assessmentService = assessmentService;
        this.roadmapService = roadmapService;
    }

    @PostMapping("/assessment")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void saveAssessment(
            @PathVariable Long goalId,
            @Valid @RequestBody AssessmentRequest request,
            Authentication authentication
    ) {
        assessmentService.save(
                goalId,
                authentication.getName(),
                request
        );
    }

    @GetMapping("/assessment")
    public AssessmentRequest getAssessment(
            @PathVariable Long goalId, Authentication authentication) {
        return assessmentService.get(goalId, authentication.getName());
    }

    @PostMapping("/roadmap")
    public RoadmapResponse generate(
            @PathVariable Long goalId,
            Authentication authentication
    ) {
        return roadmapService.generate(
                goalId,
                authentication.getName()
        );
    }

    @GetMapping("/roadmap")
    public RoadmapResponse get(
            @PathVariable Long goalId,
            Authentication authentication
    ) {
        return roadmapService.getRoadmap(
                goalId,
                authentication.getName()
        );
    }
}
