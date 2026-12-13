package com.lifequest.health;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTest {

    private final HealthController controller =
            new HealthController();

    @Test
    void shouldReturnUpStatus() {

        var response = controller.checkHealth();

        assertEquals("UP", response.get("status"));

        assertEquals(
                "LifeQuest Backend",
                response.get("application")
        );
    }
}