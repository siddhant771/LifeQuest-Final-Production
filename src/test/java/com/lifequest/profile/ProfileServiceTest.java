
package com.lifequest.profile;

import com.lifequest.identity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock ProfileRepository profileRepository;

    @InjectMocks ProfileService profileService;

    @Test
    void shouldReturnOnlyRequestedUsersProfile() {
        User user = new User(
                "Siddhant", "siddhant@example.com", "hashed-password"
        );
        Profile profile = new Profile(user);

        when(profileRepository.findByUserId(user.getId()))
                .thenReturn(Optional.of(profile));

        var response = profileService.getProfile(user.getId());

        assertEquals(user.getId(), response.userId());
        assertEquals("Siddhant", response.name());
        assertEquals("siddhant@example.com", response.email());
    }

    @Test
    void shouldReturnNotFoundForUnknownUser() {
        UUID unknownId = UUID.randomUUID();

        when(profileRepository.findByUserId(unknownId))
                .thenReturn(Optional.empty());

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> profileService.getProfile(unknownId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
