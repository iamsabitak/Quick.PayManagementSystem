package com.example.testservice.service;

import com.example.testservice.dto.request.TestRequest;
import com.example.testservice.dto.response.TestResponse;

import java.util.List;

public interface TestService {
    TestResponse create(TestRequest request);
    List<TestResponse> findAll();
    TestResponse findById(Long id);
    TestResponse update(Long id, TestRequest request);
    void delete(Long id);
}
