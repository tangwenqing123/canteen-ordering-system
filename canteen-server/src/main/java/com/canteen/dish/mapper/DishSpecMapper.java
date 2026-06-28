package com.canteen.dish.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.dish.entity.DishSpec;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface DishSpecMapper extends BaseMapper<DishSpec> {

    @Update("UPDATE dish_spec SET stock = stock - #{quantity} WHERE id = #{id} AND stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") int quantity);

    @Update("UPDATE dish_spec SET stock = stock + #{quantity} WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("quantity") int quantity);
}
