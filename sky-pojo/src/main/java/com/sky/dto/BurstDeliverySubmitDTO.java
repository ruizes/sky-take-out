package com.sky.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class BurstDeliverySubmitDTO implements Serializable {

    private Long burstDeliveryId;

    private Integer deliveryType;

    private Long addressBookId;

    private String remark;

    private Integer tablewareNumber;

    private Integer tablewareStatus;

    private Integer packAmount;

    private BigDecimal amount;
}
