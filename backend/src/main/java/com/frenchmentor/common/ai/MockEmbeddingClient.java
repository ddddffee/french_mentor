package com.frenchmentor.common.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(name = "frenchmentor.ai.embedding.provider", havingValue = "mock", matchIfMissing = true)
public class MockEmbeddingClient implements EmbeddingClient {
    private final int dimensions;

    public MockEmbeddingClient(@Value("${frenchmentor.ai.embedding.dimensions:1024}") int dimensions) {
        this.dimensions = dimensions;
    }

    @Override
    public EmbeddingResponse embed(String input) {
        double[] vector = new double[dimensions];
        for (String token : normalize(input).split("\\s+")) {
            if (token.isBlank()) {
                continue;
            }
            byte[] hash = sha256(token);
            int index = Byte.toUnsignedInt(hash[0]) % dimensions;
            double weight = 1.0 + (Byte.toUnsignedInt(hash[1]) / 255.0);
            vector[index] += weight;
        }
        double norm = 0.0;
        for (double value : vector) {
            norm += value * value;
        }
        norm = Math.sqrt(norm);
        List<Double> normalized = new ArrayList<>(dimensions);
        for (double value : vector) {
            normalized.add(norm == 0.0 ? 0.0 : value / norm);
        }
        return new EmbeddingResponse("mock-hashing-" + dimensions, normalized);
    }

    private String normalize(String input) {
        return input == null ? "" : input.toLowerCase().replaceAll("[^\\p{IsAlphabetic}\\p{IsDigit}]+", " ").trim();
    }

    private byte[] sha256(String token) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
