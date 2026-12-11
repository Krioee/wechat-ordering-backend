package org.example.springbootwechatlogin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.example.springbootwechatlogin.entity.Dish;
import org.example.springbootwechatlogin.mapper.DishMapper;
import org.example.springbootwechatlogin.service.DishService;
import org.example.springbootwechatlogin.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜品管理Service实现类，处理菜单相关的业务逻辑
 */
@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Override
    public Result<List<Dish>> getAllAvailableDishes() {
        try {
            QueryWrapper<Dish> wrapper = new QueryWrapper<>();
            wrapper.eq("status", 1); // 仅查询在售菜品（status = 1）
            List<Dish> dishes = dishMapper.selectList(wrapper);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.fail("查询菜单失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Dish> addDish(Dish dish) {
        try {
            if (dish.getName() == null || dish.getPrice() == null) {
                return Result.fail("菜品名称和价格不能为空");
            }
            dish.setStatus(1); // 默认设置为在售状态
            int rows = dishMapper.insert(dish);
            if (rows > 0) {
                return Result.success(dish);
            } else {
                return Result.fail("添加菜品失败");
            }
        } catch (Exception e) {
            return Result.fail("添加菜品异常：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> deleteDish(Long id) {
        try {
            if (id == null) {
                return Result.fail("菜品ID不能为空");
            }
            int rows = dishMapper.deleteById(id);
            return Result.success(rows > 0);
        } catch (Exception e) {
            return Result.fail("删除菜品失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> updateDishStatus(Long id, Integer status) {
        try {
            if (id == null) {
                return Result.fail("菜品ID不能为空");
            }
            if (status == null || (status != 0 && status != 1)) {
                return Result.fail("状态值无效，需为0（下架）或1（上架）");
            }
            // 查询菜品是否存在
            Dish dish = dishMapper.selectById(id);
            if (dish == null) {
                return Result.fail("菜品不存在");
            }
            // 更新状态
            dish.setStatus(status);
            int rows = dishMapper.updateById(dish);
            return Result.success(rows > 0);
        } catch (Exception e) {
            return Result.fail("修改菜品状态失败：" + e.getMessage());
        }
    }

}