
package com.lifequest.progress;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "xp_transactions")
public class XpTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_email", nullable = false)
    private String ownerEmail;

    @Column(name = "submission_id", nullable = false, unique = true)
    private Long submissionId;

    @Column(name = "xp_amount", nullable = false)
    private Integer xpAmount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected XpTransaction() {}

    public XpTransaction(
            String ownerEmail,
            Long submissionId,
            Integer xpAmount
    ) {
        this.ownerEmail = ownerEmail;
        this.submissionId = submissionId;
        this.xpAmount = xpAmount;
        this.createdAt = LocalDateTime.now();
    }
}
