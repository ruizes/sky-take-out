package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlindBoxDrawResultVO implements Serializable {

    private Long orderId;

    private String orderNumber;

    private BigDecimal amount;

    private BlindBoxPrizeVO prize;
}
