package com.sky.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.BlindBoxDrawDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.BlindBox;
import com.sky.entity.BlindBoxPrize;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.BlindBoxMapper;
import com.sky.mapper.BlindBoxPrizeMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.service.BlindBoxService;
import com.sky.vo.BlindBoxDrawResultVO;
import com.sky.vo.BlindBoxPrizeVO;
import com.sky.vo.BlindBoxVO;
import com.sky.vo.DishItemVO;
import com.sky.vo.OrderSubmitVO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BlindBoxServiceImpl implements BlindBoxService {

    @Autowired
    private BlindBoxMapper blindBoxMapper;

    @Autowired
    private BlindBoxPrizeMapper blindBoxPrizeMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private AddressBookMapper addressBookMapper;

    private final Random random = new Random();

    @Override
    public List<BlindBox> list(BlindBox blindBox) {
        return blindBoxMapper.list(blindBox);
    }

    @Override
    public BlindBoxVO getById(Long id) {
        BlindBox blindBox = blindBoxMapper.getById(id);
        if (blindBox == null) {
            return null;
        }

        BlindBoxVO blindBoxVO = new BlindBoxVO();
        BeanUtils.copyProperties(blindBox, blindBoxVO);

        List<BlindBoxPrize> prizeList = blindBoxPrizeMapper.listByBlindBoxId(id);
        List<BlindBoxPrizeVO> prizeVOList = new ArrayList<>();

        for (BlindBoxPrize prize : prizeList) {
            BlindBoxPrizeVO prizeVO = new BlindBoxPrizeVO();
            BeanUtils.copyProperties(prize, prizeVO);

            if (prize.getSetmealId() != null) {
                List<DishItemVO> dishItemVOList = setmealMapper.getDishItemBySetmealId(prize.getSetmealId());
                prizeVO.setDishItemVOList(dishItemVOList);
            }

            prizeVOList.add(prizeVO);
        }

        blindBoxVO.setPrizeList(prizeVOList);

        return blindBoxVO;
    }

    @Override
    @Transactional
    public BlindBoxDrawResultVO draw(BlindBoxDrawDTO blindBoxDrawDTO) {
        BlindBox blindBox = blindBoxMapper.getById(blindBoxDrawDTO.getBlindBoxId());
        if (blindBox == null) {
            throw new OrderBusinessException("盲盒活动不存在");
        }
        if (!blindBox.getStatus().equals(StatusConstant.ENABLE)) {
            throw new OrderBusinessException("盲盒活动已结束");
        }
        if (blindBox.getStock() <= 0) {
            throw new OrderBusinessException("盲盒库存不足");
        }

        List<BlindBoxPrize> prizeList = blindBoxPrizeMapper.listByBlindBoxId(blindBoxDrawDTO.getBlindBoxId());
        if (prizeList == null || prizeList.isEmpty()) {
            throw new OrderBusinessException("盲盒奖品不足");
        }

        int blindBoxResult = blindBoxMapper.decreaseStock(blindBoxDrawDTO.getBlindBoxId());
        if (blindBoxResult <= 0) {
            throw new OrderBusinessException("盲盒库存不足");
        }

        try {
            BlindBoxPrize selectedPrize = selectPrizeByProbability(prizeList);
            if (selectedPrize == null) {
                blindBoxMapper.increaseStock(blindBoxDrawDTO.getBlindBoxId());
                throw new OrderBusinessException("抽奖失败，请重试");
            }

            int prizeResult = blindBoxPrizeMapper.decreaseStock(selectedPrize.getId());
            if (prizeResult <= 0) {
                blindBoxMapper.increaseStock(blindBoxDrawDTO.getBlindBoxId());
                throw new OrderBusinessException("奖品库存不足");
            }

            try {
                Long userId = BaseContext.getCurrentId();

                Integer deliveryType = blindBoxDrawDTO.getDeliveryType();
                AddressBook addressBook = null;
                if (deliveryType == null || deliveryType == 2) {
                    addressBook = addressBookMapper.getById(blindBoxDrawDTO.getAddressBookId());
                    if (addressBook == null) {
                        throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
                    }
                }

                Orders orders = new Orders();
                orders.setOrderTime(LocalDateTime.now());
                orders.setPayStatus(Orders.UN_PAID);
                orders.setStatus(Orders.PENDING_PAYMENT);
                orders.setNumber(String.valueOf(System.currentTimeMillis()));
                orders.setUserId(userId);
                orders.setAmount(blindBox.getPrice());
                orders.setRemark(blindBoxDrawDTO.getRemark());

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
                orderDetail.setName(selectedPrize.getName());
                orderDetail.setImage(selectedPrize.getImage());
                orderDetail.setSetmealId(selectedPrize.getSetmealId());
                orderDetail.setNumber(1);
                orderDetail.setAmount(blindBox.getPrice());
                orderDetailList.add(orderDetail);

                orderDetailMapper.insertBatch(orderDetailList);

                BlindBoxPrizeVO prizeVO = new BlindBoxPrizeVO();
                BeanUtils.copyProperties(selectedPrize, prizeVO);

                if (selectedPrize.getSetmealId() != null) {
                    List<DishItemVO> dishItemVOList = setmealMapper.getDishItemBySetmealId(selectedPrize.getSetmealId());
                    prizeVO.setDishItemVOList(dishItemVOList);
                }

                BlindBoxDrawResultVO resultVO = BlindBoxDrawResultVO.builder()
                        .orderId(orders.getId())
                        .orderNumber(orders.getNumber())
                        .amount(orders.getAmount())
                        .prize(prizeVO)
                        .build();

                return resultVO;
            } catch (Exception e) {
                blindBoxPrizeMapper.increaseStock(selectedPrize.getId());
                throw e;
            }
        } catch (Exception e) {
            blindBoxMapper.increaseStock(blindBoxDrawDTO.getBlindBoxId());
            throw e;
        }
    }

    private BlindBoxPrize selectPrizeByProbability(List<BlindBoxPrize> prizeList) {
        int totalProbability = prizeList.stream()
                .mapToInt(BlindBoxPrize::getProbability)
                .sum();

        int randomValue = random.nextInt(totalProbability) + 1;
        int currentProbability = 0;

        for (BlindBoxPrize prize : prizeList) {
            currentProbability += prize.getProbability();
            if (randomValue <= currentProbability) {
                return prize;
            }
        }

        return prizeList.get(prizeList.size() - 1);
    }
}
