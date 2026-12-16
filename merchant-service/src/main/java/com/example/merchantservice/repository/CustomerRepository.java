package com.example.merchantservice.repository;

import com.example.merchantservice.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("select customer from Customer customer " +
            "where (:fromDate is null or customer.createdAt >= :fromDate) " +
            "and (:toDateExclusive is null or customer.createdAt < :toDateExclusive)")
    Page<Customer> findPageByCreatedAtRange(@Param("fromDate") LocalDateTime fromDate,
                                            @Param("toDateExclusive") LocalDateTime toDateExclusive,
                                            Pageable pageable);
}