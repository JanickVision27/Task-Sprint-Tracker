package com.tracker.backend.service;

import com.tracker.backend.dto.AuthResponse;
import com.tracker.backend.dto.LoginRequest;
import com.tracker.backend.dto.RegisterRequest;
import com.tracker.backend.entity.Role;
import com.tracker.backend.entity.User;
import com.tracker.backend.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager; // Verifies login credentials
    private final JwtService jwtService;                       // Generates the JWT token
    private final EmailService emailService;                   // Sends the welcome email through Brevo

    // Constructor: Spring automatically injects all dependencies here
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    public AuthResponse register(RegisterRequest request) {
        // 1. Check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use: " + request.getEmail());
        }

        // 2. Create new User object
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());

        // 3. SCRAMBLE THE PASSWORD! Never save plain text.
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // 4. Set role. If they didn't provide one, default to MEMBER
        if (request.getRole() == null) {
            user.setRole(Role.MEMBER);
        } else {
            user.setRole(request.getRole());
        }

        // 5. Save to database
        User savedUser = userRepository.save(user);

        // 6. Welcome / confirmation email. This runs on a background thread (@Async) and
        //    swallows its own failures, so a Brevo hiccup can never fail the registration.
        emailService.sendWelcomeEmail(savedUser.getName(), savedUser.getEmail(), savedUser.getRole());

        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );

        return new AuthResponse("User registered successfully!", null, userInfo);
    }

    public AuthResponse login(LoginRequest request) {
        // 1. Ask Spring Security to verify the email and password.
        // If the password is wrong, this throws a BadCredentialsException automatically.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. If we get here, the password was correct! Find the user in our DB.
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalStateException("User not found after authentication."));

        // 3. Generate the JWT "keycard" for this user
        String jwtToken = jwtService.generateToken(user.getEmail());

        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );

        // 4. Return the token and user details to the frontend
        return new AuthResponse("Login successful!", jwtToken, userInfo);
    }
}
