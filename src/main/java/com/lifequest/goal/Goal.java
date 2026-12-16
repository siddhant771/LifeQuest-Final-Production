
package com.lifequest.goal;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "goals")
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_email", nullable = false)
    private String ownerEmail;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(name = "target_description")
    private String targetDescription;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected Goal() {}

    public Goal(String ownerEmail, String title,
                String category, String targetDescription) {
        this.ownerEmail = ownerEmail;
        this.title = title;
        this.category = category;
        this.targetDescription = targetDescription;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getOwnerEmail() { return ownerEmail; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getTargetDescription() { return targetDescription; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
