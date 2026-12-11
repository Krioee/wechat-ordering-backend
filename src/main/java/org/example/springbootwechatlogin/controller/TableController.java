package org.example.springbootwechatlogin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springbootwechatlogin.entity.RestaurantTable;
import org.example.springbootwechatlogin.service.TableService;
import org.example.springbootwechatlogin.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/table")
@Tag(name = "餐桌管理", description = "提供餐桌开台、释放、状态查询等接口")
public class TableController {

    @Autowired
    private TableService tableService;

    @Autowired
    private HttpServletRequest request; // 用于从拦截器获取当前服务员ID

    /**
     * 开台接口
     * 前端点击“开台”按钮时调用，标记餐桌为“占用”
     */
    @PostMapping("/open/{tableId}")
    @Operation(
            summary = "餐桌开台",
            description = "服务员点击开台按钮，将指定餐桌标记为占用状态，需登录后操作"
    )
    public Result<?> openTable(
            @Parameter(description = "餐桌ID", example = "1", required = true)
            @PathVariable Integer tableId) {
        // 从请求中获取当前登录的服务员ID（需AuthInterceptor已将waiterId存入request）
        Long waiterId = (Long) request.getAttribute("waiter_id");
        return tableService.openTable(tableId, waiterId);
    }

    /**
     * 释放餐桌接口
     * 结账时调用，标记餐桌为“空闲”
     */
    @PostMapping("/release/{tableId}")
    @Operation(
            summary = "释放餐桌",
            description = "结账完成后，将指定餐桌标记为空闲状态，需登录后操作"
    )
    public Result<?> releaseTable(
            @Parameter(description = "餐桌ID", example = "1", required = true)
            @PathVariable Integer tableId) {
        return tableService.releaseTable(tableId);
    }

    /**
     * 查询餐桌状态接口
     * 前端可用于展示餐桌是否已开台
     */
    @GetMapping("/status/{tableId}")
    @Operation(
            summary = "查询餐桌状态",
            description = "查询指定餐桌的当前状态（0-空闲，1-占用）"
    )
    public Result<Integer> getTableStatus(
            @Parameter(description = "餐桌ID", example = "1", required = true)
            @PathVariable Integer tableId) {
        return tableService.getTableStatus(tableId);
    }

    /**
     * 查询所有空闲餐桌（供前端图示化展示）
     */
    @GetMapping("/available")
    @Operation(
            summary = "查询所有空闲餐桌",
            description = "获取餐厅内所有状态为空闲（status = 0）的餐桌信息，用于前端图示化展示空闲座位"
    )
    public Result<List<RestaurantTable>> listAllAvailableTables() {
        return tableService.listAllAvailableTables();
    }

    /**
     * 查询所有餐桌信息（供前端图示化展示）
     */
    @GetMapping("/all")
    @Operation(
            summary = "查询所有餐桌",
            description = "获取餐厅内所有餐桌信息（包括空闲和占用状态），用于前端图示化展示所有餐桌"
    )
    public Result<List<RestaurantTable>> listAllTables() {
        return tableService.listAllTables();
    }
}