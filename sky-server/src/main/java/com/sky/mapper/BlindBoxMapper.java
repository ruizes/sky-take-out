package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.sky.entity.BlindBox;

import java.util.List;

@Mapper
public interface BlindBoxMapper {

    List<BlindBox> list(BlindBox blindBox);

    @Select("select * from blind_box where id = #{id}")
    BlindBox getById(Long id);

    @Update("update blind_box set stock = stock - 1, sold_count = sold_count + 1 where id = #{id} and stock > 0")
    int decreaseStock(Long id);

    @Update("update blind_box set stock = stock + 1, sold_count = sold_count - 1 where id = #{id}")
    int increaseStock(Long id);
}
