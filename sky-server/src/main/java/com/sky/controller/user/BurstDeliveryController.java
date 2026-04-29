package com.sky.controller.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sky.constant.StatusConstant;
import com.sky.dto.BurstDeliverySubmitDTO;
import com.sky.entity.BurstDelivery;
import com.sky.result.Result;
import com.sky.service.BurstDeliveryService;
import com.sky.vo.BurstDeliveryVO;
import com.sky.vo.OrderSubmitVO;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/user/burstDelivery")
@Slf4j
public class BurstDeliveryController {

    @Autowired
    private BurstDeliveryService burstDeliveryService;

    @GetMapping("/list")
    public Result<List<BurstDelivery>> list() {
        log.info("获取爆裂送活动列表");
        BurstDelivery burstDelivery = BurstDelivery.builder()
                .status(StatusConstant.ENABLE)
                .build();
        List<BurstDelivery> list = burstDeliveryService.list(burstDelivery);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<BurstDeliveryVO> getById(@PathVariable Long id) {
        log.info("获取爆裂送活动详情：id={}", id);
        BurstDeliveryVO burstDeliveryVO = burstDeliveryService.getById(id);
        return Result.success(burstDeliveryVO);
    }

    @PostMapping("/submit")
    public Result<OrderSubmitVO> submit(@RequestBody BurstDeliverySubmitDTO burstDeliverySubmitDTO) {
        log.info("提交爆裂送订单：{}", burstDeliverySubmitDTO);
        OrderSubmitVO orderSubmitVO = burstDeliveryService.submitOrder(burstDeliverySubmitDTO);
        return Result.success(orderSubmitVO);
    }
}
