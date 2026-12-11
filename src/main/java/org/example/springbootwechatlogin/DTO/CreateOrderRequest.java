package org.example.springbootwechatlogin.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 创建订单的请求DTO，用于接收前端传递的下单参数
 */
@Data
@Schema(description = "创建订单请求参数")
public class CreateOrderRequest {

    @NotNull(message = "餐桌ID不能为空")
    @Schema(description = "下单的餐桌ID", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer tableId;

    @NotEmpty(message = "菜品列表不能为空")
    @Schema(description = "下单的菜品列表（至少1个菜品）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<OrderItemDTO> items;

    /**
     * 单个菜品的下单参数（内部类）
     */
    @Data
    @Schema(description = "单个菜品的下单信息")
    public static class OrderItemDTO {
        @NotNull(message = "菜品ID不能为空")
        @Schema(description = "菜品ID", example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long dishId;

        @NotNull(message = "菜品数量不能为空")
        @Schema(description = "菜品数量（至少1份）", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer quantity;
    }
}