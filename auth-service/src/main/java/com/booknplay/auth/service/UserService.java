package com.booknplay.auth.service;

import com.booknplay.auth.domain.Role;
import com.booknplay.auth.domain.UserAccount;
import com.booknplay.auth.dto.AuthResponse;
import com.booknplay.auth.dto.LoginRequest;
import com.booknplay.auth.dto.RegisterRequest;
import com.booknplay.auth.dto.UpdateUserRequest;
import com.booknplay.auth.dto.UserResponse;
import com.booknplay.auth.events.UserRegisteredEvent;
import com.booknplay.auth.repository.UserAccountRepository;
import com.booknplay.auth.security.JwtService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;
    private final String userEventsTopic;

    public UserService(UserAccountRepository userAccountRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate,
                       @Value("${booknplay.kafka.topics.user-events:user-events}") String userEventsTopic) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.kafkaTemplate = kafkaTemplate;
        this.userEventsTopic = userEventsTopic;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        userAccountRepository.lockByEmail(request.email()).ifPresent(existing -> {
            throw new EntityExistsException("Email already registered");
        });

        UserAccount account = new UserAccount();
        account.setEmail(request.email().toLowerCase());
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        account.setName(request.name());
        account.setRole(request.role());
        UserAccount saved = userAccountRepository.save(account);
        kafkaTemplate.send(userEventsTopic, new UserRegisteredEvent(
                saved.getId(), saved.getEmail(), saved.getRole(), saved.getCreatedAt()));
        return toResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserAccount account = userAccountRepository.findByEmail(request.email())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        String token = jwtService.generateToken(account.getId(), account.getEmail(), account.getRole());
        return new AuthResponse(token, 60L * 60L * 2); // 2 hours default
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateUserRequest request) {
        UserAccount account = userAccountRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        account.setName(request.name());
        return toResponse(userAccountRepository.save(account));
    }

    @Transactional
    public UserResponse changeRole(Long userId, Role role) {
        UserAccount account = userAccountRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        account.setRole(role);
        return toResponse(userAccountRepository.save(account));
    }

    public UserResponse findByEmail(String email) {
        return userAccountRepository.findByEmail(email)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    public List<UserResponse> findAllUsers() {
        return userAccountRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private UserResponse toResponse(UserAccount user) {
        Long id = Objects.requireNonNull(user.getId(), "User id must not be null");
        String email = Objects.requireNonNull(user.getEmail(), "User email must not be null");
        String name = Objects.requireNonNullElse(user.getName(), "");
        return new UserResponse(id, email, name, user.getRole());
    }
}

