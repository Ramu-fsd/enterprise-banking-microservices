package com.ram.fintech.platform.account;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface AccountRepository extends JpaRepository<AccountEntity,Long> {
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select a from AccountEntity a where a.id=:id")
 Optional<AccountEntity> findByIdForUpdate(@Param("id") Long id);
}
