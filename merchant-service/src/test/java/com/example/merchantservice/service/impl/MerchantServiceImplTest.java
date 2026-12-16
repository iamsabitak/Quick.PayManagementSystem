package com.example.merchantservice.service.impl;

import com.example.merchantservice.dto.request.ListRequest;
import com.example.merchantservice.dto.response.MerchantResponse;
import com.example.merchantservice.dto.response.PagedResponse;
import com.example.merchantservice.entity.Merchant;
import com.example.merchantservice.repository.MerchantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantServiceImplTest {
    @Mock
    private MerchantRepository merchantRepository;

    @InjectMocks
    private MerchantServiceImpl merchantService;

    @Test
    void findAllAppliesDateRangeAndReturnsDatabasePaginationMetadata() {
        LocalDate fromDate = LocalDate.parse("2026-01-01");
        LocalDate toDate = LocalDate.parse("2026-12-31");
        Merchant merchant = new Merchant("Example Merchant", "merchant@example.com", "555-0100", "1 Main Street");
        when(merchantRepository.findPageByCreatedAtRange(eq(fromDate.atStartOfDay()),
                eq(toDate.plusDays(1).atStartOfDay()), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(merchant), PageRequest.of(1, 2), 5));

        PagedResponse<MerchantResponse> response = merchantService.findAll(new ListRequest(2, 2, fromDate, toDate));

        assertThat(response.content()).hasSize(1);
        assertThat(response.content().get(0).email()).isEqualTo("merchant@example.com");
        assertThat(response.metadata().page()).isEqualTo(2);
        assertThat(response.metadata().size()).isEqualTo(2);
        assertThat(response.metadata().totalElements()).isEqualTo(5);
        assertThat(response.metadata().totalPages()).isEqualTo(3);
        assertThat(response.metadata().first()).isFalse();
        verify(merchantRepository).findPageByCreatedAtRange(fromDate.atStartOfDay(),
                toDate.plusDays(1).atStartOfDay(), PageRequest.of(1, 2));
    }

    @Test
    void findAllOmitsOptionalDateBoundsWhenNotProvided() {
        when(merchantRepository.findPageByCreatedAtRange(isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        PagedResponse<MerchantResponse> response = merchantService.findAll(new ListRequest(1, 10, null, null));

        assertThat(response.content()).isEmpty();
        assertThat(response.metadata().empty()).isTrue();
        assertThat(response.metadata().first()).isTrue();
        assertThat(response.metadata().last()).isTrue();
        assertThat(response.metadata().totalElements()).isZero();
        assertThat(response.metadata().page()).isEqualTo(1);
        verify(merchantRepository).findPageByCreatedAtRange(null, null, PageRequest.of(0, 10));
    }
}