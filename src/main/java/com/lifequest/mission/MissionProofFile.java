package com.lifequest.mission;

import jakarta.persistence.*;

@Entity
@Table(name = "mission_proof_files")
public class MissionProofFile {
    @Id
    @Column(name = "submission_id")
    private Long submissionId;

    @Column(name = "file_content", nullable = false, columnDefinition = "bytea")
    private byte[] content;

    protected MissionProofFile() {}

    public MissionProofFile(Long submissionId, byte[] content) {
        this.submissionId = submissionId;
        this.content = content;
    }

    public byte[] getContent() { return content; }
}
