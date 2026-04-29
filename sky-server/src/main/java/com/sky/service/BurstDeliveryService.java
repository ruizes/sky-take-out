package com.sky.service;

import java.util.List;

import com.sky.dto.BurstDeliverySubmitDTO;
import com.sky.entity.BurstDelivery;
import com.sky.vo.BurstDeliveryVO;
import com.sky.vo.OrderSubmitVO;

public interface BurstDeliveryService {

    List<BurstDelivery> list(BurstDelivery burstDelivery);

    BurstDeliveryVO getById(Long id);

    OrderSubmitVO submitOrder(BurstDeliverySubmitDTO burstDeliverySubmitDTO);
}
