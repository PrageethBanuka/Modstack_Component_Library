package com.modstack.backend.controller;

import com.modstack.backend.dto.LoginRequest;
import com.modstack.backend.dto.RegisterRequest;
import com.modstack.backend.model.User;
import com.modstack.backend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import com.modstack.backend.repository.UserRepository;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            User saved = authService.register(req);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new RegistrationResponse(saved.getId(), saved.getEmail()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Registration failed");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            String token = authService.login(req);
            return ResponseEntity.ok(new LoginResponse(token));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Login failed");
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> profile(Authentication authentication) {
        String email = (String) authentication.getPrincipal();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        User user = userOpt.get();
        // Exclude sensitive fields
        return ResponseEntity.ok(new ProfileResponse(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getRole(),
            user.getAuthProvider(),
            user.getProfileImage()
        ));
    }

    @PatchMapping("/profile")
    public ResponseEntity<?> updateProfile(Authentication authentication, @RequestBody UpdateProfileRequest req) {
        String email = (String) authentication.getPrincipal();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        User u = userOpt.get();
        if (req.firstName() != null) u.setFirstName(req.firstName());
        if (req.lastName() != null) u.setLastName(req.lastName());
        if (req.profileImage() != null) u.setProfileImage(req.profileImage());
        userRepository.save(u);
        return ResponseEntity.ok(new ProfileResponse(
            u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getRole(), u.getAuthProvider(), u.getProfileImage()
        ));
    }

    record RegistrationResponse(String id, String email) {}
    record LoginResponse(String token) {}
    record ProfileResponse(String id, String firstName, String lastName, String email, String role, String authProvider, String profileImage) {}
    record UpdateProfileRequest(String firstName, String lastName, String profileImage) {}
}
