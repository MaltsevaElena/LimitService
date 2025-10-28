package org.olive.limitservice.service;

import java.math.BigDecimal;

/**
 * LimitService.
 *
 * @author Elena Maltseva
 */
public interface LimitService {

    String getLimit(Long userId, BigDecimal amount);

    boolean confirmLimit(Long reservationId, BigDecimal amount);

    void resetAllLimits();
}
