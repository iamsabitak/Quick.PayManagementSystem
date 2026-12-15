package com.example.merchantservice.service;

import com.example.merchantservice.dto.request.MerchantRequest;
import com.example.merchantservice.dto.response.MerchantResponse;

import java.util.List;

public interface MerchantService {
    MerchantResponse create(MerchantRequest request);
    List<MerchantResponse> findAll();
    MerchantResponse findById(Long id);
    MerchantResponse update(Long id, MerchantRequest request);
    void delete(Long id);
}
