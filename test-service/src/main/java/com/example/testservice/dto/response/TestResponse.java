package com.example.testservice.dto.response;

import java.time.LocalDateTime;

public record TestResponse(Long id, String name, String description, LocalDateTime createdAt) {
}
