package com.example.testservice.service.impl;

import com.example.testservice.dto.request.TestRequest;
import com.example.testservice.dto.response.TestResponse;
import com.example.testservice.entity.Test;
import com.example.testservice.exception.ResourceNotFoundException;
import com.example.testservice.repository.TestRepository;
import com.example.testservice.service.TestService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TestServiceImpl implements TestService {

    private final TestRepository testRepository;

    public TestServiceImpl(TestRepository testRepository) {
        this.testRepository = testRepository;
    }

    @Override
    @Transactional
    public TestResponse create(TestRequest request) {
        Test savedTest = testRepository.save(new Test(request.name(), request.description()));
        return toResponse(savedTest);
    }

    @Override
    public List<TestResponse> findAll() {
        return testRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public TestResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public TestResponse update(Long id, TestRequest request) {
        Test test = findEntity(id);
        test.update(request.name(), request.description());
        return toResponse(test);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        testRepository.delete(findEntity(id));
    }

    private Test findEntity(Long id) {
        return testRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
    }

    private TestResponse toResponse(Test test) {
        return new TestResponse(test.getId(), test.getName(), test.getDescription(), test.getCreatedAt());
    }
}
