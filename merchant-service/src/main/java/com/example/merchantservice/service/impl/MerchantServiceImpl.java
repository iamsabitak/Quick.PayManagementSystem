package com.example.merchantservice.service.impl;

import com.example.merchantservice.dto.request.MerchantRequest;
import com.example.merchantservice.dto.response.MerchantResponse;
import com.example.merchantservice.entity.Merchant;
import com.example.merchantservice.exception.DuplicateEmailException;
import com.example.merchantservice.exception.ResourceNotFoundException;
import com.example.merchantservice.repository.MerchantRepository;
import com.example.merchantservice.service.MerchantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    public List<MerchantResponse> findAll() {
        return merchantRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public MerchantResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public MerchantResponse update(Long id, MerchantRequest request) {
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
                merchant.getAddress(), merchant.getCreatedAt());
    }
}
