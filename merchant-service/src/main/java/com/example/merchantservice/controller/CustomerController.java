package com.example.merchantservice.controller;

import com.example.merchantservice.dto.request.CustomerRequest;
import com.example.merchantservice.dto.request.CustomerUpdateRequest;
import com.example.merchantservice.dto.request.ListRequest;
import com.example.merchantservice.dto.response.ApiResponse;
import com.example.merchantservice.dto.response.CustomerResponse;
import com.example.merchantservice.dto.response.PagedResponse;
import com.example.merchantservice.service.CustomerService;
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
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> create(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Customer created", customerService.create(request)));
    }

    @PostMapping("/list")
    public ApiResponse<PagedResponse<CustomerResponse>> findAll(@Valid @RequestBody ListRequest request) {
        return ApiResponse.success("Customers retrieved", customerService.findAll(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> findById(@PathVariable Long id) {
        return ApiResponse.success("Customer retrieved", customerService.findById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<CustomerResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody CustomerUpdateRequest request) {
        return ApiResponse.success("Customer updated", customerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}