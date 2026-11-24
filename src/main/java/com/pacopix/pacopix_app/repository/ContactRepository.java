package com.pacopix.pacopix_app.repository;

import com.pacopix.pacopix_app.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    List<Contact> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    boolean existsByAccountIdAndNameIgnoreCase(Long accountId, String name);

    boolean existsByAccountIdAndPixKeyValue(Long accountId, String pixKeyValue);

    Optional<Contact> findByIdAndAccountId(Long id, Long accountId);
}