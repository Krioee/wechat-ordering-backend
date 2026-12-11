package org.example.springbootwechatlogin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.springbootwechatlogin.entity.OrderItem;
import org.springframework.stereotype.Repository;

/**
 * 订单详情Mapper接口，用于操作order_item表
 */
@Repository
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}