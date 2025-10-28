package org.olive.limitservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

/**
 * Limit.
 *
 * @author Elena Maltseva
 */
@Entity
@Table(name = "limits")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Limit {

    @Id
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "limit_value", nullable = false)
    private BigDecimal limitValue;

}
