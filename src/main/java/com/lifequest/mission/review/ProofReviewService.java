package com.lifequest.mission.review;

import com.lifequest.mission.*;
import com.lifequest.progress.ProgressService;
import com.lifequest.roadmap.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class ProofReviewService {
    private final MissionSubmissionRepository submissions;
    private final MissionProofFileRepository files;
    private final RoadmapItemRepository items;
    private final ProgressService progress;

    public ProofReviewService(MissionSubmissionRepository submissions, MissionProofFileRepository files,
                              RoadmapItemRepository items, ProgressService progress) {
        this.submissions = submissions;
        this.files = files;
        this.items = items;
        this.progress = progress;
    }

    public record Input(Long submissionId, Long missionId, int version, String title,
                        String description, String goal, String category, String fileType, byte[] content) {}

    public record Verdict(String decision, String reason, String evidence) {}

    @Transactional(readOnly = true)
    public Optional<Input> load(Long id) {
        return submissions.findById(id).flatMap(s ->
            items.findById(s.getRoadmapItemId()).flatMap(item ->
                files.findById(s.getId()).map(file -> new Input(
                    s.getId(), item.getId(), s.getProofVersion(), item.getTitle(),
                    item.getDescription(), item.getRoadmap().getGoal().getTitle(),
                    item.getRoadmap().getGoal().getCategory(), s.getProofFileType(), file.getContent()
                ))
            )
        );
    }

    @Transactional
    public void noteUnavailable(Long missionId, Long submissionId, int version) {
        if (items.lockForUpdate(missionId).isEmpty()) return;
        MissionSubmission s = submissions.lockByRoadmapItemId(missionId).orElse(null);
        if (s != null && s.getId().equals(submissionId) && s.getProofVersion() == version
                && "PENDING_REVIEW".equals(s.getStatus()) && "QUEUED".equals(s.getAutoReviewState())) {
            s.setAutomaticReviewState("QUEUED", "Automatic review is temporarily unavailable. Retrying.");
        }
    }

    @Transactional
    public void finish(Long missionId, Long submissionId, int version, Verdict verdict) {
        RoadmapItem item = items.lockForUpdate(missionId).orElse(null);
        if (item == null) return;
        MissionSubmission s = submissions.lockByRoadmapItemId(missionId).orElse(null);
        if (s == null || !s.getId().equals(submissionId) || s.getProofVersion() != version
                || !"PENDING_REVIEW".equals(s.getStatus()) || !"QUEUED".equals(s.getAutoReviewState())) return;

        String note = verdict.reason() == null ? "" : verdict.reason().trim();
        if (note.length() > 500) note = note.substring(0, 500);
        switch (verdict.decision()) {
            case "APPROVE" -> {
                if (verdict.evidence() == null || verdict.evidence().isBlank() || note.isBlank()) {
                    s.setAutomaticReviewState("MANUAL", "The evidence needs a reviewer.");
                    return;
                }
                s.review("APPROVED", note);
                s.setAutomaticReviewState("DONE", note);
                item.markCompleted();
                progress.awardXp(s.getOwnerEmail(), s.getId(), item.getXpReward());
            }
            case "REJECT" -> {
                s.review("REJECTED", note.isBlank() ? "The file does not demonstrate this mission. Please resubmit." : note);
                s.setAutomaticReviewState("DONE", s.getReviewerNote());
            }
            default -> s.setAutomaticReviewState("MANUAL",
                    note.isBlank() ? "The evidence needs a reviewer." : note);
        }
    }
}
