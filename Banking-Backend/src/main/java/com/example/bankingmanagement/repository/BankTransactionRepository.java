
package com.example.bankingmanagement.repository;

import com.example.bankingmanagement.entity.BankTransaction;
import com.example.bankingmanagement.entity.enums.TransactionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    Optional<BankTransaction> findByReferenceNumber(String referenceNumber);

    @Query(
            value = "SELECT t FROM BankTransaction t " +
                    "LEFT JOIN t.fromAccount fa " +
                    "LEFT JOIN t.toAccount ta " +
                    "WHERE (fa.user.id = :userId OR ta.user.id = :userId) " +
                    "AND (:type IS NULL OR t.type = :type) " +
                    "AND (:fromDate IS NULL OR t.createdAt >= :fromDate) " +
                    "AND (:toDate IS NULL OR t.createdAt <= :toDate) " +
                    "ORDER BY t.createdAt DESC",

            countQuery = "SELECT COUNT(t) FROM BankTransaction t " +
                    "LEFT JOIN t.fromAccount fa " +
                    "LEFT JOIN t.toAccount ta " +
                    "WHERE (fa.user.id = :userId OR ta.user.id = :userId) " +
                    "AND (:type IS NULL OR t.type = :type) " +
                    "AND (:fromDate IS NULL OR t.createdAt >= :fromDate) " +
                    "AND (:toDate IS NULL OR t.createdAt <= :toDate)"
    )
    Page<BankTransaction> findForUser(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            Pageable pageable
    );

    Page<BankTransaction> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
