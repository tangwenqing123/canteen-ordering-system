package com.canteen.dish.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.dish.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    @Select("SELECT DISTINCT d.* FROM dish d " +
            "INNER JOIN menu_item mi ON d.id = mi.dish_id " +
            "INNER JOIN menu m ON mi.menu_id = m.id " +
            "WHERE d.status = 1 AND m.status = 1 " +
            "AND m.menu_date = #{menuDate} AND m.meal_type = #{mealType} " +
            "ORDER BY mi.sort_order ASC")
    List<Dish> selectByMenu(@Param("menuDate") String menuDate, @Param("mealType") Integer mealType);
}
