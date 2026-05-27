package com.canteen.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.menu.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    @Select("SELECT * FROM menu WHERE menu_date >= #{startDate} AND menu_date <= #{endDate} AND status = 1 ORDER BY menu_date, meal_type")
    List<Menu> selectWeekly(LocalDate startDate, LocalDate endDate);
}
