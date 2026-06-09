package com.example.mrs.module.marketing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mrs.module.marketing.dto.CouponVO;
import com.example.mrs.module.marketing.entity.Coupon;

import java.util.List;

public interface CouponService extends IService<Coupon> {

    List<CouponVO> listCoupons();

    CouponVO createCoupon(Coupon coupon);

    void grantCoupon(Long couponId, Long memberId);
}
