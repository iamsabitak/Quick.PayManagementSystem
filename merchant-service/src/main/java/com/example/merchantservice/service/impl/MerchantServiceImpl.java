package com.example.merchantservice.service.impl;

import com.example.merchantservice.dto.request.MerchantRequest;
import com.example.merchantservice.dto.request.ListRequest;
import com.example.merchantservice.dto.request.MerchantUpdateRequest;
import com.example.merchantservice.dto.response.MerchantResponse;
import com.example.merchantservice.dto.response.PagedResponse;
import com.example.merchantservice.entity.Merchant;
import com.example.merchantservice.exception.DuplicateEmailException;
import com.example.merchantservice.exception.ResourceNotFoundException;
import com.example.merchantservice.repository.MerchantRepository;
import com.example.merchantservice.service.MerchantService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class MerchantServiceImpl implements MerchantService {
    private final MerchantRepository merchantRepository;

    public MerchantServiceImpl(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    @Override
    @Transactional
    public MerchantResponse create(MerchantRequest request) {
        if (merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        return toResponse(merchantRepository.save(new Merchant(request.name(), request.email(), request.phone(), request.address())));
    }

    @Override
    public PagedResponse<MerchantResponse> findAll(ListRequest request) {
        LocalDateTime fromDate = request.fromDate() == null ? null : request.fromDate().atStartOfDay();
        LocalDateTime toDateExclusive = request.toDate() == null || request.toDate().equals(LocalDate.MAX)
                ? null : request.toDate().plusDays(1).atStartOfDay();
        Page<MerchantResponse> result = merchantRepository.findPageByCreatedAtRange(fromDate, toDateExclusive,
                PageRequest.of(request.page() - 1, request.size())).map(this::toResponse);
        return PagedResponse.from(result);
    }

    @Override
    public MerchantResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public MerchantResponse update(Long id, MerchantUpdateRequest request) {
        if (merchantRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateEmailException(request.email());
        }
        Merchant merchant = findEntity(id);
        merchant.update(request.name(), request.email(), request.phone(), request.address());
        return toResponse(merchant);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        merchantRepository.delete(findEntity(id));
    }

    private Merchant findEntity(Long id) {
        return merchantRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
    }

    private MerchantResponse toResponse(Merchant merchant) {
        return new MerchantResponse(merchant.getId(), merchant.getName(), merchant.getEmail(), merchant.getPhone(),
                merchant.getAddress(), merchant.getCreatedAt() == null ? null : merchant.getCreatedAt().toLocalDate());
    }
}
