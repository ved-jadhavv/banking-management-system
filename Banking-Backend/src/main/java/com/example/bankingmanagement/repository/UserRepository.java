package com.example.bankingmanagement.repository;

import com.example.bankingmanagement.entity.User;
import com.example.bankingmanagement.entity.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByRole(Role role);

    @Query(value = "select distinct u from User u left join u.accounts a " +
           "where u.role = com.example.bankingmanagement.entity.enums.Role.CUSTOMER " +
           "and (:q is null or :q = '' or lower(u.fullName) like lower(concat('%', :q, '%')) " +
           "or lower(u.email) like lower(concat('%', :q, '%')) or a.accountNumber like concat('%', :q, '%'))", countQuery = "select count(distinct u.id) from User u left join u.accounts a where u.role = com.example.bankingmanagement.entity.enums.Role.CUSTOMER and (:q is null or :q = '' or lower(u.fullName) like lower(concat('%', :q, '%')) or lower(u.email) like lower(concat('%', :q, '%')) or a.accountNumber like concat('%', :q, '%'))")
    Page<User> searchCustomers(@Param("q") String query, Pageable pageable);
}
