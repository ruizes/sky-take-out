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
public class BlindBoxPrizeVO implements Serializable {

    private Long id;

    private Long blindBoxId;

    private Long setmealId;

    private String name;

    private String image;

    private BigDecimal price;

    private Integer probability;

    private Integer stock;

    private Integer status;

    private List<DishItemVO> dishItemVOList;
}
