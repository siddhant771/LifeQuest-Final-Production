package com.lifequest.assessment;

import com.lifequest.goal.Goal;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "assessments")
public class Assessment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goal_id", nullable = false, unique = true)
    private Goal goal;

    @Column(name = "goal_outcome", nullable = false, length = 500)
    private String goalOutcome;

    @Column(name = "available_days", nullable = false)
    private Integer availableDays;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected Assessment() {}

    public Assessment(Goal goal, String goalOutcome, Integer availableDays) {
        this.goal = goal;
        this.createdAt = LocalDateTime.now();
        update(goalOutcome, availableDays);
    }

    public void update(String goalOutcome, Integer availableDays) {
        this.goalOutcome = goalOutcome.trim();
        this.availableDays = availableDays;
    }

    public Long getId() { return id; }
    public Goal getGoal() { return goal; }
    public String getGoalOutcome() { return goalOutcome; }
    public Integer getAvailableDays() { return availableDays; }
}
