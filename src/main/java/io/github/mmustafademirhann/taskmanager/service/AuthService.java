package io.github.mmustafademirhann.taskmanager.service;

import io.github.mmustafademirhann.taskmanager.dto.AuthResponse;
import io.github.mmustafademirhann.taskmanager.dto.LoginRequest;
import io.github.mmustafademirhann.taskmanager.dto
    .RegisterRequest;
import io.github.mmustafademirhann.taskmanager.exception
    .DuplicateEmailException;
import io.github.mmustafademirhann.taskmanager.model.User;
import io.github.mmustafademirhann.taskmanager.repository
    .UserRepository;
import io.github.mmustafademirhann.taskmanager.security
    .JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication
    .AuthenticationManager;
import org.springframework.security.authentication
    .UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password
    .PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        User user = User.builder()
            .name(request.name())
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))
            .build();
        userRepository.save(user);
        String token = jwtService.generateToken(user.getEmail());
        return AuthResponse.bearer(
            token, user.getEmail(), user.getName());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.email(), request.password()));
        User user = userRepository.findByEmail(request.email())
            .orElseThrow();
        String token = jwtService.generateToken(user.getEmail());
        return AuthResponse.bearer(
            token, user.getEmail(), user.getName());
    }
}
