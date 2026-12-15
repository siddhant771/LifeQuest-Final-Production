
package com.lifequest.profile;

import com.lifequest.identity.User;
import com.lifequest.profile.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        Profile profile = findProfile(userId);
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse updateProfile(
            UUID userId,
            UpdateProfileRequest request
    ) {
        Profile profile = findProfile(userId);
        User user = profile.getUser();

        user.updateName(request.name().trim());
        profile.updateBio(request.bio());

        return toResponse(profile);
    }

    private Profile findProfile(UUID userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Profile not found"
                ));
    }

    private ProfileResponse toResponse(Profile profile) {
        User user = profile.getUser();

        return new ProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                profile.getBio()
        );
    }
}
