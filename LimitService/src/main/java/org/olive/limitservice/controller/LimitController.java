package org.olive.limitservice.controller;

import lombok.RequiredArgsConstructor;
import org.olive.limitservice.service.LimitService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * LimitController.
 *
 * @author Elena Maltseva
 */
@RestController
@RequestMapping("/v1/limits")
@RequiredArgsConstructor
public class LimitController {

    private final LimitService limitService;

    @GetMapping(value = "/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getLimit(@PathVariable Long userId, @RequestParam BigDecimal amount) {
        return limitService.getLimit(userId, amount);
    }

    @PostMapping(value = "/confirm/{reservationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public boolean confirmLimit(@PathVariable Long reservationId, @RequestParam BigDecimal amount) {
       return limitService.confirmLimit(reservationId, amount);
    }

    @PostMapping("/resetAllLimits")
    public void resetAllLimits() {
        limitService.resetAllLimits();
    }

}
