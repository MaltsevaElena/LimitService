package org.olive.limitservice.repository;

import org.olive.limitservice.entity.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * LimitRepository.
 *
 * @author Elena Maltseva
 */
@Repository
public interface LimitRepository extends JpaRepository<Limit, Long> {

    @Modifying
    @Transactional
    @Query("UPDATE Limit l SET l.limitValue = :defaultLimit")
    void resetAllLimitsToDefault(BigDecimal defaultLimit);
}
