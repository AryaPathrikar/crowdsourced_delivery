package com.crowddelivery.service;

import com.crowddelivery.dto.AuthResponse;
import com.crowddelivery.dto.LoginRequest;
import com.crowddelivery.dto.RegisterRequest;
import com.crowddelivery.entity.User;
import com.crowddelivery.repository.UserRepository;
import com.crowddelivery.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service for user authentication and registration.
 * Handles password encoding, JWT token generation, and user validation.
 */
@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
        
        user = userRepository.save(user);
        
        String token = tokenProvider.generateToken(user.getEmail());
        
        return new AuthResponse(
            token,
            user.getEmail(),
            user.getName(),
            user.getRole(),
            user.getId()
        );
    }
    
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String token = tokenProvider.generateToken(user.getEmail());
        
        return new AuthResponse(
            token,
            user.getEmail(),
            user.getName(),
            user.getRole(),
            user.getId()
        );
    }
}

