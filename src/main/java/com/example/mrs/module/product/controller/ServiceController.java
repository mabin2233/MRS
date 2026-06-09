package com.example.mrs.module.product.controller;

import com.example.mrs.common.Result;
import com.example.mrs.module.product.dto.ServiceItemRequest;
import com.example.mrs.module.product.entity.ServiceItem;
import com.example.mrs.module.product.entity.ServicePrice;
import com.example.mrs.module.product.service.ServiceItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "服务管理")
@RestController
@RequestMapping("/api/service")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceItemService serviceItemService;

    @Operation(summary = "服务项目列表")
    @GetMapping("/list")
    public Result<List<ServiceItem>> list() {
        return Result.ok(serviceItemService.list());
    }

    @Operation(summary = "新增服务")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody ServiceItemRequest request) {
        serviceItemService.addService(request);
        return Result.ok();
    }

    @Operation(summary = "编辑服务")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ServiceItemRequest request) {
        serviceItemService.updateService(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除服务")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        serviceItemService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "获取会员价")
    @GetMapping("/{id}/prices")
    public Result<List<ServicePrice>> getPrices(@PathVariable Long id) {
        return Result.ok(serviceItemService.getPrices(id));
    }

    @Operation(summary = "保存会员价")
    @PutMapping("/{id}/prices")
    public Result<Void> savePrices(@PathVariable Long id, @RequestBody List<ServicePrice> prices) {
        serviceItemService.savePrices(id, prices);
        return Result.ok();
    }
}
