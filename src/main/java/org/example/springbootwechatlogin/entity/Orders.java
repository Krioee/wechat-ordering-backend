package org.example.springbootwechatlogin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List; // 新增导入

@Data
@TableName("orders")
@Schema(description = "订单实体类，存储订单的基本信息")
public class Orders {

    @Schema(description = "订单主键ID", example = "1")
    @TableId(type = IdType.AUTO) // 关键：指定主键为自增
    private Long id;

    @Schema(description = "订单编号，系统生成的唯一标识", example = "ORD20240520001")
    private String orderNo;

    @Schema(description = "关联的餐桌ID，外键关联restaurant_table表的id", example = "3")
    private Integer tableId;

    @TableField("waiter_id") // 明确指定数据库表字段名
    @Schema(description = "关联的服务员ID，users", example = "1001")
    private Long waiterId;

    @Schema(description = "订单总金额", example = "158.50")
    private BigDecimal totalAmount;

    @Schema(description = "订单状态：0-待支付，1-已支付，2-已取消", example = "0")
    private Integer status;

    @Schema(description = "下单时间，订单创建时的系统时间", example = "2024-05-20T18:30:45")
    private Date createTime;

    @Schema(description = "结账时间，订单状态更新为已支付时的系统时间，未支付时为null", example = "2024-05-20T20:15:30")
    private Date payTime;

    @Schema(description = "取消订单时间，未取消时为null", example = "2024-05-20T20:15:30")
    private Date cancelTime;

    // 新增：订单关联的菜品列表（非数据库字段，用于封装返回结果）
    @Schema(description = "订单包含的菜品列表（仅用于接口返回，不映射数据库）")
    @TableField(exist = false) // 核心：告诉 MyBatis-Plus 该字段不映射数据库表
    private List<OrderItem> orderItems;
}