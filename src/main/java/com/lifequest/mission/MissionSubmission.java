
package com.lifequest.mission;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mission_submissions")
public class MissionSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roadmap_item_id", nullable = false, unique = true)
    private Long roadmapItemId;

    @Column(name = "owner_email", nullable = false)
    private String ownerEmail;

    @Column(name = "proof_text", nullable = false, length = 1000)
    private String proofText;

    @Column(name = "proof_url", length = 500)
    private String proofUrl;

    @Column(name = "proof_file_name", length = 255)
    private String proofFileName;

    @Column(name = "proof_file_type", length = 100)
    private String proofFileType;

    @Column(name = "proof_version", nullable = false)
    private int proofVersion = 1;

    @Column(name = "auto_review_state", nullable = false, length = 20)
    private String autoReviewState = "MANUAL";

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "reviewer_note", length = 500)
    private String reviewerNote;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    protected MissionSubmission() {}

    public MissionSubmission(
            Long roadmapItemId,
            String ownerEmail,
            String proofText,
            String proofUrl
    ) {
        this.roadmapItemId = roadmapItemId;
        this.ownerEmail = ownerEmail;
        this.proofText = proofText;
        this.proofUrl = proofUrl;
        this.status = "PENDING_REVIEW";
        this.submittedAt = LocalDateTime.now();
    }

    public void resubmit(String proofText, String proofUrl) {
        this.proofText = proofText;
        this.proofUrl = proofUrl;
        this.status = "PENDING_REVIEW";
        this.reviewerNote = null;
        this.submittedAt = LocalDateTime.now();
        this.reviewedAt = null;
        this.proofVersion++;
    }

    public void review(String decision, String note) {
        this.status = decision;
        this.reviewerNote = note;
        this.reviewedAt = LocalDateTime.now();
    }

    public void setFileDetails(String name, String type) {
        this.proofFileName = name;
        this.proofFileType = type;
        this.autoReviewState = name == null ? "MANUAL" : "QUEUED";
    }

    public void setAutomaticReviewState(String state, String note) {
        this.autoReviewState = state;
        this.reviewerNote = note;
    }

    public int getProofVersion() { return proofVersion; }
    public String getAutoReviewState() { return autoReviewState; }
    public String getProofFileName() { return proofFileName; }
    public String getProofFileType() { return proofFileType; }

    public Long getId() { return id; }
    public Long getRoadmapItemId() { return roadmapItemId; }
    public String getOwnerEmail() { return ownerEmail; }
    public String getProofText() { return proofText; }
    public String getProofUrl() { return proofUrl; }
    public String getStatus() { return status; }
    public String getReviewerNote() { return reviewerNote; }
}
