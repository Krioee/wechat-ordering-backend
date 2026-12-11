package org.example.springbootwechatlogin.mapper;

// com.example.restaurant.mapper.RestaurantTableMapper.java
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.springbootwechatlogin.entity.RestaurantTable;

public interface RestaurantTableMapper extends BaseMapper<RestaurantTable> {
    // 继承BaseMapper后，无需手动编写基本CRUD方法
}
