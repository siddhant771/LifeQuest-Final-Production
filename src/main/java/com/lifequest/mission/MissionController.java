
package com.lifequest.mission;

import com.lifequest.mission.dto.*;
import com.lifequest.progress.ProgressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class MissionController {

    private final MissionService missionService;
    private final ProgressService progressService;

    public MissionController(
            MissionService missionService,
            ProgressService progressService
    ) {
        this.missionService = missionService;
        this.progressService = progressService;
    }

    @GetMapping("/goals/{goalId}/missions")
    public List<MissionResponse> getMissions(
            @PathVariable Long goalId,
            @RequestParam(required = false) Long proofMissionId,
            Authentication authentication
    ) {
        return missionService.getMissions(
                goalId, authentication.getName(), proofMissionId
        );
    }

    @PostMapping("/goals/{goalId}/missions/{missionId}/proof")
    @ResponseStatus(HttpStatus.CREATED)
    public MissionResponse submitProof(
            @PathVariable Long goalId,
            @PathVariable Long missionId,
            @Valid @RequestBody SubmitProofRequest request,
            Authentication authentication
    ) {
        return missionService.submitProof(
                goalId,
                missionId,
                authentication.getName(),
                request
        );
    }

    @PostMapping("/missions/{missionId}/review")
    public MissionResponse review(
            @PathVariable Long missionId,
            @Valid @RequestBody ReviewSubmissionRequest request,
            Authentication authentication
    ) {
        return missionService.review(
                missionId,
                authentication.getName(),
                request
        );
    }

    @GetMapping("/progress/me")
    public Map<String, Integer> getProgress(
            Authentication authentication
    ) {
        return Map.of(
                "totalXp",
                progressService.getTotalXp(authentication.getName())
        );
    }
}
