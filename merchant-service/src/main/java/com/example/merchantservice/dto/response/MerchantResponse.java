package com.example.merchantservice.dto.response;

import java.time.LocalDateTime;

public record MerchantResponse(Long id, String name, String email, String phone, String address,
                               LocalDateTime createdAt) {
}
