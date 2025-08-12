package com.niwasa.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final Duration REFRESH_TOKEN_EXPIRY = Duration.ofDays(7);

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public String generateRefreshToken(String email) {
        String refreshToken = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(refreshToken, email, REFRESH_TOKEN_EXPIRY);
        return refreshToken;
    }

    public Optional<String> validateRefreshToken(String refreshToken) {
        String email = redisTemplate.opsForValue().get(refreshToken);
        return Optional.ofNullable(email);
    }

    public void deleteRefreshToken(String refreshToken) {
        redisTemplate.delete(refreshToken);
    }

    public void deleteAllTokensForEmail(String email) {


    }
}
