package org.example.springbootwechatlogin.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 订单查询参数DTO
 * 用于接收查询订单列表时的筛选条件
 */
@Data
@Schema(description = "订单查询参数")
public class OrderQueryDTO {

    @Schema(description = "订单状态：0-待支付，1-已支付，2-已取消（不传则查询所有状态）", example = "0")
    private Integer status;

    @Schema(description = "订单创建起始时间（格式：yyyy-MM-dd HH:mm:ss）", example = "2025-09-01 00:00:00")
    private Date createTimeStart;

    @Schema(description = "订单创建结束时间（格式：yyyy-MM-dd HH:mm:ss）", example = "2025-09-30 23:59:59")
    private Date createTimeEnd;
}