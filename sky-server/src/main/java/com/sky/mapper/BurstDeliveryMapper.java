package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.sky.entity.BurstDelivery;

import java.util.List;

@Mapper
public interface BurstDeliveryMapper {

    List<BurstDelivery> list(BurstDelivery burstDelivery);

    @Select("select * from burst_delivery where id = #{id}")
    BurstDelivery getById(Long id);

    @Update("update burst_delivery set stock = stock - 1, sold_count = sold_count + 1 where id = #{id} and stock > 0")
    int decreaseStock(Long id);

    @Update("update burst_delivery set stock = stock + 1, sold_count = sold_count - 1 where id = #{id}")
    int increaseStock(Long id);
}
