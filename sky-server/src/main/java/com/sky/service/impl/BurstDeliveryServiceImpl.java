package com.sky.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.BurstDeliverySubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.BurstDelivery;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.Setmeal;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.BurstDeliveryMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.service.BurstDeliveryService;
import com.sky.vo.BurstDeliveryVO;
import com.sky.vo.DishItemVO;
import com.sky.vo.OrderSubmitVO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BurstDeliveryServiceImpl implements BurstDeliveryService {

    @Autowired
    private BurstDeliveryMapper burstDeliveryMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Override
    public List<BurstDelivery> list(BurstDelivery burstDelivery) {
        return burstDeliveryMapper.list(burstDelivery);
    }

    @Override
    public BurstDeliveryVO getById(Long id) {
        BurstDelivery burstDelivery = burstDeliveryMapper.getById(id);
        if (burstDelivery == null) {
            return null;
        }

        BurstDeliveryVO burstDeliveryVO = new BurstDeliveryVO();
        BeanUtils.copyProperties(burstDelivery, burstDeliveryVO);

        if (burstDelivery.getSetmealId() != null) {
            List<DishItemVO> dishItemVOList = setmealMapper.getDishItemBySetmealId(burstDelivery.getSetmealId());
            burstDeliveryVO.setDishItemVOList(dishItemVOList);
        }

        return burstDeliveryVO;
    }

    @Override
    @Transactional
    public OrderSubmitVO submitOrder(BurstDeliverySubmitDTO burstDeliverySubmitDTO) {
        BurstDelivery burstDelivery = burstDeliveryMapper.getById(burstDeliverySubmitDTO.getBurstDeliveryId());
        if (burstDelivery == null) {
            throw new OrderBusinessException("活动不存在");
        }
        if (!burstDelivery.getStatus().equals(StatusConstant.ENABLE)) {
            throw new OrderBusinessException("活动已结束");
        }
        if (burstDelivery.getStock() <= 0) {
            throw new OrderBusinessException("库存不足");
        }

        int result = burstDeliveryMapper.decreaseStock(burstDeliverySubmitDTO.getBurstDeliveryId());
        if (result <= 0) {
            throw new OrderBusinessException("库存不足");
        }

        try {
            Long userId = BaseContext.getCurrentId();

            Integer deliveryType = burstDeliverySubmitDTO.getDeliveryType();
            AddressBook addressBook = null;
            if (deliveryType == null || deliveryType == 2) {
                addressBook = addressBookMapper.getById(burstDeliverySubmitDTO.getAddressBookId());
                if (addressBook == null) {
                    throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
                }
            }

            Setmeal setmeal = setmealMapper.getById(burstDelivery.getSetmealId());

            Orders orders = new Orders();
            orders.setOrderTime(LocalDateTime.now());
            orders.setPayStatus(Orders.UN_PAID);
            orders.setStatus(Orders.PENDING_PAYMENT);
            orders.setNumber(String.valueOf(System.currentTimeMillis()));
            orders.setUserId(userId);
            orders.setAmount(burstDelivery.getActivityPrice());
            orders.setRemark(burstDeliverySubmitDTO.getRemark());
            orders.setPackAmount(burstDeliverySubmitDTO.getPackAmount() != null ? burstDeliverySubmitDTO.getPackAmount() : 0);
            orders.setTablewareNumber(burstDeliverySubmitDTO.getTablewareNumber() != null ? burstDeliverySubmitDTO.getTablewareNumber() : 1);
            orders.setTablewareStatus(burstDeliverySubmitDTO.getTablewareStatus() != null ? burstDeliverySubmitDTO.getTablewareStatus() : 1);

            if (addressBook != null) {
                orders.setAddressBookId(addressBook.getId());
                orders.setPhone(addressBook.getPhone());
                orders.setConsignee(addressBook.getConsignee());
                orders.setAddress(addressBook.getProvinceName() + addressBook.getCityName() + addressBook.getDistrictName() + addressBook.getDetail());
            }

            orderMapper.insert(orders);

            List<OrderDetail> orderDetailList = new ArrayList<>();
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(orders.getId());
            orderDetail.setName(setmeal.getName());
            orderDetail.setImage(setmeal.getImage());
            orderDetail.setSetmealId(setmeal.getId());
            orderDetail.setNumber(1);
            orderDetail.setAmount(burstDelivery.getActivityPrice());
            orderDetailList.add(orderDetail);

            orderDetailMapper.insertBatch(orderDetailList);

            OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                    .id(orders.getId())
                    .orderTime(orders.getOrderTime())
                    .orderNumber(orders.getNumber())
                    .orderAmount(orders.getAmount())
                    .build();

            return orderSubmitVO;
        } catch (Exception e) {
            burstDeliveryMapper.increaseStock(burstDeliverySubmitDTO.getBurstDeliveryId());
            throw e;
        }
    }
}
