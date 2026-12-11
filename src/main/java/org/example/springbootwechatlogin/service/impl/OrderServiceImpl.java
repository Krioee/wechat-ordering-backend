package org.example.springbootwechatlogin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.springbootwechatlogin.DTO.CreateOrderRequest;
import org.example.springbootwechatlogin.entity.Dish;
import org.example.springbootwechatlogin.entity.OrderItem;
import org.example.springbootwechatlogin.entity.Orders;
import org.example.springbootwechatlogin.entity.RestaurantTable;
import org.example.springbootwechatlogin.mapper.DishMapper;
import org.example.springbootwechatlogin.mapper.OrderItemMapper;
import org.example.springbootwechatlogin.mapper.OrdersMapper;
import org.example.springbootwechatlogin.mapper.RestaurantTableMapper;
import org.example.springbootwechatlogin.service.OrderService;
import org.example.springbootwechatlogin.service.TableService;
import org.example.springbootwechatlogin.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 订单管理Service实现类，处理订单的核心业务逻辑
 * 包含事务管理（创建订单+更新餐桌状态需原子操作）
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private TableService tableService; // 依赖餐桌管理Service
    @Autowired
    private RestaurantTableMapper restaurantTableMapper;

    @Override
    @Transactional(rollbackFor = Exception.class) // 事务：创建订单失败则回滚
    public Result<Long> createOrder(CreateOrderRequest request, Long waiterId) {
        try {
            // 1. 直接通过餐桌状态判断是否允许创建订单（替代老旧的checkTableOpenedAndNoOrder方法）
            RestaurantTable table = restaurantTableMapper.selectById(request.getTableId());

            // 防护1：检查餐桌是否存在（selectById可能返回null）
            if (table == null) {
                return Result.fail("餐桌不存在");
            }

            // 防护2：获取状态时先判断非空（避免极端情况下status为null的空指针）
            Integer tableStatus = table.getStatus();
            if (tableStatus == null) {
                return Result.fail("餐桌状态异常，不允许下单");
            }

            // 核心校验：仅状态为1（占用未下单）的餐桌允许创建新订单
            if (tableStatus != 1) {
                String msg;
                // 用if-else替代switch，兼容低版本Java
                if (tableStatus == 0) {
                    msg = "餐桌未开台，请先开台";
                } else if (tableStatus == 2) {
                    msg = "餐桌已有未结账订单，无法创建新订单";
                } else {
                    msg = "餐桌状态异常，不允许下单";
                }
                return Result.fail(msg);
            }

            // 2. 生成订单号（格式：ORD+时间戳+随机数）
            String orderNo = "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4);

            // 3. 计算订单总金额
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<CreateOrderRequest.OrderItemDTO> items = request.getItems();

            for (CreateOrderRequest.OrderItemDTO item : items) {
                // 查询菜品单价
                Dish dish = dishMapper.selectById(item.getDishId());
                if (dish == null) {
                    throw new RuntimeException("菜品不存在（dishId：" + item.getDishId() + "）");
                }
                // 累加金额：单价 * 数量
                totalAmount = totalAmount.add(dish.getPrice().multiply(new BigDecimal(item.getQuantity())));
            }

            // 4. 保存订单主表
            Orders order = new Orders();
            order.setOrderNo(orderNo);
            order.setTableId(request.getTableId());
            order.setWaiterId(waiterId);
            order.setTotalAmount(totalAmount);
            order.setStatus(0); // 0-待支付
            order.setCreateTime(new Date());
            ordersMapper.insert(order);

            Long orderId = order.getId(); // 获取自增的订单ID
            System.out.println("订单实现类获取到的订单id是:" + orderId + " 并依据此id设置每一个菜品");

            // 5. 保存订单详情（逐条插入菜品）
            List<OrderItem> orderItems = items.stream().map(item -> {
                Dish dish = dishMapper.selectById(item.getDishId());
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(orderId);
                orderItem.setDishId(item.getDishId());
                orderItem.setDishName(dish.getName());
                orderItem.setQuantity(item.getQuantity());
                orderItem.setPrice(dish.getPrice());
                return orderItem;
            }).collect(Collectors.toList());

            // 批量插入订单项
            for (OrderItem item : orderItems) {
                orderItemMapper.insert(item);
            }

            // 6. 【核心新增】下单成功后，更新餐桌状态为2（占用已下单）
            Result<Boolean> updateTableResult = tableService.updateTableStatus(
                    request.getTableId(),  // 餐桌ID
                    2,                     // 目标状态：占用已下单
                    null,                  // 开台时间：无需更新（保留开台时的时间）
                    null                   // 服务员ID：无需更新（保留开台时的服务员）
            );
            if (!updateTableResult.getCode().equals(0)) {
                // 若餐桌状态更新失败，事务会回滚（避免“订单创建成功但餐桌状态未更新”的脏数据）
                throw new RuntimeException("订单创建成功，但餐桌状态更新失败：" + updateTableResult.getMsg());
            }

            // 7. 返回订单ID
            return Result.success(orderId);
        } catch (Exception e) {
            return Result.fail("创建订单失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Orders>> getOrderListByWaiter(Long waiterId) {
        try {
            // 查询当前服务员创建的所有订单（按创建时间倒序）
            QueryWrapper<Orders> wrapper = new QueryWrapper<>();
            wrapper.eq("waiter_id", waiterId)
                    .orderByDesc("create_time");
            List<Orders> orderList = ordersMapper.selectList(wrapper);
            return Result.success(orderList);
        } catch (Exception e) {
            return Result.fail("查询订单列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Orders> getOrderDetail(Long orderId, Long waiterId) {
        try {
            // 1. 校验订单是否存在且属于当前服务员
            QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("id", orderId)
                    .eq("waiter_id", waiterId);
            Orders order = ordersMapper.selectOne(orderWrapper);
            if (order == null) {
                return Result.fail("订单不存在或无权限查看");
            }

            // 2. 查询订单下的所有菜品详情
            QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
            itemWrapper.eq("order_id", orderId);
            List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
            order.setOrderItems(orderItems); // 封装订单项到订单对象

            return Result.success(order);
        } catch (Exception e) {
            return Result.fail("查询订单详情失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Orders> checkoutOrder(Long orderId, Long waiterId) {
        try {
            // 1. 校验订单是否存在、状态为“待支付”且属于当前服务员
            QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("id", orderId)
                    .eq("waiter_id", waiterId)
                    .eq("status", 0); // 0-待支付
            Orders order = ordersMapper.selectOne(orderWrapper);
            if (order == null) {
                return Result.fail("订单不存在、已支付或无权限操作");
            }

            // 2. 更新订单状态为“已支付”，并记录结账时间
            order.setStatus(1); // 1-已支付
            order.setPayTime(new Date());
            ordersMapper.updateById(order);

            // 2.5 【新增核心步骤】结账后，先将餐桌状态从2（占用已下单）改为1（空闲）
            Result<Boolean> updateTableResult = tableService.updateTableStatus(
                    order.getTableId(),  // 餐桌ID
                    1,                   // 目标状态：已经开台但是无正在进行的订单
                    null,                // 开台时间：无需更新（释放时会清除）
                    null                 // 服务员ID：无需更新（释放时会清除）
            );
            if (!updateTableResult.getCode().equals(0)) {
                throw new RuntimeException("订单结账成功，但餐桌状态更新失败：" + updateTableResult.getMsg());
            }

            // 3. 查询对应订单id下的订单项作为一个列表（OrderItem）
            List<OrderItem> orderItems = orderItemMapper.selectList(
                    new QueryWrapper<OrderItem>().eq("order_id", orderId)
            );
            order.setOrderItems(orderItems); // 封装订单项到订单对象

            // 4. 释放餐桌（调用TableService的releaseTable，已做状态校验：仅未下单可释放，已下单需先结账）
            Result<Boolean> releaseResult = tableService.releaseTable(order.getTableId());
            if (!releaseResult.getCode().equals(0)) {
                throw new RuntimeException("订单结账成功，但餐桌释放失败：" + releaseResult.getMsg());
            }

            // 5. 返回包含详情的订单
            return Result.success(order);
        } catch (Exception e) {
            return Result.fail("订单结账失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Orders>> getWaiterOrders(Long waiterId, Integer status) {
        try {
            // 1. 查询当前服务员的订单列表（基础信息）
            QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("waiter_id", waiterId);
            if (status != null) {
                orderWrapper.eq("status", status);
            }
            orderWrapper.orderByDesc("create_time");
            List<Orders> orders = ordersMapper.selectList(orderWrapper);

            // 2. 为每个订单查询并设置订单项（核心补充）
            for (Orders order : orders) {
                QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
                itemWrapper.eq("order_id", order.getId());
                List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
                order.setOrderItems(orderItems); // 设置订单项
            }

            return Result.success(orders);
        } catch (Exception e) {
            return Result.fail("查询订单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Orders> cancelOrder(Long orderId, Long waiterId) {
        try {
            // 1. 校验订单是否存在、状态为“待支付”且属于当前服务员
            QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("id", orderId)
                    .eq("waiter_id", waiterId)
                    .eq("status", 0); // 0-待支付
            Orders order = ordersMapper.selectOne(orderWrapper);
            if (order == null) {
                return Result.fail("订单不存在、已支付/已取消或无权限操作");
            }

            // 2. 更新订单状态为“已取消”（假设状态码为2）
            order.setStatus(2); // 2-已取消
            order.setCancelTime(new Date()); // 记录取消时间
            ordersMapper.updateById(order);

            // 3. 更新餐桌状态从2（占用已下单）恢复为1（占用未下单）
            Result<Boolean> updateTableResult = tableService.updateTableStatus(
                    order.getTableId(),  // 餐桌ID
                    1,                   // 目标状态：占用未下单
                    null,                // 开台时间：无需更新
                    null                 // 服务员ID：无需更新
            );
            if (!updateTableResult.getCode().equals(0)) {
                throw new RuntimeException("订单取消成功，但餐桌状态更新失败：" + updateTableResult.getMsg());
            }

            // 4. 查询订单详情（包括订单项）
            QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
            itemWrapper.eq("order_id", orderId);
            List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
            order.setOrderItems(orderItems);

            // 5. 返回包含详情的订单
            return Result.success(order);
        } catch (Exception e) {
            return Result.fail("订单取消失败：" + e.getMessage());
        }
    }
}