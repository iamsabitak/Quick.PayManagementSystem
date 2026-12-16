package com.example.merchantservice.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record ListRequest(
        @NotNull(message = "page is required") @Positive(message = "page must be 1 or greater") Integer page,
        @NotNull(message = "size is required") @Positive(message = "size must be greater than zero") Integer size,
        LocalDate fromDate,
        LocalDate toDate
) {
    @AssertTrue(message = "fromDate must be on or before toDate")
    public boolean isDateRangeValid() {
        return fromDate == null || toDate == null || !fromDate.isAfter(toDate);
    }
}