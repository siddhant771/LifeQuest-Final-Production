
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
import java.util.Base64;
import java.util.Set;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MissionService {

    private final GoalService goalService;
    private final RoadmapRepository roadmapRepository;
    private final RoadmapItemRepository itemRepository;
    private final MissionSubmissionRepository submissionRepository;
    private final ProgressService progressService;
    private final MissionProofFileRepository fileRepository;
    private final String adminEmail;

    public MissionService(
            GoalService goalService,
            RoadmapRepository roadmapRepository,
            RoadmapItemRepository itemRepository,
            MissionSubmissionRepository submissionRepository,
            ProgressService progressService,
            MissionProofFileRepository fileRepository,
            @Value("${app.admin.email:}") String adminEmail
    ) {
        this.goalService = goalService;
        this.roadmapRepository = roadmapRepository;
        this.itemRepository = itemRepository;
        this.submissionRepository = submissionRepository;
        this.progressService = progressService;
        this.fileRepository = fileRepository;
        this.adminEmail = adminEmail;
    }

    @Transactional(readOnly = true)
    public List<MissionResponse> getMissions(Long goalId, String email, Long proofMissionId) {
        goalService.getOwnedGoal(goalId, email);

        Roadmap roadmap = roadmapRepository.findByGoalId(goalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Roadmap not found"
                ));

        List<RoadmapItem> items = itemRepository
                .findAllByRoadmapIdOrderByDayNumber(roadmap.getId());
        if (proofMissionId != null) items = items.stream().filter(i -> i.getId().equals(proofMissionId)).toList();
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
                            item.getXpReward(),
                            submission == null ? null : submission.getProofFileName(),
                            submission == null ? null : submission.getProofFileType(),
                            proofMissionId == null || submission == null ? null : fileRepository
                                    .findById(submission.getId())
                                    .map(file -> Base64.getEncoder().encodeToString(file.getContent()))
                                    .orElse(null)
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
                    request.proofText() == null ? "" : request.proofText().trim(),
                    request.proofUrl()
            );
        } else {
            submission.resubmit(
                    request.proofText() == null ? "" : request.proofText().trim(),
                    request.proofUrl()
            );
        }

        submission = submissionRepository.saveAndFlush(submission);
        saveFile(submission, request);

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
                item.getXpReward(),
                submission.getProofFileName(),
                submission.getProofFileType(),
                null
        );
    }

    private void saveFile(MissionSubmission submission, SubmitProofRequest request) {
        if (request.fileBase64() == null || request.fileBase64().isBlank()) {
            submission.setFileDetails(null, null);
            fileRepository.deleteById(submission.getId());
            return;
        }
        if (!Set.of("image/png", "image/jpeg", "image/webp", "application/pdf").contains(request.fileType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a PNG, JPEG, WebP or PDF file");
        }
        byte[] content;
        try {
            content = Base64.getDecoder().decode(request.fileBase64());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file content");
        }
        if (content.length == 0 || content.length > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File must be between 1 byte and 5 MB");
        }
        submission.setFileDetails(request.fileName().trim(), request.fileType());
        fileRepository.save(new MissionProofFile(submission.getId(), content));
    }
}
