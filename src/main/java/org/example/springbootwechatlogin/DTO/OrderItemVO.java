package org.example.springbootwechatlogin.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单菜品项视图DTO
 * 用于封装订单中单个菜品的详情
 */
@Data
@Schema(description = "订单菜品项视图")
public class OrderItemVO {

    @Schema(description = "菜品ID", example = "101")
    private Long dishId;

    @Schema(description = "菜品名称", example = "宫保鸡丁")
    private String dishName;

    @Schema(description = "菜品单价", example = "38.00")
    private BigDecimal price;

    @Schema(description = "菜品数量", example = "2")
    private Integer quantity;

    @Schema(description = "菜品小计（单价*数量）", example = "76.00")
    private BigDecimal subtotal;
}