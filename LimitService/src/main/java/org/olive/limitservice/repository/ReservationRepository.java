package org.olive.limitservice.repository;

import org.olive.limitservice.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ReservationRepository.
 *
 * @author Elena Maltseva
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserId(Long userId);

    List<Reservation> findByUserIdAndAmount(Long userId, BigDecimal amount);

    void deleteReservationById(Long id);
}
