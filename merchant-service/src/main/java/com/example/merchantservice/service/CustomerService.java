package com.example.merchantservice.service;

import com.example.merchantservice.dto.request.CustomerRequest;
import com.example.merchantservice.dto.request.CustomerUpdateRequest;
import com.example.merchantservice.dto.request.ListRequest;
import com.example.merchantservice.dto.response.CustomerResponse;
import com.example.merchantservice.dto.response.PagedResponse;

public interface CustomerService {
    CustomerResponse create(CustomerRequest request);
    PagedResponse<CustomerResponse> findAll(ListRequest request);
    CustomerResponse findById(Long id);
    CustomerResponse update(Long id, CustomerUpdateRequest request);
    void delete(Long id);
}