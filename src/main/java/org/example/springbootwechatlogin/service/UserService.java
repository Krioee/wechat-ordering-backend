package org.example.springbootwechatlogin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springbootwechatlogin.entity.User;
import org.example.springbootwechatlogin.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Tag(name = "用户服务", description = "处理用户相关的业务逻辑，包括用户查询、创建和信息更新")
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 原有逻辑：根据OpenID查找用户，不存在则自动创建（仅用于登录场景）
     * 注意：此方法仅在用户首次登录时调用，更新头像等场景禁止使用！
     */
    @Operation(summary = "根据OpenID查找或创建用户", description = "登录场景专用，若用户不存在则自动创建默认用户信息")
    @Parameter(name = "openid", description = "微信用户唯一标识OpenID", required = true, example = "o6_bmjrPTlm6_2sgVt7hMZOPfL2M")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "操作成功", content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "OpenID为空"),
            @ApiResponse(responseCode = "500", description = "创建用户失败")
    })
    public User findOrCreateUserByOpenid(String openid) {
        if (openid == null || openid.trim().isEmpty()) {
            throw new IllegalArgumentException("OpenID不能为空");
        }

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("openid", openid.trim());
        User existingUser = userMapper.selectOne(queryWrapper);

        if (existingUser != null) {
            return existingUser;
        }

        // 仅登录时触发新增，更新场景不会走到这里
        User newUser = new User();
        newUser.setOpenid(openid.trim());
        String randomSuffix = UUID.randomUUID().toString().substring(0, 8);
        newUser.setNickname("微信用户_" + randomSuffix);
        newUser.setAvatarUrl("https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132");
        newUser.setCreatedAt(LocalDateTime.now());

        try {
            userMapper.insert(newUser);
            return newUser;
        } catch (Exception e) {
            // 新增时捕获唯一约束异常（防止并发登录导致的重复插入）
            if (e.getMessage().contains("uk_openid")) {
                // 若因并发导致唯一约束冲突，重新查询并返回已有用户
                return userMapper.selectOne(queryWrapper);
            }
            throw new RuntimeException("创建新用户失败: " + e.getMessage(), e);
        }
    }

    /**
     * 新增方法：根据OpenID强制查询用户（仅用于更新/查询场景，查不到直接抛异常）
     * 解决“更新头像时查不到用户就新增”的问题
     */
    @Operation(summary = "根据OpenID查询用户（更新场景专用）", description = "仅用于更新或查询场景，若用户不存在则抛出异常")
    @Parameter(name = "openid", description = "微信用户唯一标识OpenID", required = true, example = "o6_bmjrPTlm6_2sgVt7hMZOPfL2M")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "OpenID为空"),
            @ApiResponse(responseCode = "500", description = "用户不存在或查询失败")
    })
    public User getByOpenidForUpdate(String openid) {
        if (openid == null || openid.trim().isEmpty()) {
            throw new IllegalArgumentException("OpenID不能为空");
        }

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("openid", openid.trim());
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            // 更新场景必须查到用户（用户已登录，数据库应存在记录），查不到说明数据异常
            throw new RuntimeException("用户不存在，无法进行更新操作（openid: " + openid + "）");
        }
        return user;
    }

    /**
     * 原有方法：根据用户ID查找用户
     */
    @Operation(summary = "根据用户ID查询用户", description = "通过用户主键ID查询用户详细信息")
    @Parameter(name = "id", description = "用户主键ID", required = true, example = "1001")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "用户ID为空"),
            @ApiResponse(responseCode = "500", description = "查询失败")
    })
    public User findUserById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return userMapper.selectById(id);
    }

    /**
     * 原有方法：更新用户个人资料（优化异常提示）
     */
    @Operation(summary = "更新用户个人资料", description = "更新用户的昵称和头像信息，至少需要提供一项更新内容")
    @Parameter(name = "userId", description = "用户主键ID", required = true, example = "1001")
    @Parameter(name = "nickname", description = "用户昵称（可选）", example = "服务员小王")
    @Parameter(name = "avatarUrl", description = "用户头像URL（可选）", example = "https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTLkib5WiaFjHm9D5QV9LbKQ/132")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "更新成功", content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "用户ID为空或未提供更新内容"),
            @ApiResponse(responseCode = "500", description = "更新失败或用户不存在")
    })
    public User updateUserProfile(Long userId, String nickname, String avatarUrl) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        boolean hasNickname = nickname != null && !nickname.trim().isEmpty();
        boolean hasAvatarUrl = avatarUrl != null && !avatarUrl.trim().isEmpty();

        if (!hasNickname && !hasAvatarUrl) {
            throw new IllegalArgumentException("至少需要提供昵称或头像URL中的一个进行更新");
        }

        User user = new User();
        user.setId(userId);
        if (hasNickname) {
            user.setNickname(nickname.trim());
        }
        if (hasAvatarUrl) {
            user.setAvatarUrl(avatarUrl.trim());
        }

        try {
            int updateCount = userMapper.updateById(user);
            if (updateCount == 0) {
                throw new RuntimeException("用户不存在或更新失败（用户ID: " + userId + "）");
            }
        } catch (Exception e) {
            throw new RuntimeException("更新用户信息失败: " + e.getMessage(), e);
        }

        User updatedUser = userMapper.selectById(userId);
        if (updatedUser == null) {
            throw new RuntimeException("更新后无法查询到用户信息（用户ID: " + userId + "）");
        }

        return updatedUser;
    }
}