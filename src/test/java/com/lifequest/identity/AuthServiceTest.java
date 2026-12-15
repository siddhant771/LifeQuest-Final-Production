
package com.lifequest.identity;

import com.lifequest.identity.dto.RegisterRequest;
import com.lifequest.profile.Profile;
import com.lifequest.profile.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock ProfileRepository profileRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;

    @InjectMocks AuthService authService;

    @Test
    void shouldRegisterNewUser() {
        var request = new RegisterRequest(
                "Siddhant", "siddhant@example.com", "StrongPassword123"
        );

        when(userRepository.existsByEmail("siddhant@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("StrongPassword123"))
                .thenReturn("hashed-password");
        when(jwtService.generateToken(any()))
                .thenReturn("test-jwt");

        var response = authService.register(request);

        assertEquals("Siddhant", response.name());
        assertEquals("siddhant@example.com", response.email());
        assertEquals("test-jwt", response.token());

        verify(userRepository).save(any(User.class));
        verify(profileRepository).save(any(Profile.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        var request = new RegisterRequest(
                "Siddhant", "siddhant@example.com", "StrongPassword123"
        );

        when(userRepository.existsByEmail("siddhant@example.com"))
                .thenReturn(true);

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userRepository, never()).save(any());
    }
}
