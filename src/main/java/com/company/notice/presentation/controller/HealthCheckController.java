package com.company.notice.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthCheckController {

    private final DataSource dataSource;
    private final RedisConnectionFactory redisConnectionFactory;

    @GetMapping("/detailed")
    public ResponseEntity<Map<String, Object>> getDetailedHealth() {
        Map<String, Object> health = new HashMap<>();

        // 데이터베이스 상태 확인
        health.put("database", checkDatabase());

        // Redis 상태 확인
        health.put("redis", checkRedis());

        // 애플리케이션 상태
        health.put("application", Map.of(
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));

        return ResponseEntity.ok(health);
    }

    private Map<String, Object> checkDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(1)) {
                return Map.of("status", "UP", "details", "Database connection is healthy");
            }
        } catch (Exception e) {
            return Map.of("status", "DOWN", "details", e.getMessage());
        }
        return Map.of("status", "DOWN", "details", "Database connection failed");
    }

    private Map<String, Object> checkRedis() {
        try (RedisConnection connection = redisConnectionFactory.getConnection()) {
            connection.ping();
            return Map.of("status", "UP", "details", "Redis connection is healthy");
        } catch (Exception e) {
            return Map.of("status", "DOWN", "details", e.getMessage());
        }
    }
}
