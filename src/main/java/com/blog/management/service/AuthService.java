package com.blog.management.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.blog.management.dto.auth.AuthResponse;
import com.blog.management.dto.auth.LoginRequest;
import com.blog.management.dto.auth.RefreshRequest;
import com.blog.management.dto.auth.RegisterRequest;
import com.blog.management.entity.Role;
import com.blog.management.entity.User;
import com.blog.management.repository.UserRepository;
import com.blog.management.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {

        if(userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ROLE_USER);

        User saved= userRepository.save(user);
        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, saved.getUsername(), saved.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
       Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = (User) authentication.getPrincipal();

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }

    public AuthResponse refresh(RefreshRequest request){
        String email = jwtService.extractUsername(request.getToken());
         System.out.println("EMAIL FROM TOKEN = " + email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));

        // Allow refresh when token signature is valid even if token expired
        if (!jwtService.isTokenSignatureValid(request.getToken())) {
            throw new IllegalArgumentException("Token signature invalid");
        }

        String newToken = jwtService.generateToken(user);
        return new AuthResponse(newToken, user.getUsername(), user.getRole().name());
    }
    
}
