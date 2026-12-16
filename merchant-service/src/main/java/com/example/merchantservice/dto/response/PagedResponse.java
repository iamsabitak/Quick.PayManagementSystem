package com.example.merchantservice.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record PagedResponse<T>(List<T> content, Metadata metadata) {
    public static <T> PagedResponse<T> from(Page<T> page) {
        Metadata metadata = new Metadata(page.getNumber() + 1, page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast(), page.isEmpty());
        return new PagedResponse<>(page.getContent(), metadata);
    }

    public record Metadata(int page, int size, long totalElements, int totalPages,
                           boolean first, boolean last, boolean empty) {
    }
}