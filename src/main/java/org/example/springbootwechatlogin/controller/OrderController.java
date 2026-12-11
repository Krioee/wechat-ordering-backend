package org.example.springbootwechatlogin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springbootwechatlogin.DTO.CreateOrderRequest;
import org.example.springbootwechatlogin.entity.Dish;
import org.example.springbootwechatlogin.entity.Orders;
import org.example.springbootwechatlogin.service.DishService;
import org.example.springbootwechatlogin.service.OrderService;
import org.example.springbootwechatlogin.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 订单管理Controller，提供订单创建、查询、结账的HTTP接口
 * 接口路径：/api/order/xxx（需登录，受AuthInterceptor拦截）
 */
@RestController
@RequestMapping("/api/order")
@Tag(name = "订单管理", description = "订单创建、查询、结账接口（需登录）")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DishService dishService;

    /**
     * 创建订单（前端点餐页提交时调用）
     */
    @PostMapping("/create")
    @Operation(
            summary = "创建订单",
            description = "服务员确认点餐内容后提交订单，需登录并传入餐桌ID和菜品列表"
    )
    public Result<Long> createOrder(
            @RequestBody CreateOrderRequest request,
            HttpServletRequest httpRequest
    ) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        System.out.println("Controller 层获取的 waiterId：" + waiterId);
        return orderService.createOrder(request, waiterId);
    }

    /**
     * 查询当前服务员的订单列表（前端“我的订单”页调用）
     */
    @GetMapping("/my-list")
    @Operation(
            summary = "查询我的订单",
            description = "返回当前登录服务员创建的所有订单（按时间倒序）"
    )
    public Result<List<Orders>> getMyOrderList(HttpServletRequest httpRequest) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        return orderService.getOrderListByWaiter(waiterId);
    }

    /**
     * 查询订单详情（前端“订单详情”页调用）
     */
    @GetMapping("/{orderId}")
    @Operation(
            summary = "查询订单详情",
            description = "返回订单的基本信息及包含的所有菜品"
    )
    public Result<Orders> getOrderDetail(
            @Parameter(description = "订单ID", example = "123", required = true)
            @PathVariable Long orderId,
            HttpServletRequest httpRequest
    ) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        return orderService.getOrderDetail(orderId, waiterId);
    }

    /**
     * 订单结账（前端“结账”按钮调用）
     */
    @PostMapping("/checkout/{orderId}")
    @Operation(
            summary = "订单结账",
            description = "将订单状态改为已支付，并释放餐桌"
    )
    public Result<Orders> checkoutOrder(
            @Parameter(description = "订单ID", example = "123", required = true)
            @PathVariable Long orderId,
            HttpServletRequest httpRequest
    ) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        return orderService.checkoutOrder(orderId, waiterId);
    }

    /**
     * 前端调用：查询当前服务员的订单
     * @param status 可选参数：0=待支付（当前负责），1=已完成，2=已取消；不传查所有
     * @param request 用于获取JWT令牌中的服务员ID
     */
    @GetMapping("/waiter/my-orders")
    @Operation(
            summary = "查询当前服务员的所有订单",
            description = "服务员查询自己负责的订单，支持按状态筛选：" +
                    "不传status查所有状态；传0查待支付订单（当前负责）；传1查已完成订单；传2查已取消订单",
            parameters = {
                    @Parameter(
                            name = "status",
                            in = ParameterIn.QUERY,
                            description = "订单状态（可选）：0=待支付，1=已完成，2=已取消",
                            required = false,
                            schema = @Schema(type = "integer", example = "0")
                    ),
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            description = "JWT令牌（格式：Bearer {token}）",
                            required = true,
                            schema = @Schema(type = "string", example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
                    )
            }
    )
    public Result<List<Orders>> getMyOrders(
            @RequestParam(required = false) Integer status,
            HttpServletRequest request
    ) {
        Long waiterId = (Long) request.getAttribute("waiter_id");
        return orderService.getWaiterOrders(waiterId, status);
    }

    /**
     * 取消订单（前端“取消订单”按钮调用）
     */
    @PostMapping("/cancel/{orderId}")
    @Operation(
            summary = "取消订单",
            description = "将订单状态改为已取消，并恢复餐桌状态为占用未下单"
    )
    public Result<Orders> cancelOrder(
            @Parameter(description = "订单ID", example = "123", required = true)
            @PathVariable Long orderId,
            HttpServletRequest httpRequest
    ) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        return orderService.cancelOrder(orderId, waiterId);
    }

    /**
     * 查询所有可用菜单（前端点餐页调用）
     */
    @GetMapping("/menu")
    @Operation(
            summary = "查询所有可用菜单",
            description = "返回数据库中所有可用的菜品列表，用于前端点餐页面展示"
    )
    public Result<List<Dish>> getMenu(HttpServletRequest httpRequest) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        return dishService.getAllAvailableDishes();
    }

    /**
     * 添加新菜品（后端管理使用）
     */
    @PostMapping("/dish")
    @Operation(
            summary = "添加菜品",
            description = "后端管理员添加新菜品到菜单，需提供菜品信息"
    )
    public Result<Dish> addDish(
            @RequestBody Dish dish,
            HttpServletRequest httpRequest
    ) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        return dishService.addDish(dish);
    }

    /**
     * 删除指定ID的菜品（后端管理使用）
     */
    @DeleteMapping("/dish/{id}")
    @Operation(
            summary = "删除菜品",
            description = "后端管理员删除指定ID的菜品"
    )
    public Result<Boolean> deleteDish(
            @Parameter(description = "菜品ID", example = "101", required = true)
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        return dishService.deleteDish(id);
    }

    /**
     * 修改指定ID菜品的状态（后端管理使用）
     */
    @PostMapping("/dish/{id}/status")
    @Operation(
            summary = "修改菜品状态",
            description = "后端管理员修改指定ID的菜品状态（0=下架，1=上架）"
    )
    public Result<Boolean> updateDishStatus(
            @Parameter(description = "菜品ID", example = "101", required = true)
            @PathVariable Long id,
            @Parameter(description = "目标状态", example = "0", required = true, schema = @Schema(allowableValues = {"0", "1"}))
            @RequestParam Integer status,
            HttpServletRequest httpRequest
    ) {
        Long waiterId = (Long) httpRequest.getAttribute("waiter_id");
        return dishService.updateDishStatus(id, status);
    }
}