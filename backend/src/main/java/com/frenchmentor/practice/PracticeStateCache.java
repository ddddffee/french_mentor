package com.frenchmentor.practice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PracticeStateCache {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public PracticeStateCache(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void cache(PracticeSession session) {
        try {
            String value = objectMapper.writeValueAsString(Map.of(
                    "practiceSessionId", session.getId(),
                    "state", session.getState().name(),
                    "scenarioCode", session.getScenarioCode(),
                    "currentStep", session.getCurrentStep(),
                    "attemptCount", session.getAttemptCount()
            ));
            redisTemplate.opsForValue().set("practice:" + session.getId() + ":state", value);
        } catch (Exception ignored) {
            // PostgreSQL remains the source of truth when Redis is unavailable.
        }
    }
}
