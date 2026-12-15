
package com.lifequest.profile;

import com.lifequest.identity.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "profiles")
public class Profile {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 500)
    private String bio;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Profile() {}

    public Profile(User user) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public User getUser() { return user; }
    public String getBio() { return bio; }

    public void updateBio(String bio) {
        this.bio = bio;
        this.updatedAt = Instant.now();
    }
}
