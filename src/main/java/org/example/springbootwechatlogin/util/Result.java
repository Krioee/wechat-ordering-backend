package org.example.springbootwechatlogin.util;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 统一接口响应类，所有接口均返回此格式
 * @param <T> 响应数据的类型
 */
@Data
@Schema(description = "统一接口响应格式")
public class Result<T> {
    // 状态码：0-成功，非0-失败（可自定义错误码，如400-参数错误，401-未授权）
    @Schema(description = "状态码：0-成功，非0-失败", example = "0")
    private Integer code;

    // 提示信息：成功时一般为"成功"，失败时为具体错误描述
    @Schema(description = "提示信息", example = "操作成功")
    private String msg;

    // 响应数据：成功时返回业务数据，失败时可为null
    @Schema(description = "响应数据（成功时返回，失败时为null）")
    private T data;

    // ------------------- 原有方法保持不变 -------------------
    // 成功响应（无数据）
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(0);
        result.setMsg("操作成功");
        return result;
    }

    // 成功响应（带数据）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(0);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // 失败响应（自定义错误信息）
    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<>();
        result.setCode(1); // 默认失败码，可根据需求修改
        result.setMsg(msg);
        return result;
    }

    // 失败响应（自定义错误码+错误信息）
    public static <T> Result<T> fail(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    // ------------------- 新增：带布尔值+自定义消息的方法 -------------------
    /**
     * 成功响应（带布尔结果+自定义消息）
     * 用于明确返回“操作是否成功”+自定义提示（如开台、释放餐桌）
     * @param success 布尔结果（true=成功，一般固定为true，因是成功响应）
     * @param msg 自定义提示消息
     * @param <T> 泛型占位符
     * @return 统一响应对象
     */
    public static <T> Result<Boolean> success(Boolean success, String msg) {
        Result<Boolean> result = new Result<>();
        result.setCode(0);
        result.setMsg(msg);
        result.setData(success); // 传入布尔值（通常为true，明确操作结果）
        return result;
    }

    /**
     * 成功响应（带布尔结果+自定义消息+额外业务数据）目前用不到
     * 扩展场景：若后续需要返回“操作结果+消息+额外数据”（如结账成功后返回订单号）
     * @param success 布尔结果
     * @param msg 自定义提示消息
     * @param extraData 额外业务数据（如订单号、餐桌号）
     * @param <T> 额外数据的泛型类型
     * @return 统一响应对象
     */
    public static <T> Result<T> success(Boolean success, String msg, T extraData) {
        Result<T> result = new Result<>();
        result.setCode(0);
        result.setMsg(msg);
        result.setData(extraData); // 传入额外业务数据，布尔结果可包含在消息或数据中
        return result;
    }
}