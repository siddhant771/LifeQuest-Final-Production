
package com.lifequest.progress;

import jakarta.persistence.*;

@Entity
@Table(name = "user_progress")
public class UserProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_email", nullable = false, unique = true)
    private String ownerEmail;

    @Column(name = "total_xp", nullable = false)
    private Integer totalXp = 0;

    protected UserProgress() {}

    public UserProgress(String ownerEmail) {
        this.ownerEmail = ownerEmail;
        this.totalXp = 0;
    }

    public void addXp(int xp) {
        this.totalXp += xp;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public Integer getTotalXp() {
        return totalXp;
    }
}
