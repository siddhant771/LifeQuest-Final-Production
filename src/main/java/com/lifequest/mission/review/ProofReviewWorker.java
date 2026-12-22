package com.lifequest.mission.review;

import com.lifequest.mission.MissionSubmission;
import com.lifequest.mission.MissionSubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
public class ProofReviewWorker {
    private static final Logger log = LoggerFactory.getLogger(ProofReviewWorker.class);
    private final MissionSubmissionRepository submissions;
    private final ProofReviewService reviews;
    private final LocalVisionReviewer model;
    private volatile Instant retryAfter = Instant.EPOCH;

    public ProofReviewWorker(MissionSubmissionRepository submissions, ProofReviewService reviews,
                             LocalVisionReviewer model) {
        this.submissions = submissions;
        this.reviews = reviews;
        this.model = model;
    }

    @Scheduled(fixedDelayString = "${app.proof.verification.delay-ms:2000}")
    public void processNext() {
        try {
            if (Instant.now().isBefore(retryAfter)) return;
            MissionSubmission candidate = submissions
                    .findFirstByStatusAndAutoReviewStateOrderBySubmittedAtAsc("PENDING_REVIEW", "QUEUED")
                    .orElse(null);
            if (candidate == null) return;

            ProofReviewService.Verdict verdict;
            try {
                var input = reviews.load(candidate.getId());
                verdict = input.isPresent() ? model.evaluate(input.get())
                        : new ProofReviewService.Verdict("REVIEW", "The attachment is unavailable. A reviewer must check this proof.", "");
            } catch (RuntimeException ex) {
                log.warn("Automatic proof review unavailable for submission {}", candidate.getId());
                retryAfter = Instant.now().plusSeconds(60);
                reviews.noteUnavailable(candidate.getRoadmapItemId(), candidate.getId(), candidate.getProofVersion());
                return;
            }
            reviews.finish(candidate.getRoadmapItemId(), candidate.getId(), candidate.getProofVersion(), verdict);
        } catch (RuntimeException ex) {
            log.warn("Could not finish automatic proof review", ex);
        }
    }
}
