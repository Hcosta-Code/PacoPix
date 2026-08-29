package com.pacopix.pacopix_app.repository;

import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.enums.PixKeyType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PixKeyRepository extends JpaRepository<PixKey,Long> {
    Optional<PixKey> FindByKey(String key);
    Optional<PixKey> FindByAccountIdAndType(Long accountId, PixKeyType type);

}
