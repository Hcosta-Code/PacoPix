package com.pacopix.pacopix_app.repository;

import com.pacopix.pacopix_app.entity.PixKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface PixKeyRepository extends JpaRepository<PixKey,Long> {
    @Query("SELECT p FROM PixKey p WHERE p.key = :key")
    Optional<PixKey> findByKey(@Param("key") String key);

}
