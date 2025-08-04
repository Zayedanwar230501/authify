package in.zayedauthproject.authify.controller;

import in.zayedauthproject.authify.dto.ProfileRequestDto;
import in.zayedauthproject.authify.dto.ProfileResponseDto;
import in.zayedauthproject.authify.service.EmailService;
import in.zayedauthproject.authify.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.*;

@RestController 
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;
    private final EmailService emailService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponseDto Register(@Valid @RequestBody ProfileRequestDto request){
        ProfileResponseDto response = profileService.createProfile(request);
        emailService.sendWelcomeEmail(request.getEmail(),request.getName());
        return response;
    }

    @GetMapping("/profile")
    public ProfileResponseDto getProfile(@CurrentSecurityContext(expression = "authentication?.name") String email){
       return profileService.getProfile(email);
    }
}
