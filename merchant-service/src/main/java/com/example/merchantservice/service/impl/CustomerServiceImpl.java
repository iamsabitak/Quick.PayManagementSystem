package com.example.merchantservice.service.impl;

import com.example.merchantservice.dto.request.CustomerRequest;
import com.example.merchantservice.dto.request.CustomerUpdateRequest;
import com.example.merchantservice.dto.request.ListRequest;
import com.example.merchantservice.dto.response.CustomerResponse;
import com.example.merchantservice.dto.response.PagedResponse;
import com.example.merchantservice.entity.Customer;
import com.example.merchantservice.exception.DuplicateEmailException;
import com.example.merchantservice.exception.ResourceNotFoundException;
import com.example.merchantservice.repository.CustomerRepository;
import com.example.merchantservice.service.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException("customer", request.email());
        }
        Customer customer = new Customer(request.name(), request.email(), request.phone(), request.address());
        return toResponse(customerRepository.save(customer));
    }

    @Override
    public PagedResponse<CustomerResponse> findAll(ListRequest request) {
        LocalDateTime fromDate = request.fromDate() == null ? null : request.fromDate().atStartOfDay();
        LocalDateTime toDateExclusive = request.toDate() == null || request.toDate().equals(LocalDate.MAX)
                ? null : request.toDate().plusDays(1).atStartOfDay();
        Page<CustomerResponse> result = customerRepository.findPageByCreatedAtRange(fromDate, toDateExclusive,
                PageRequest.of(request.page() - 1, request.size())).map(this::toResponse);
        return PagedResponse.from(result);
    }

    @Override
    public CustomerResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerUpdateRequest request) {
        if (customerRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateEmailException("customer", request.email());
        }
        Customer customer = findEntity(id);
        customer.update(request.name(), request.email(), request.phone(), request.address());
        return toResponse(customer);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        customerRepository.delete(findEntity(id));
    }

    private Customer findEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone(),
                customer.getAddress(), customer.getCreatedAt() == null ? null : customer.getCreatedAt().toLocalDate(),
                customer.getUpdatedAt() == null ? null : customer.getUpdatedAt().toLocalDate());
    }
}