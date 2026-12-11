package org.example.springbootwechatlogin.service;

import org.example.springbootwechatlogin.entity.RestaurantTable;
import org.example.springbootwechatlogin.util.Result;

import java.util.Date;
import java.util.List;

/**
 * 餐桌服务接口
 * 提供餐桌查询、状态校验、状态更新等功能
 */
public interface TableService {

    Result<List<RestaurantTable>> listAllTables();

    /**
     * 校验餐桌是否存在且空闲
     * @param tableId 餐桌ID
     * @return 校验结果
     */
    Result<Boolean> checkTableAvailable(Integer tableId);

    /**
     * 更新餐桌状态
     * @param tableId 餐桌ID
     * @param status 目标状态（0-空闲，1-占用）
     * @return 操作结果
     */
    Result<Boolean> updateTableStatus(Integer tableId, Integer status, Date openTime,Long waiter_id);

    /**
     * 开台：将空闲餐桌标记为“占用”，并记录开台服务员
     * @param tableId  餐桌ID
     * @param waiterId 开台的服务员ID
     * @return 操作结果
     */
    Result<Boolean> openTable(Integer tableId, Long waiterId);

    Result<Boolean> checkTableOpenedAndNoOrder(Integer tableId);


    Result<Boolean> releaseTable(Integer tableId); // 释放餐桌
    Result<Integer> getTableStatus(Integer tableId); // 查询状态

    Result<List<RestaurantTable>> listAllAvailableTables();
}