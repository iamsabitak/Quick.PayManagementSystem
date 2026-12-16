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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Test
    void createSavesAndReturnsCustomerDetails() {
        CustomerRequest request = request("Alex Example", "alex@example.com");
        when(customerRepository.existsByEmail(request.email())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response = customerService.create(request);

        assertThat(response.name()).isEqualTo("Alex Example");
        assertThat(response.email()).isEqualTo("alex@example.com");
        assertThat(response.phone()).isEqualTo("555-0100");
        assertThat(response.address()).isEqualTo("1 Main Street");
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createRejectsDuplicateEmail() {
        CustomerRequest request = request("Alex Example", "alex@example.com");
        when(customerRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> customerService.create(request))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessage("A customer with email alex@example.com already exists");
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void findAllReturnsMappedCustomerDetails() {
        Customer customer = new Customer("Alex Example", "alex@example.com", "555-0100", "1 Main Street");
        when(customerRepository.findPageByCreatedAtRange(isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(customer), PageRequest.of(0, 1), 2));

        PagedResponse<CustomerResponse> response = customerService.findAll(new ListRequest(1, 1, null, null));

        assertThat(response.content()).hasSize(1);
        assertThat(response.content().get(0).name()).isEqualTo("Alex Example");
        assertThat(response.content().get(0).email()).isEqualTo("alex@example.com");
        assertThat(response.metadata().page()).isEqualTo(1);
        assertThat(response.metadata().size()).isEqualTo(1);
        assertThat(response.metadata().totalElements()).isEqualTo(2);
        assertThat(response.metadata().totalPages()).isEqualTo(2);
        assertThat(response.metadata().first()).isTrue();
        assertThat(response.metadata().last()).isFalse();
        assertThat(response.metadata().empty()).isFalse();
        verify(customerRepository).findPageByCreatedAtRange(null, null, PageRequest.of(0, 1));
    }

    @Test
    void findAllAppliesInclusiveDateRangeAndPageAtRepository() {
        LocalDate fromDate = LocalDate.parse("2026-01-01");
        LocalDate toDate = LocalDate.parse("2026-12-31");
        Customer customer = new Customer("Alex Example", "alex@example.com", "555-0100", "1 Main Street");
        when(customerRepository.findPageByCreatedAtRange(eq(fromDate.atStartOfDay()),
                eq(toDate.plusDays(1).atStartOfDay()), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(customer), PageRequest.of(1, 2), 5));

        PagedResponse<CustomerResponse> response = customerService.findAll(new ListRequest(2, 2, fromDate, toDate));

        assertThat(response.metadata().page()).isEqualTo(2);
        assertThat(response.metadata().totalElements()).isEqualTo(5);
        assertThat(response.metadata().totalPages()).isEqualTo(3);
        assertThat(response.metadata().first()).isFalse();
        verify(customerRepository).findPageByCreatedAtRange(fromDate.atStartOfDay(),
                toDate.plusDays(1).atStartOfDay(), PageRequest.of(1, 2));
    }

    @Test
    void findAllSupportsEachOptionalDateFilterIndependently() {
        LocalDate fromDate = LocalDate.parse("2026-01-01");
        LocalDate toDate = LocalDate.parse("2026-12-31");
        when(customerRepository.findPageByCreatedAtRange(eq(fromDate.atStartOfDay()), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(customerRepository.findPageByCreatedAtRange(isNull(), eq(toDate.plusDays(1).atStartOfDay()),
                any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        customerService.findAll(new ListRequest(1, 10, fromDate, null));
        customerService.findAll(new ListRequest(1, 10, null, toDate));

        verify(customerRepository, times(1)).findPageByCreatedAtRange(fromDate.atStartOfDay(), null,
                PageRequest.of(0, 10));
        verify(customerRepository, times(1)).findPageByCreatedAtRange(null, toDate.plusDays(1).atStartOfDay(),
                PageRequest.of(0, 10));
    }

    @Test
    void findByIdReturnsCustomerWhenPresent() {
        when(customerRepository.findById(7L)).thenReturn(Optional.of(
                new Customer("Alex Example", "alex@example.com", "555-0100", "1 Main Street")));

        CustomerResponse response = customerService.findById(7L);

        assertThat(response.name()).isEqualTo("Alex Example");
    }

    @Test
    void findByIdThrowsWhenCustomerDoesNotExist() {
        when(customerRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById(7L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer with id 7 was not found");
    }

    @Test
    void updateChangesCustomerDetails() {
        Customer customer = new Customer("Alex Example", "alex@example.com", "555-0100", "1 Main Street");
        CustomerUpdateRequest request = updateRequest("Alex Updated", "updated@example.com");
        when(customerRepository.existsByEmailAndIdNot(request.email(), 7L)).thenReturn(false);
        when(customerRepository.findById(7L)).thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.update(7L, request);

        assertThat(response.name()).isEqualTo("Alex Updated");
        assertThat(response.email()).isEqualTo("updated@example.com");
        assertThat(response.updatedAt()).isNotNull();
    }


    @Test
    void deleteRemovesExistingCustomer() {
        Customer customer = new Customer("Alex Example", "alex@example.com", "555-0100", "1 Main Street");
        when(customerRepository.findById(7L)).thenReturn(Optional.of(customer));

        customerService.delete(7L);

        verify(customerRepository).delete(customer);
    }

    private CustomerRequest request(String name, String email) {
        return new CustomerRequest(null, name, email, "555-0100", "1 Main Street");
    }

    private CustomerUpdateRequest updateRequest(String name, String email) {
        return new CustomerUpdateRequest(name, email, "555-0100", "1 Main Street");
    }
}