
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

    @Column(name = "current_level", nullable = false)
    private String currentLevel;

    @Column(name = "daily_minutes", nullable = false)
    private Integer dailyMinutes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    public void update(String level, Integer minutes) {
        this.currentLevel = level;
        this.dailyMinutes = minutes;
    }

    protected Assessment() {}

    public Assessment(Goal goal, String currentLevel, Integer dailyMinutes) {
        this.goal = goal;
        this.currentLevel = currentLevel;
        this.dailyMinutes = dailyMinutes;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Goal getGoal() { return goal; }
    public String getCurrentLevel() { return currentLevel; }
    public Integer getDailyMinutes() { return dailyMinutes; }
}
