package com.example.merchantservice.controller;

import com.example.merchantservice.dto.response.CustomerResponse;
import com.example.merchantservice.dto.response.PagedResponse;
import com.example.merchantservice.exception.GlobalExceptionHandler;
import com.example.merchantservice.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@Import(GlobalExceptionHandler.class)
class CustomerControllerTest {
    private static final CustomerResponse CUSTOMER = new CustomerResponse(1L, "Alex Example", "alex@example.com",
            "555-0100", "1 Main Street", LocalDate.parse("2026-01-01"), LocalDate.parse("2026-01-01"));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void createReturnsCreatedCustomer() throws Exception {
        when(customerService.create(any())).thenReturn(CUSTOMER);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alex Example","email":"alex@example.com","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Alex Example"))
                .andExpect(jsonPath("$.data.createdAt").value("2026-01-01"))
                .andExpect(jsonPath("$.data.updatedAt").value("2026-01-01"));
    }

    @Test
    void createRejectsIdInRequestBody() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":99,"name":"Alex Example","email":"alex@example.com","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("id: id must not be provided when creating a customer"));

        verify(customerService, never()).create(any());
    }

    @Test
    void createRejectsTimestampFieldsInRequestBody() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alex Example","email":"alex@example.com","createdAt":"2026-12-15T16:43:25.187299"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported field: createdAt"));

        verify(customerService, never()).create(any());
    }

    @Test
    void findAllReturnsCustomers() throws Exception {
        when(customerService.findAll(any())).thenReturn(new PagedResponse<>(List.of(CUSTOMER),
                new PagedResponse.Metadata(1, 10, 1, 1, true, true, false)));

        mockMvc.perform(post("/api/customers/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":1,"size":10}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].email").value("alex@example.com"))
                .andExpect(jsonPath("$.data.metadata.page").value(1))
                .andExpect(jsonPath("$.data.metadata.size").value(10))
                .andExpect(jsonPath("$.data.metadata.totalElements").value(1))
                .andExpect(jsonPath("$.data.metadata.totalPages").value(1))
                .andExpect(jsonPath("$.data.metadata.first").value(true))
                .andExpect(jsonPath("$.data.metadata.last").value(true))
                .andExpect(jsonPath("$.data.metadata.empty").value(false));
    }

    @Test
    void findAllRejectsMissingPagination() throws Exception {
        mockMvc.perform(post("/api/customers/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"size":10}
                                """))
                .andExpect(status().isBadRequest());

        verify(customerService, never()).findAll(any());
    }

    @Test
    void findAllRejectsPageZero() throws Exception {
        mockMvc.perform(post("/api/customers/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":0,"size":10}
                                """))
                .andExpect(status().isBadRequest());

        verify(customerService, never()).findAll(any());
    }

    @Test
    void findAllRejectsReversedDateRange() throws Exception {
        mockMvc.perform(post("/api/customers/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":1,"size":10,"fromDate":"2026-12-31","toDate":"2026-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("dateRangeValid: fromDate must be on or before toDate"));

        verify(customerService, never()).findAll(any());
    }

    @Test
    void formerGetListRouteIsNoLongerAvailable() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void findByIdReturnsCustomer() throws Exception {
        when(customerService.findById(1L)).thenReturn(CUSTOMER);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void updateReturnsUpdatedCustomer() throws Exception {
        when(customerService.update(org.mockito.ArgumentMatchers.eq(1L), any())).thenReturn(CUSTOMER);

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alex Example","email":"alex@example.com","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Customer updated"))
                .andExpect(jsonPath("$.data.createdAt").value("2026-01-01"))
                .andExpect(jsonPath("$.data.updatedAt").value("2026-01-01"));
    }

    @Test
    void updateRejectsIdInRequestBody() throws Exception {
        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"name":"Alex Example","email":"alex@example.com","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported field: id"));

        verify(customerService, never()).update(org.mockito.ArgumentMatchers.eq(1L), any());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());

        verify(customerService).delete(1L);
    }

    @Test
    void createRejectsInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" ","email":"not-an-email","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(false));

        verify(customerService, never()).create(any());
    }
}