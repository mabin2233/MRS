package com.example.mrs.module.marketing.controller;

import com.example.mrs.common.Result;
import com.example.mrs.module.marketing.dto.CouponVO;
import com.example.mrs.module.marketing.entity.Coupon;
import com.example.mrs.module.marketing.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "营销活动")
@RestController
@RequestMapping("/api/marketing")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @Operation(summary = "优惠券列表")
    @GetMapping("/coupon/list")
    public Result<List<CouponVO>> list() {
        return Result.ok(couponService.listCoupons());
    }

    @Operation(summary = "创建优惠券")
    @PostMapping("/coupon")
    public Result<CouponVO> create(@RequestBody Coupon coupon) {
        return Result.ok(couponService.createCoupon(coupon));
    }

    @Operation(summary = "编辑优惠券")
    @PutMapping("/coupon/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Coupon coupon) {
        coupon.setId(id);
        couponService.updateById(coupon);
        return Result.ok();
    }

    @Operation(summary = "删除优惠券")
    @DeleteMapping("/coupon/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        couponService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "发放优惠券")
    @PostMapping("/coupon/grant")
    public Result<Void> grant(@RequestBody Map<String, Long> params) {
        couponService.grantCoupon(params.get("couponId"), params.get("memberId"));
        return Result.ok();
    }
}
