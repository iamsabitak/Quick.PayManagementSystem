package com.example.merchantservice.controller;

import com.example.merchantservice.dto.request.ListRequest;
import com.example.merchantservice.dto.request.MerchantRequest;
import com.example.merchantservice.dto.request.MerchantUpdateRequest;
import com.example.merchantservice.dto.response.ApiResponse;
import com.example.merchantservice.dto.response.MerchantResponse;
import com.example.merchantservice.dto.response.PagedResponse;
import com.example.merchantservice.service.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {
    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MerchantResponse>> create(@Valid @RequestBody MerchantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Merchant created", merchantService.create(request)));
    }

    @PostMapping("/list")
    public ApiResponse<PagedResponse<MerchantResponse>> findAll(@Valid @RequestBody ListRequest request) {
        return ApiResponse.success("Merchants retrieved", merchantService.findAll(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<MerchantResponse> findById(@PathVariable Long id) {
        return ApiResponse.success("Merchant retrieved", merchantService.findById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<MerchantResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody MerchantUpdateRequest request) {
        return ApiResponse.success("Merchant updated", merchantService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        merchantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
