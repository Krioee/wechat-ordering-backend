package org.example.springbootwechatlogin.service;

import org.example.springbootwechatlogin.entity.Dish;
import org.example.springbootwechatlogin.util.Result;

import java.util.List;

/**
 * 菜品管理Service接口，处理菜单相关的业务
 */
public interface DishService {
    /**
     * 查询所有可用菜品列表（前端菜单页调用）
     * @return 可用菜品列表
     */
    Result<List<Dish>> getAllAvailableDishes();

    /**
     * 添加新菜品（后端管理使用）
     * @param dish 菜品信息
     * @return 操作结果
     */
    Result<Dish> addDish(Dish dish);

    /**
     * 删除指定ID的菜品（后端管理使用）
     * @param id 菜品ID
     * @return 操作结果
     */
    Result<Boolean> deleteDish(Long id);

    /**
     * 修改指定ID菜品的状态（后端管理使用）
     * @param id 菜品ID
     * @param status 目标状态（0=下架，1=上架）
     * @return 操作结果
     */
    Result<Boolean> updateDishStatus(Long id, Integer status);
}