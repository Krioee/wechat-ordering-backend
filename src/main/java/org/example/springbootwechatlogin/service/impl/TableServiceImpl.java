package org.example.springbootwechatlogin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.example.springbootwechatlogin.entity.Orders;
import org.example.springbootwechatlogin.entity.RestaurantTable;
import org.example.springbootwechatlogin.mapper.OrdersMapper;
import org.example.springbootwechatlogin.mapper.RestaurantTableMapper;
import org.example.springbootwechatlogin.service.TableService;
import org.example.springbootwechatlogin.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 餐桌服务实现类
 * 实现餐桌相关的业务逻辑
 * 状态说明：0-空闲，1-占用未下单，2-占用已下单
 */
@Service
public class TableServiceImpl implements TableService {

    @Autowired
    private RestaurantTableMapper tableMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    // 查询所有餐桌信息
    @Override
    public Result<List<RestaurantTable>> listAllTables() {
        try {
            QueryWrapper<RestaurantTable> wrapper = new QueryWrapper<>();
            wrapper.orderByAsc("table_number");
            List<RestaurantTable> tables = tableMapper.selectList(wrapper);
            return Result.success(tables);
        } catch (Exception e) {
            return Result.fail("查询所有餐桌信息失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> checkTableAvailable(Integer tableId) {
        try {
            if (tableId == null) {
                return Result.fail("餐桌ID不能为空");
            }
            RestaurantTable table = tableMapper.selectById(tableId);
            if (table == null) {
                return Result.fail("餐桌不存在（ID：" + tableId + "）");
            }
            // 仅状态为0（空闲）的餐桌允许开台
            if (table.getStatus() != 0) {
                String statusDesc = table.getStatus() == 1 ? "占用未下单" : "占用已下单";
                return Result.fail("餐桌已" + statusDesc + "（桌号：" + table.getTableNumber() + "）");
            }
            return Result.success(true);
        } catch (Exception e) {
            return Result.fail("校验餐桌状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> updateTableStatus(Integer tableId, Integer status, Date openTime, Long waiter_id) {
        try {
            // 状态范围修正：允许0（空闲）、1（占用未下单）、2（占用已下单）
            if (tableId == null || (status != 0 && status != 1 && status != 2)) {
                return Result.fail("参数无效：餐桌ID不能为空，状态只能是0（空闲）、1（占用未下单）、2（占用已下单）");
            }

            RestaurantTable table = tableMapper.selectById(tableId);
            if (table == null) {
                return Result.fail("餐桌不存在（ID：" + tableId + "）");
            }

            // 释放餐桌（status=0）时，清除服务员ID和开台时间
            if (status == 0) {
                table.setWaiterId(null);    // 清除开台服务员绑定
                table.setOpenTime(null);    // 清除开台时间
            }
            // 占用餐桌（status=1/2）时，设置服务员ID和开台时间（首次开台时传openTime）
            else {
                if (table.getOpenTime() == null) {//如果是第一次开台
                    table.setWaiterId(waiter_id);
                    table.setOpenTime(openTime); // 仅首次开台时设置开台时间
                }else{//不是第一次开台,有其他服务员下单
                    if(!Objects.equals(waiter_id, table.getWaiterId())){
                        table.setWaiterId(waiter_id);
                    }
                }
            }

            table.setStatus(status);
            int rows = tableMapper.updateById(table);

            // 状态描述匹配细分后的状态
            String msg = status == 0 ? "餐桌已释放（空闲）" :
                    (status == 1 ? "餐桌已标记为开台但无正在运行的未下单" : "餐桌已标记为开台并且有正在运行的订单");
            return rows > 0
                    ? Result.success(true, msg)
                    : Result.fail("更新餐桌状态失败");
        } catch (Exception e) {
            return Result.fail("更新餐桌状态异常：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> openTable(Integer tableId, Long waiterId) {
        try {
            // 1. 校验餐桌是否存在且空闲
            Result<Boolean> checkResult = checkTableAvailable(tableId);
            if (!checkResult.getCode().equals(0)) {
                return checkResult; // 直接返回“餐桌不存在”或“已占用”的错误
            }

            // 2. 查询餐桌并更新状态：开台后设为1（占用未下单）
            RestaurantTable table = tableMapper.selectById(tableId);
            table.setStatus(1); // 核心：开台状态修正为“占用未下单”
            table.setWaiterId(waiterId); // 记录开台的服务员ID
            table.setOpenTime(new Date()); // 记录开台时间

            // 3. 执行更新
            int rows = tableMapper.updateById(table);
            return rows > 0
                    ? Result.success(true)
                    : Result.fail("开台失败，数据库更新异常");
        } catch (Exception e) {
            return Result.fail("开台异常：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> checkTableOpenedAndNoOrder(Integer tableId) {
        try {
            // 1. 校验餐桌是否存在
            RestaurantTable table = tableMapper.selectById(tableId);
            if (table == null) {
                return Result.fail("餐桌不存在（ID：" + tableId + "）");
            }

            // 2. 校验餐桌是否已开台（状态为1-占用未下单）：仅未下单的餐桌允许创建订单
            if (table.getStatus() != 1) {
                String errorMsg = table.getStatus() == 0 ? "餐桌未开台" : "餐桌已下单";
                return Result.fail(errorMsg + "，无法创建订单");
            }

            // 3. 二次校验：避免并发场景下已创建订单但状态未更新的情况
            QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("table_id", tableId)
                    .eq("status", 0); // 0-待支付（未结账）
            Orders existingOrder = ordersMapper.selectOne(orderWrapper);
            if (existingOrder != null) {
                return Result.fail("餐桌已经开台且创建过订单（订单号：" + existingOrder.getOrderNo() + "），无法重复创建");
            }

            return Result.success(true);
        } catch (Exception e) {
            return Result.fail("校验餐桌状态异常：" + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> releaseTable(Integer tableId) {
        // 1. 校验餐桌是否存在
        RestaurantTable table = tableMapper.selectById(tableId);
        if (table == null) {
            return Result.fail("餐桌不存在，无法释放");
        }

        // 2. 核心校验：仅状态为1（占用未下单）的餐桌允许释放；状态为2（占用已下单）需先结账
        if (table.getStatus() == 0) {
            return Result.fail("餐桌已空闲，无需释放");
        } else if (table.getStatus() == 2) {
            return Result.fail("餐桌已下单（状态2），需先结账才能释放");
        }

        // 3. 标记餐桌为“空闲（0）”，清除关联信息
        table.setStatus(0);
        table.setWaiterId(null);
        table.setOpenTime(null);
        tableMapper.updateById(table);
        return Result.success(true, "餐桌已释放（空闲）");
    }

    @Override
    public Result<Integer> getTableStatus(Integer tableId) {
        RestaurantTable table = tableMapper.selectById(tableId);
        if (table == null) {
            return Result.fail("餐桌不存在");
        }
        return Result.success(table.getStatus());
    }

    @Override
    public Result<List<RestaurantTable>> listAllAvailableTables() {
        try {
            // 查询所有状态为0（空闲）的餐桌
            QueryWrapper<RestaurantTable> wrapper = new QueryWrapper<>();
            wrapper.eq("status", 0);
            List<RestaurantTable> tables = tableMapper.selectList(wrapper);
            return Result.success(tables);
        } catch (Exception e) {
            return Result.fail("查询空闲餐桌失败：" + e.getMessage());
        }
    }
}