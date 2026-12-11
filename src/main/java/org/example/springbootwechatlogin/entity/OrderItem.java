package org.example.springbootwechatlogin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单详情实体类，映射数据库order_item表
 * 关联订单与菜品，存储单个菜品的下单信息（数量、单价等）
 */
@Data
@TableName("order_item") // 需确保数据库存在此表
@Schema(description = "订单详情实体，关联订单与菜品，存储单菜品的下单信息")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    @Schema(description = "订单详情主键ID", example = "2001")
    private Long id;

    @Schema(description = "关联的订单ID（外键关联orders表id）", example = "123")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "关联的菜品ID（外键关联dish表id）", example = "101")
    @TableField("dish_id")
    private Long dishId;

    @Schema(description = "菜品名称（冗余字段，防止菜品改名影响历史订单）", example = "宫保鸡丁")
    @TableField("dish_name")
    private String dishName;

    @Schema(description = "菜品下单数量", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantity;

    @Schema(description = "下单时的菜品单价（冗余字段，防止价格变动）", example = "38.00")
    private BigDecimal price;
}
