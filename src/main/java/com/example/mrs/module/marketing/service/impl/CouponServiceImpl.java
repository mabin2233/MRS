package com.example.mrs.module.marketing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mrs.common.BusinessException;
import com.example.mrs.module.marketing.dto.CouponVO;
import com.example.mrs.module.marketing.entity.Coupon;
import com.example.mrs.module.marketing.entity.MemberCoupon;
import com.example.mrs.module.marketing.mapper.CouponMapper;
import com.example.mrs.module.marketing.mapper.MemberCouponMapper;
import com.example.mrs.module.marketing.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    private final MemberCouponMapper memberCouponMapper;

    @Override
    public List<CouponVO> listCoupons() {
        return this.list().stream().map(this::toVO).toList();
    }

    @Override
    public CouponVO createCoupon(Coupon coupon) {
        coupon.setUsedCount(0);
        this.save(coupon);
        return toVO(coupon);
    }

    @Override
    @Transactional
    public void grantCoupon(Long couponId, Long memberId) {
        Coupon coupon = this.getById(couponId);
        if (coupon == null) throw new BusinessException("优惠券不存在");
        if (coupon.getStatus() != null && coupon.getStatus() == 0) throw new BusinessException("优惠券已停用");

        MemberCoupon mc = new MemberCoupon();
        mc.setMemberId(memberId);
        mc.setCouponId(couponId);
        mc.setUsed(0);
        mc.setExpireTime(LocalDateTime.now().plusDays(coupon.getValidDays() != null ? coupon.getValidDays() : 30));
        memberCouponMapper.insert(mc);

        coupon.setUsedCount((coupon.getUsedCount() != null ? coupon.getUsedCount() : 0) + 1);
        this.updateById(coupon);
    }

    private CouponVO toVO(Coupon c) {
        CouponVO vo = new CouponVO();
        vo.setId(c.getId());
        vo.setName(c.getName());
        vo.setType(c.getType());
        vo.setTypeName("FULL_REDUCTION".equals(c.getType()) ? "满减券" : "折扣券");
        vo.setThreshold(c.getThreshold());
        vo.setDiscountValue(c.getDiscountValue());
        vo.setTotalCount(c.getTotalCount());
        vo.setUsedCount(c.getUsedCount());
        vo.setValidDays(c.getValidDays());
        vo.setStatus(c.getStatus());
        vo.setCreateTime(c.getCreateTime());
        return vo;
    }
}
