package org.example.springbootwechatlogin.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;

import java.util.Date;


//使用lombok的data注解会使得其各个变量自动生成相应的get和set方法
@Data
@TableName("restaurant_table") // 对应数据库表名
@Schema(description = "餐桌实体类，存储餐厅餐桌的基本信息及状态")
public class RestaurantTable {



    @TableId(type = IdType.AUTO)
    @Schema(description = "餐桌主键ID", example = "1")
    private Integer id;

    @Schema(description = "桌号标识，如'A01'、'大厅02'等", example = "A01")
    private String tableNumber;

    @Schema(description = "餐桌状态：0表示空闲，1表示占用", example = "0", allowableValues = {"0", "1"})
    private Integer status;


    @Schema(description = "开台服务员ID，关联服务员表", example = "1001")
    @TableField(
            value = "waiter_id",
            updateStrategy = FieldStrategy.ALWAYS // 替代IGNORED，强制更新包括null
    )
    private Long waiterId;

    @Schema(description = "开台时间", example = "2025-09-03T10:30:00")
    @TableField(
            value = "open_time",
            updateStrategy = FieldStrategy.ALWAYS // 强制更新，包括null值
    )
    private Date openTime;

    @Schema(description = "餐桌容纳人数", example = "4")
    @TableField("people_cnt")
    private Integer peopleCnt;
}