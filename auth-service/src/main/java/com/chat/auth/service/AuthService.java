package com.chat.auth.service;

import com.chat.auth.entity.RefreshToken;
import com.chat.auth.entity.User;
import com.chat.auth.repository.RefreshTokenRepository;
import com.chat.auth.repository.UserRepository;
import com.chat.common.dto.AuthResponse;
import com.chat.common.dto.LoginRequest;
import com.chat.common.dto.RegisterRequest;
import com.chat.common.exceptions.CustomExceptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${jwt.expiration}")
    private long jwtExpirationInMs;
    @Value("${jwt.refresh-expiration}")
    private long refreshExpirationInMs;

    @Transactional
    public AuthResponse register(RegisterRequest request){
        log.info("Registering new user: {}", request.getEmail());

        if(userRepository.existsByEmail(request.getEmail())){
            throw new CustomExceptions("Email already registered", HttpStatus.BAD_REQUEST);
        }

        if(userRepository.existsByUsername(request.getUsername())) {
            throw new CustomExceptions("Username already taken", HttpStatus.BAD_REQUEST);
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully: {}",user.getId());

        return generateAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("User login attempt: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomExceptions("Invalid email or password", HttpStatus.UNAUTHORIZED));

        if(!passwordEncoder.matches(request.getPassword(),user.getPasswordHash())) {
            throw new CustomExceptions("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        if(!user.isEnabled()) {
            throw new CustomExceptions("User account is disabled", HttpStatus.FORBIDDEN);
        }

        log.info("Login successful for user: {}",user.getId());

        return generateAuthResponse(user);
    }

    @Transactional
    public AuthResponse refreshToken(String refreshTokenStr) {
        log.info("Refresh token request");

        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new CustomExceptions("Invalid refresh token", HttpStatus.UNAUTHORIZED));
        
        
        if(refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new CustomExceptions("Refresh token expired", HttpStatus.UNAUTHORIZED);
        }

        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new CustomExceptions("User not found", HttpStatus.NOT_FOUND));


        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(),user.getEmail());

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshTokenStr)
                .tokenType("Bearer")
                .expiresIn(jwtExpirationInMs / 1000)
                .userId(user.getId().toString())
                .email(user.getEmail())
                .build();
    }

    @Transactional
    public void logout(UUID userId) {
        log.info("Logout user: {}", userId);
        refreshTokenRepository.deleteByUserId(userId);
    }

    private AuthResponse generateAuthResponse(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(),user.getEmail());

        String refreshTokenStr = UUID.randomUUID().toString();
        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenStr)
                .userId(user.getId())
                .expiresAt(LocalDateTime.now().plusSeconds(refreshExpirationInMs / 1000))
                .build();
        
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshTokenStr)
                .tokenType("Bearer")
                .expiresIn(jwtExpirationInMs / 1000)
                .userId(user.getId().toString())
                .email(user.getEmail())
                .build();
    }
}