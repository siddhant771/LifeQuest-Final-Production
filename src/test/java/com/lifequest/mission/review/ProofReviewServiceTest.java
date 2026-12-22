package com.lifequest.mission.review;

import com.lifequest.mission.MissionSubmission;
import com.lifequest.mission.MissionSubmissionRepository;
import com.lifequest.mission.MissionProofFileRepository;
import com.lifequest.progress.ProgressService;
import com.lifequest.roadmap.RoadmapItem;
import com.lifequest.roadmap.RoadmapItemRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class ProofReviewServiceTest {
    private final MissionSubmissionRepository submissions = mock(MissionSubmissionRepository.class);
    private final RoadmapItemRepository items = mock(RoadmapItemRepository.class);
    private final ProgressService progress = mock(ProgressService.class);
    private final MissionSubmission submission = mock(MissionSubmission.class);
    private final RoadmapItem item = mock(RoadmapItem.class);
    private final ProofReviewService service = new ProofReviewService(
            submissions, mock(MissionProofFileRepository.class), items, progress);

    @BeforeEach
    void setup() {
        when(items.lockForUpdate(10L)).thenReturn(Optional.of(item));
        when(submissions.lockByRoadmapItemId(10L)).thenReturn(Optional.of(submission));
        when(submission.getId()).thenReturn(20L);
        when(submission.getProofVersion()).thenReturn(1);
        when(submission.getStatus()).thenReturn("PENDING_REVIEW");
        when(submission.getAutoReviewState()).thenReturn("QUEUED");
    }

    @Test
    void awardsOnlyForApprovalWithEvidence() {
        when(submission.getOwnerEmail()).thenReturn("user");
        when(item.getXpReward()).thenReturn(75);
        service.finish(10L, 20L, 1, new ProofReviewService.Verdict("APPROVE", "Task shown", "Completed output"));
        verify(progress).awardXp("user", 20L, 75);
        verify(item).markCompleted();
        verify(submission).review("APPROVED", "Task shown");
    }

    @Test
    void rejectionDoesNotAwardXp() {
        service.finish(10L, 20L, 1, new ProofReviewService.Verdict("REJECT", "Missing output", ""));
        verifyNoInteractions(progress);
        verify(submission).review("REJECTED", "Missing output");
    }

    @Test
    void staleReviewCannotAwardXp() {
        service.finish(10L, 20L, 2, new ProofReviewService.Verdict("APPROVE", "Done", "Output"));
        verifyNoInteractions(progress);
        verify(submission, never()).review(anyString(), anyString());
    }
}
