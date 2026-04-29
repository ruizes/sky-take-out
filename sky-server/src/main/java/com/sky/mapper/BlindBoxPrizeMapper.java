package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.sky.entity.BlindBoxPrize;

import java.util.List;

@Mapper
public interface BlindBoxPrizeMapper {

    @Select("select * from blind_box_prize where blind_box_id = #{blindBoxId} and status = 1 and stock > 0")
    List<BlindBoxPrize> listByBlindBoxId(Long blindBoxId);

    @Select("select * from blind_box_prize where id = #{id}")
    BlindBoxPrize getById(Long id);

    @Update("update blind_box_prize set stock = stock - 1 where id = #{id} and stock > 0")
    int decreaseStock(Long id);

    @Update("update blind_box_prize set stock = stock + 1 where id = #{id}")
    int increaseStock(Long id);
}
