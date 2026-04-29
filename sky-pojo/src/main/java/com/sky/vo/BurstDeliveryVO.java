package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BurstDeliveryVO implements Serializable {

    private Long id;

    private Long setmealId;

    private String name;

    private String description;

    private String image;

    private BigDecimal originalPrice;

    private BigDecimal activityPrice;

    private Integer status;

    private Integer stock;

    private Integer soldCount;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private List<DishItemVO> dishItemVOList;
}
