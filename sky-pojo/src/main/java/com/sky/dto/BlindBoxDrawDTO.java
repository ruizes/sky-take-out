package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class BlindBoxDrawDTO implements Serializable {

    private Long blindBoxId;

    private Integer deliveryType;

    private Long addressBookId;

    private String remark;
}
