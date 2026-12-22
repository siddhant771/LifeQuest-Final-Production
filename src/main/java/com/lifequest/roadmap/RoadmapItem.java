
package com.lifequest.roadmap;

import jakarta.persistence.*;

@Entity
@Table(name = "roadmap_items")
public class RoadmapItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "roadmap_id", nullable = false)
    private Roadmap roadmap;

    @Column(name = "day_number", nullable = false)
    private Integer dayNumber;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private boolean completed = false;

    @Column(name = "xp_reward", nullable = false)
    private int xpReward;

    protected RoadmapItem() {}

    public RoadmapItem(
            Roadmap roadmap,
            Integer dayNumber,
            String title,
            String description,
            int xpReward
    ) {
        this.roadmap = roadmap;
        this.dayNumber = dayNumber;
        this.title = title;
        this.description = description;
        this.xpReward = xpReward;
    }
    public void markCompleted() {
        this.completed = true;
    }

    public Long getId() { return id; }
    public Integer getDayNumber() { return dayNumber; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }
    public int getXpReward() { return xpReward; }
    public Roadmap getRoadmap() {
        return roadmap;
    }
}
