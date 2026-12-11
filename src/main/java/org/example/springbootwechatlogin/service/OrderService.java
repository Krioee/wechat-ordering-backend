package org.example.springbootwechatlogin.service;

import org.example.springbootwechatlogin.DTO.CreateOrderRequest;
import org.example.springbootwechatlogin.entity.Orders;
import org.example.springbootwechatlogin.util.Result;

import java.util.List;

/**
 * 订单管理Service接口，处理订单的创建、查询、结账等业务
 */
public interface OrderService {
    /**
     * 创建订单（需登录，关联当前服务员）
     * @param request 下单参数（餐桌ID、菜品列表）
     * @param waiterId 当前登录的服务员ID
     * @return 订单ID（成功）或错误信息（失败）
     */
    Result<Long> createOrder(CreateOrderRequest request, Long waiterId);

    /**
     * 查询当前服务员创建的订单列表
     * @param waiterId 当前服务员ID
     * @return 订单列表（按创建时间倒序）
     */
    Result<List<Orders>> getOrderListByWaiter(Long waiterId);

    /**
     * 查询订单详情（含订单下的所有菜品）
     * @param orderId 订单ID
     * @param waiterId 当前服务员ID（校验订单归属）
     * @return 订单详情（含菜品列表）
     */
    Result<Orders> getOrderDetail(Long orderId, Long waiterId);

    /**
     * 订单结账（更新状态为“已支付”，释放餐桌）
     * @param orderId 订单ID
     * @param waiterId 当前服务员ID（校验订单归属）
     * @return 成功/失败信息
     */
    Result<Orders> checkoutOrder(Long orderId, Long waiterId); // 改为返回 Orders

    /**
     * 查询当前服务员的所有订单（支持按状态筛选）
     * @param waiterId 服务员ID（从登录态获取）
     * @param status 订单状态（可选：0=待支付，1=已完成，2=已取消；传null查所有）
     * @return 订单列表
     */
    Result<List<Orders>> getWaiterOrders(Long waiterId, Integer status);

    /**
     * 取消订单（更新状态为“已取消”，恢复餐桌状态）
     * @param orderId 订单ID
     * @param waiterId 当前服务员ID（校验订单归属）
     * @return 成功/失败信息
     */
    Result<Orders> cancelOrder(Long orderId, Long waiterId);
}