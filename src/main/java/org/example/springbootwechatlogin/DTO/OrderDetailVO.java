package org.example.springbootwechatlogin.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单详情视图DTO
 * 用于封装订单详情接口的返回数据
 */
@Data
@Schema(description = "订单详情视图")
public class OrderDetailVO {

    @Schema(description = "订单ID", example = "123")
    private Long id;

    @Schema(description = "订单编号", example = "ORD20250902001")
    private String orderNo;

    @Schema(description = "餐桌ID", example = "3")
    private Integer tableId;

    @Schema(description = "餐桌号", example = "A01")
    private String tableNumber;

    @Schema(description = "服务员ID", example = "1001")
    private Long waiterId;

    @Schema(description = "服务员昵称", example = "张三")
    private String waiterNickname;

    @Schema(description = "订单总金额", example = "158.50")
    private BigDecimal totalAmount;

    @Schema(description = "订单状态：0-待支付，1-已支付", example = "0")
    private Integer status;

    @Schema(description = "下单时间", example = "2025-09-02T10:30:45")
    private Date createTime;

    @Schema(description = "结账时间", example = "2025-09-02T12:00:00")
    private Date payTime;

    @Schema(description = "订单包含的菜品列表")
    private List<OrderItemVO> items;
}