package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlindBoxPrize implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long blindBoxId;

    private Long setmealId;

    private String name;

    private String image;

    private BigDecimal price;

    private Integer probability;

    private Integer stock;

    private Integer status;
}
