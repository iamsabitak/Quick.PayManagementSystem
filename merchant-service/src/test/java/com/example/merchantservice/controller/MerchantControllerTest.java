package com.example.merchantservice.controller;

import com.example.merchantservice.dto.response.MerchantResponse;
import com.example.merchantservice.dto.response.PagedResponse;
import com.example.merchantservice.exception.GlobalExceptionHandler;
import com.example.merchantservice.service.MerchantService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MerchantController.class)
@Import(GlobalExceptionHandler.class)
class MerchantControllerTest {
    private static final MerchantResponse MERCHANT = new MerchantResponse(1L, "Example Merchant",
            "merchant@example.com", "555-0100", "1 Main Street", LocalDate.parse("2026-01-01"));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MerchantService merchantService;

    @Test
    void createReturnsMerchantDateAsIsoDate() throws Exception {
        when(merchantService.create(any())).thenReturn(MERCHANT);

        mockMvc.perform(post("/api/merchants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Example Merchant","email":"merchant@example.com","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.createdAt").value("2026-01-01"));
    }

    @Test
    void createRejectsIdInRequestBody() throws Exception {
        mockMvc.perform(post("/api/merchants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":99,"name":"Example Merchant","email":"merchant@example.com","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("id: id must not be provided when creating a merchant"));

        verify(merchantService, never()).create(any());
    }

    @Test
    void createRejectsTimestampFieldsInRequestBody() throws Exception {
        mockMvc.perform(post("/api/merchants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Example Merchant","email":"merchant@example.com","createdAt":"2026-12-15T16:43:25.187299"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported field: createdAt"));

        verify(merchantService, never()).create(any());
    }

    @Test
    void updateReturnsMerchantDateAsIsoDate() throws Exception {
        when(merchantService.update(org.mockito.ArgumentMatchers.eq(1L), any())).thenReturn(MERCHANT);

        mockMvc.perform(put("/api/merchants/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Example Merchant","email":"merchant@example.com","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createdAt").value("2026-01-01"));
    }

    @Test
    void updateRejectsIdInRequestBody() throws Exception {
        mockMvc.perform(put("/api/merchants/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"name":"Example Merchant","email":"merchant@example.com","phone":"555-0100","address":"1 Main Street"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported field: id"));

        verify(merchantService, never()).update(org.mockito.ArgumentMatchers.eq(1L), any());
    }

    @Test
    void findAllReturnsPagedMerchantsForDateRange() throws Exception {
        when(merchantService.findAll(any())).thenReturn(new PagedResponse<>(List.of(MERCHANT),
                new PagedResponse.Metadata(1, 2, 5, 3, false, false, false)));

        mockMvc.perform(post("/api/merchants/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":1,"size":2,"fromDate":"2026-01-01","toDate":"2026-12-31"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].email").value("merchant@example.com"))
                .andExpect(jsonPath("$.data.metadata.page").value(1))
                .andExpect(jsonPath("$.data.metadata.size").value(2))
                .andExpect(jsonPath("$.data.metadata.totalElements").value(5))
                .andExpect(jsonPath("$.data.metadata.totalPages").value(3))
                .andExpect(jsonPath("$.data.metadata.first").value(false))
                .andExpect(jsonPath("$.data.metadata.last").value(false))
                .andExpect(jsonPath("$.data.metadata.empty").value(false));
    }

    @Test
    void findAllRejectsMissingPagination() throws Exception {
        mockMvc.perform(post("/api/merchants/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":1}
                                """))
                .andExpect(status().isBadRequest());

        verify(merchantService, never()).findAll(any());
    }

    @Test
    void findAllIdentifiesInvalidDateField() throws Exception {
        mockMvc.perform(post("/api/merchants/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":1,"size":10,"fromDate":"not-a-date"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for field 'fromDate'"));

        verify(merchantService, never()).findAll(any());
    }

    @Test
    void formerGetListRouteIsNoLongerAvailable() throws Exception {
        mockMvc.perform(get("/api/merchants"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void findAllRejectsInvalidPaginationAndReversedDateRange() throws Exception {
        mockMvc.perform(post("/api/merchants/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":-1,"size":0,"fromDate":"2026-12-31","toDate":"2026-01-01"}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/merchants/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":0,"size":10}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/merchants/list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"page":1,"size":10,"fromDate":"2026-12-31","toDate":"2026-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("dateRangeValid: fromDate must be on or before toDate"));

        verify(merchantService, never()).findAll(any());
    }
}