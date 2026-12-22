
package com.lifequest.mission;

import com.lifequest.goal.Goal;
import com.lifequest.goal.GoalService;
import com.lifequest.mission.dto.*;
import com.lifequest.progress.ProgressService;
import com.lifequest.roadmap.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MissionService {

    private final GoalService goalService;
    private final RoadmapRepository roadmapRepository;
    private final RoadmapItemRepository itemRepository;
    private final MissionSubmissionRepository submissionRepository;
    private final ProgressService progressService;
    private final String adminEmail;

    public MissionService(
            GoalService goalService,
            RoadmapRepository roadmapRepository,
            RoadmapItemRepository itemRepository,
            MissionSubmissionRepository submissionRepository,
            ProgressService progressService,
            @Value("${app.admin.email:}") String adminEmail
    ) {
        this.goalService = goalService;
        this.roadmapRepository = roadmapRepository;
        this.itemRepository = itemRepository;
        this.submissionRepository = submissionRepository;
        this.progressService = progressService;
        this.adminEmail = adminEmail;
    }

    @Transactional(readOnly = true)
    public List<MissionResponse> getMissions(Long goalId, String email) {
        goalService.getOwnedGoal(goalId, email);

        Roadmap roadmap = roadmapRepository.findByGoalId(goalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Roadmap not found"
                ));

        List<RoadmapItem> items = itemRepository
                .findAllByRoadmapIdOrderByDayNumber(roadmap.getId());
        if (items.isEmpty()) return List.of();

        Map<Long, MissionSubmission> submissions = submissionRepository
                .findAllByRoadmapItemIdIn(items.stream().map(RoadmapItem::getId).toList())
                .stream()
                .collect(Collectors.toMap(MissionSubmission::getRoadmapItemId, submission -> submission));

        return items.stream()
                .map(item -> {
                    MissionSubmission submission = submissions.get(item.getId());

                    return new MissionResponse(
                            item.getId(),
                            item.getDayNumber(),
                            item.getTitle(),
                            item.getDescription(),
                            submission == null ? "NOT_STARTED" : submission.getStatus(),
                            submission == null ? null : submission.getProofText(),
                            submission == null ? null : submission.getProofUrl(),
                            submission == null ? null : submission.getReviewerNote(),
                            item.getXpReward()
                    );
                })
                .toList();
    }

    @Transactional
    public MissionResponse submitProof(
            Long goalId,
            Long missionId,
            String email,
            SubmitProofRequest request
    ) {
        goalService.getOwnedGoal(goalId, email);

        Roadmap roadmap = roadmapRepository.findByGoalId(goalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Roadmap not found"
                ));

        RoadmapItem item = itemRepository.lockForUpdate(missionId)
                .filter(value -> value.getRoadmap().getId().equals(roadmap.getId()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mission not found"
                ));

        MissionSubmission submission =
                submissionRepository.lockByRoadmapItemId(missionId)
                        .orElse(null);

        if (submission != null &&
                !submission.getOwnerEmail().equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Not your mission"
            );
        }

        if (submission != null &&
                !"REJECTED".equals(submission.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only rejected submissions can be resubmitted"
            );
        }

        if (submission == null) {
            submission = new MissionSubmission(
                    missionId,
                    email,
                    request.proofText(),
                    request.proofUrl()
            );
        } else {
            submission.resubmit(
                    request.proofText(),
                    request.proofUrl()
            );
        }

        submission = submissionRepository.save(submission);

        return toResponse(item, submission);
    }

    @Transactional
    public MissionResponse review(
            Long missionId,
            String reviewerEmail,
            ReviewSubmissionRequest request
    ) {
        if (adminEmail.isBlank() ||
                !adminEmail.equalsIgnoreCase(reviewerEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Reviewer access required"
            );
        }

        RoadmapItem item = itemRepository.lockForUpdate(missionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mission not found"
                ));

        MissionSubmission submission =
                submissionRepository.lockByRoadmapItemId(missionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Submission not found"
                        ));

        if (!"PENDING_REVIEW".equals(submission.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Submission already reviewed"
            );
        }

        String decision = request.decision();

        submission.review(decision, request.reviewerNote());

        if ("APPROVED".equals(decision)) {
            item.markCompleted();

            progressService.awardXp(
                    submission.getOwnerEmail(),
                    submission.getId(),
                    item.getXpReward()
            );
        }

        submissionRepository.save(submission);
        itemRepository.save(item);

        return toResponse(item, submission);
    }

    private MissionResponse toResponse(
            RoadmapItem item,
            MissionSubmission submission
    ) {
        return new MissionResponse(
                item.getId(),
                item.getDayNumber(),
                item.getTitle(),
                item.getDescription(),
                submission.getStatus(),
                submission.getProofText(),
                submission.getProofUrl(),
                submission.getReviewerNote(),
                item.getXpReward()
        );
    }
}
