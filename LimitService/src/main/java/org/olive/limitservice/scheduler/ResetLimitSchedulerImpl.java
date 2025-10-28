package org.olive.limitservice.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.olive.limitservice.repository.LimitRepository;
import org.olive.limitservice.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * ResetLimitSchedulerImpl.
 *
 * @author Elena Maltseva
 */
@Slf4j
@Component
public class ResetLimitSchedulerImpl implements ResetLimitScheduler{

    private final LimitRepository limitRepository;
    private final ReservationRepository reservationRepository;

    public ResetLimitSchedulerImpl(LimitRepository limitRepository, ReservationRepository reservationRepository) {
        this.limitRepository = limitRepository;
        this.reservationRepository = reservationRepository;
    }

    @Value("${limit.default}")
    private BigDecimal defaultLimit;

    @Override
    @Scheduled(cron = "${scheduler.reset-time}")
    @Transactional
    public void resetAllLimits() {
        limitRepository.resetAllLimitsToDefault(defaultLimit);
        reservationRepository.deleteAll();
        log.info("Лимиты обновлены и резервирование сумм сброшено.");
    }
}
