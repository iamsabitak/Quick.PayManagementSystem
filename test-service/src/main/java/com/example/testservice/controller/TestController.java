package com.example.testservice.controller;

import com.example.testservice.dto.request.TestRequest;
import com.example.testservice.dto.response.ApiResponse;
import com.example.testservice.dto.response.TestResponse;
import com.example.testservice.service.TestService;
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

import java.util.List;

@RestController
@RequestMapping("/api/tests")
public class TestController {

    private final TestService testService;

    public TestController(TestService testService) {
        this.testService = testService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TestResponse>> create(@Valid @RequestBody TestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Test created", testService.create(request)));
    }

    @GetMapping
    public ApiResponse<List<TestResponse>> findAll() {
        return ApiResponse.success("Tests retrieved", testService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<TestResponse> findById(@PathVariable Long id) {
        return ApiResponse.success("Test retrieved", testService.findById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<TestResponse> update(@PathVariable Long id, @Valid @RequestBody TestRequest request) {
        return ApiResponse.success("Test updated", testService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        testService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
