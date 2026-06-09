package com.example.mrs.module.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mrs.common.PageResult;
import com.example.mrs.common.Result;
import com.example.mrs.module.order.dto.OrderRequest;
import com.example.mrs.module.order.dto.OrderVO;
import com.example.mrs.module.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "收银开单")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "订单列表")
    @GetMapping("/list")
    public Result<PageResult<OrderVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        IPage<OrderVO> result = orderService.pageOrders(page, size, keyword);
        return Result.ok(PageResult.of(result));
    }

    @Operation(summary = "创建订单(收银)")
    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderRequest request) {
        return Result.ok(orderService.createOrder(request));
    }
}
