package org.example.springbootwechatlogin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 菜品实体类，映射数据库dish表
 * 存储菜品的基本信息（名称、价格、图片等）
 */
@Data
@TableName("dish") // 需确保数据库存在此表
@Schema(description = "菜品实体，存储菜品的基本信息及售卖状态")
public class Dish {
    @TableId(type = IdType.AUTO)
    @Schema(description = "菜品主键ID", example = "101")
    private Long id;

    @Schema(description = "关联的菜品分类ID（外键关联category表id）", example = "1")
    @TableField("category_id") // 显式指定数据库字段（避免歧义）
    private Integer categoryId;

    @Schema(description = "菜品名称", example = "宫保鸡丁", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "菜品单价（保留2位小数）", example = "38.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal price;

    @Schema(description = "菜品图片URL地址（支持HTTP/HTTPS）", example = "https://xxx.com/dish/gongbao.jpg")
    @TableField("image_url")
    private String imageUrl;

    @Schema(description = "菜品描述（如食材、口味等）", example = "经典川菜，鸡肉鲜嫩，酸甜可口")
    private String description;

    @Schema(description = "售卖状态：0-下架（不显示），1-在售（正常显示）", example = "1", allowableValues = {"0", "1"})
    private Integer status; // 默认1（在售）
}