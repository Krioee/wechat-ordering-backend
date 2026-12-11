package org.example.springbootwechatlogin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.springbootwechatlogin.entity.Dish;
import org.springframework.stereotype.Repository;

/**
 * 菜品Mapper接口，用于操作dish表
 */
@Repository
public interface DishMapper extends BaseMapper<Dish> {
}