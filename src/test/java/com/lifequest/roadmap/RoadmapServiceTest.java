package com.lifequest.roadmap;

import com.lifequest.assessment.Assessment;
import com.lifequest.assessment.AssessmentRepository;
import com.lifequest.goal.Goal;
import com.lifequest.goal.GoalRepository;
import com.lifequest.goal.GoalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoadmapServiceTest {
    private final GoalService goals = mock(GoalService.class);
    private final GoalRepository goalRepository = mock(GoalRepository.class);
    private final AssessmentRepository assessments = mock(AssessmentRepository.class);
    private final RoadmapRepository roadmaps = mock(RoadmapRepository.class);
    private final RoadmapItemRepository items = mock(RoadmapItemRepository.class);
    private final RoadmapService service = new RoadmapService(goals, goalRepository, assessments, roadmaps, items, 75);
    private final Goal goal = mock(Goal.class);
    private final Assessment assessment = mock(Assessment.class);
    private final Roadmap roadmap = mock(Roadmap.class);

    @BeforeEach
    void setUp() {
        when(goals.getOwnedGoal(1L, "user")).thenReturn(goal);
        when(assessments.findByGoalId(1L)).thenReturn(Optional.of(assessment));
        when(assessment.getCurrentLevel()).thenReturn("BEGINNER");
        when(assessment.getDailyMinutes()).thenReturn(30);
        when(goal.getTitle()).thenReturn("Learn Java");
        when(goal.getCategory()).thenReturn("JAVA");
        when(roadmaps.save(any())).thenReturn(roadmap);
        when(roadmap.getId()).thenReturn(2L);
        when(roadmap.getTitle()).thenReturn("Learn Java Roadmap");
    }

    @Test
    void schedulesSessionsWithinDailyTimeAndUsesConfiguredReward() {
        when(roadmaps.findByGoalId(1L)).thenReturn(Optional.empty(), Optional.of(roadmap));
        when(items.findAllByRoadmapIdOrderByDayNumber(2L)).thenReturn(List.of());
        service.generate(1L, "user");
        ArgumentCaptor<RoadmapItem> saved = ArgumentCaptor.forClass(RoadmapItem.class);
        verify(items, times(15)).save(saved.capture());
        assertEquals(75, saved.getAllValues().get(0).getXpReward());
        assertEquals(15, saved.getAllValues().get(14).getDayNumber());
    }

    @Test
    void repeatedGenerationKeepsExistingRoadmap() {
        when(roadmaps.findByGoalId(1L)).thenReturn(Optional.of(roadmap));
        when(items.findAllByRoadmapIdOrderByDayNumber(2L)).thenReturn(List.of());
        service.generate(1L, "user");
        verify(roadmaps, never()).save(any());
        verify(items, never()).deleteAll();
    }
}
