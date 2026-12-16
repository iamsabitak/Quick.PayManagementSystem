package com.example.merchantservice.service;

import com.example.merchantservice.dto.request.ListRequest;
import com.example.merchantservice.dto.request.MerchantRequest;
import com.example.merchantservice.dto.request.MerchantUpdateRequest;
import com.example.merchantservice.dto.response.MerchantResponse;
import com.example.merchantservice.dto.response.PagedResponse;

public interface MerchantService {
    MerchantResponse create(MerchantRequest request);
    PagedResponse<MerchantResponse> findAll(ListRequest request);
    MerchantResponse findById(Long id);
    MerchantResponse update(Long id, MerchantUpdateRequest request);
    void delete(Long id);
}
