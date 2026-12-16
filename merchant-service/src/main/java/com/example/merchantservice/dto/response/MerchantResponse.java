package com.example.merchantservice.dto.response;

import java.time.LocalDate;

public record MerchantResponse(Long id, String name, String email, String phone, String address,
                               LocalDate createdAt) {
}
