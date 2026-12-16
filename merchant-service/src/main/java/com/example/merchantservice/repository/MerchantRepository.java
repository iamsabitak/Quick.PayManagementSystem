package com.example.merchantservice.repository;

import com.example.merchantservice.entity.Merchant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("select merchant from Merchant merchant " +
            "where (:fromDate is null or merchant.createdAt >= :fromDate) " +
            "and (:toDateExclusive is null or merchant.createdAt < :toDateExclusive)")
    Page<Merchant> findPageByCreatedAtRange(@Param("fromDate") LocalDateTime fromDate,
                                            @Param("toDateExclusive") LocalDateTime toDateExclusive,
                                            Pageable pageable);
}
