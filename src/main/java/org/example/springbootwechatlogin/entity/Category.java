package org.example.springbootwechatlogin.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 菜品分类实体类，映射数据库category表
 * 用于管理菜品的分类（如凉菜、热菜、酒水）
 */
@Data
@TableName("category") // 需确保数据库存在此表
@Schema(description = "菜品分类实体，存储菜品分类信息")
public class Category {
    @TableId(type = IdType.AUTO)
    @Schema(description = "分类主键ID", example = "1")
    private Integer id;

    @Schema(description = "分类名称（如'凉菜'、'热菜'）", example = "热菜", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "排序字段（用于分类展示顺序，值越小越靠前）", example = "2")
    private Integer sortOrder; // 对应数据库sort_order字段（MyBatis-Plus自动驼峰转下划线）
}
