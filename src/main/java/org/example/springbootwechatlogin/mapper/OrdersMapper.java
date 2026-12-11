package org.example.springbootwechatlogin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.springbootwechatlogin.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {
}