package org.example.springbootwechatlogin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * <p>该实体类映射数据库中的 users 表，用于存储微信小程序用户的基本信息。
 * 每个用户通过微信的 OpenID 进行唯一标识，支持用户昵称和头像的个性化设置。</p>
 *
 * <p>数据库表结构对应关系：</p>
 * <ul>
 *   <li>id -> users.id (BIGINT, 主键, 自增)</li>
 *   <li>openid -> users.openid (VARCHAR, 唯一索引)</li>
 *   <li>nickname -> users.nickname (VARCHAR, 可空)</li>
 *   <li>avatarUrl -> users.avatar_url (VARCHAR, 可空)</li>
 *   <li>createdAt -> users.created_at (TIMESTAMP, 默认当前时间)</li>
 * </ul>
 *
 * <p>使用了Lombok的@Data注解自动生成getter、setter、toString、equals和hashCode方法。
 * 使用MyBatis-Plus的@TableName注解指定对应的数据库表名。</p>
 *
 * @author SpringBootWechatLogin
 * @version 1.0.0
 * @since 2024-01-01
 */
@Data
@TableName("users")
@Schema(description = "微信小程序用户实体类，存储用户的基本信息，与数据库users表对应")
public class User {

    @TableId(type = IdType.AUTO)
    @Schema(description = "用户主键ID，数据库自动递增", example = "1001")
    private Long id;

    @Schema(description = "微信用户唯一标识OpenID，同一用户在不同小程序中OpenID不同",
            example = "o6_bmjrPTlm6_2sgVt7hMZOPfL2M", requiredMode = Schema.RequiredMode.REQUIRED)
    private String openid;

    @Schema(description = "用户昵称，可自定义修改，新用户有默认昵称", example = "微信用户_88abc")
    private String nickname;

    @Schema(description = "用户头像URL地址，支持HTTP/HTTPS协议，可更新为自定义头像",
            example = "https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTLkib5WiaFjHm9D5QV9LbKQ/132")
    private String avatarUrl;

    @Schema(description = "账户创建时间，用户首次注册时的系统时间",
            example = "2024-05-20T10:30:45")
    private LocalDateTime createdAt;
}