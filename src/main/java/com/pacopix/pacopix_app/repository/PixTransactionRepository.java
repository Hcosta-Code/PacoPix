package com.pacopix.pacopix_app.repository;

import com.pacopix.pacopix_app.entity.PixTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PixTransactionRepository extends JpaRepository<PixTransaction,Long> {

}
