package org.olive.limitservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.olive.limitservice.entity.Limit;
import org.olive.limitservice.entity.Reservation;
import org.olive.limitservice.exception.LimitReservationException;
import org.olive.limitservice.exception.LimitReservationNotFoundException;
import org.olive.limitservice.repository.LimitRepository;
import org.olive.limitservice.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * LimitServiceImpl.
 *
 * @author Elena Maltseva
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LimitServiceImpl implements LimitService {


    private final LimitRepository limitRepository;
    private final ReservationRepository reservationRepository;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);

    @Value("${limit.default}")
    private BigDecimal defaultLimit;

    @Value("${limit.reservationTimeoutMinutes:5}")
    private Integer reservationTimeoutMinutes;

    private final static String LIMIT_RESERVED = "Лимит зарезервирован.";

    @Override
    @Transactional
    public String getLimit(Long userId, BigDecimal amount) {
        Limit limit = limitRepository.findById(userId)
                .orElseGet(() -> {
                    Limit newLimit = new Limit(userId, defaultLimit);
                    return limitRepository.save(newLimit);
                });
        BigDecimal limitValueResult;
        BigDecimal allAmountReservation = new BigDecimal(BigInteger.ZERO);
        List<Reservation> reservationList = reservationRepository.findByUserId(userId);
        if (reservationList != null && !reservationList.isEmpty()) {
            for (Reservation reservation : reservationList) {
                allAmountReservation = allAmountReservation.add(reservation.getAmount());
            }
            limitValueResult = limit.getLimitValue().subtract(allAmountReservation);
        } else {
            limitValueResult = limit.getLimitValue();
        }

        if (limitValueResult.compareTo(amount) < 0) {
            throw new LimitReservationException("Превышен лимит для пользователя: " + limit.getUserId() + " остаток лимита = " + limitValueResult);
        }

        createAndSaveReservation(userId, amount);
        scheduler.schedule(() -> resetLimits(userId, amount), reservationTimeoutMinutes, TimeUnit.MINUTES);
        return LIMIT_RESERVED;

    }

    @Override
    @Transactional
    public boolean confirmLimit(Long reservationId, BigDecimal amount) {
        Optional<Reservation> reservation = reservationRepository.findById(reservationId);
        if (reservation.isPresent()) {
            Long userId = reservation.get().getUserId();
            reservationRepository.deleteReservationById(reservationId);
            reduceLimitOnReserveAmountAndSave(userId, amount);
            log.warn("Резерв для пользователя {} на сумму {} подтвержден.", userId, amount);
            return true;
        } else {
            log.warn("Не найден резерв id = {} для подтверждения на сумму {}", reservationId, amount);
            throw new LimitReservationNotFoundException("Резерв для подтверждения не найден");
        }
    }

    @Override
    @Scheduled(cron = "${scheduler.reset-time}")
    @Transactional
    public void resetAllLimits() {
        limitRepository.findAll().forEach(limit -> {
            limit.setLimitValue(defaultLimit);
            limitRepository.save(limit);
        });
        reservationRepository.deleteAll();
        log.info("Лимиты обновлены и резервирование сумм сброшено.");
    }

    private void resetLimits(Long userId, BigDecimal amount) {
        List<Reservation> reservationList = reservationRepository.findByUserIdAndAmount(userId, amount);
        if (reservationList == null || reservationList.isEmpty()) {
            log.warn("Резерв для пользователя {} на сумму {} не найден.", userId, amount);
            throw new LimitReservationNotFoundException("Резерв для отмены не найден");
        }
        for (Reservation reservation : reservationList) {
            if (reservation.getExpirationTime().isBefore(LocalDateTime.now())) {
                log.warn("Резерв для пользователя {} на сумму {} истек. Отменяем.", userId, amount);
                reservationRepository.deleteReservationById(reservation.getId());
            }
        }
    }

    private void createAndSaveReservation(Long userId, BigDecimal amount) {
        Reservation reservation = new Reservation();
        reservation.setId(userId);
        reservation.setAmount(amount);
        reservation.setExpirationTime(LocalDateTime.now().plusMinutes(reservationTimeoutMinutes));

        reservationRepository.save(reservation);
    }

    private void reduceLimitOnReserveAmountAndSave(Long userId, BigDecimal amount) {
        Optional<Limit> limit = limitRepository.findById(userId);
        if (limit.isPresent()) {
            BigDecimal resultLimitValue = limit.get().getLimitValue().subtract(amount);
            limit.get().setLimitValue(resultLimitValue);
            limitRepository.save(limit.get());
        }
    }

}
