package com.canteen.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.auth.entity.Admin;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminMapper extends BaseMapper<Admin> {
}