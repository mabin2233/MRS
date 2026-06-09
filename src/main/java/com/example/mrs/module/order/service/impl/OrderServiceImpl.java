package com.example.mrs.module.order.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mrs.common.BusinessException;
import com.example.mrs.module.member.entity.Member;
import com.example.mrs.module.member.mapper.MemberMapper;
import com.example.mrs.module.order.dto.OrderRequest;
import com.example.mrs.module.order.dto.OrderVO;
import com.example.mrs.module.order.entity.OrderDetail;
import com.example.mrs.module.order.entity.OrderMain;
import com.example.mrs.module.order.entity.Transaction;
import com.example.mrs.module.order.mapper.OrderDetailMapper;
import com.example.mrs.module.order.mapper.OrderMainMapper;
import com.example.mrs.module.order.mapper.TransactionMapper;
import com.example.mrs.module.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMainMapper orderMainMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final TransactionMapper transactionMapper;
    private final MemberMapper memberMapper;

    @Override
    public IPage<OrderVO> pageOrders(int page, int size, String keyword) {
        LambdaQueryWrapper<OrderMain> wrapper = new LambdaQueryWrapper<OrderMain>()
                .orderByDesc(OrderMain::getCreateTime);
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(OrderMain::getOrderNo, keyword);
        }
        IPage<OrderMain> result = orderMainMapper.selectPage(new Page<>(page, size), wrapper);

        IPage<OrderVO> voPage = result.convert(o -> {
            OrderVO vo = new OrderVO();
            vo.setId(o.getId());
            vo.setOrderNo(o.getOrderNo());
            vo.setMemberId(o.getMemberId());
            vo.setTotalAmount(o.getTotalAmount());
            vo.setDiscountAmount(o.getDiscountAmount());
            vo.setPaidAmount(o.getPaidAmount());
            vo.setPayType(o.getPayType());
            vo.setPointsUsed(o.getPointsUsed());
            vo.setStatus(o.getStatus());
            vo.setCreateTime(o.getCreateTime());

            Member m = memberMapper.selectById(o.getMemberId());
            if (m != null) vo.setMemberName(m.getName());

            List<OrderDetail> details = orderDetailMapper.selectList(
                    new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, o.getId()));
            vo.setDetails(details.stream().map(d -> {
                OrderVO.OrderDetailVO dv = new OrderVO.OrderDetailVO();
                dv.setItemType(d.getItemType());
                dv.setItemName(d.getItemName());
                dv.setQuantity(d.getQuantity());
                dv.setPrice(d.getPrice());
                dv.setSubtotal(d.getSubtotal());
                return dv;
            }).toList());

            return vo;
        });
        return voPage;
    }

    @Override
    @Transactional
    public OrderVO createOrder(OrderRequest request) {
        Member member = memberMapper.selectById(request.getMemberId());
        if (member == null) throw new BusinessException("会员不存在");

        // 计算总金额
        BigDecimal total = BigDecimal.ZERO;
        for (OrderRequest.OrderItem item : request.getItems()) {
            BigDecimal subtotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(subtotal);
        }

        // 积分抵扣 (100积分 = 1元)
        int pointsToUse = request.getPointsUsed() != null ? request.getPointsUsed() : 0;
        BigDecimal pointsDiscount = BigDecimal.valueOf(pointsToUse).divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.DOWN);
        if (pointsDiscount.compareTo(total) > 0) {
            pointsDiscount = total;
        }
        if (pointsToUse > member.getPoints()) {
            throw new BusinessException("积分不足");
        }

        BigDecimal discountAmount = pointsDiscount;
        BigDecimal paidAmount = total.subtract(discountAmount);
        if (paidAmount.compareTo(BigDecimal.ZERO) < 0) paidAmount = BigDecimal.ZERO;

        // 如果使用储值余额支付
        String payType = request.getPayType() != null ? request.getPayType() : "CASH";
        if ("STORED".equals(payType)) {
            if (member.getBalance().compareTo(paidAmount) < 0) {
                throw new BusinessException("储值余额不足");
            }
            member.setBalance(member.getBalance().subtract(paidAmount));
        }

        // 更新会员积分和消费
        member.setPoints(member.getPoints() - pointsToUse + total.intValue());
        member.setTotalSpent(member.getTotalSpent().add(paidAmount));
        updateMemberLevel(member);
        memberMapper.updateById(member);

        // 创建订单
        String orderNo = "MRS" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
        OrderMain order = new OrderMain();
        order.setOrderNo(orderNo);
        order.setMemberId(request.getMemberId());
        order.setTotalAmount(total);
        order.setDiscountAmount(discountAmount);
        order.setPaidAmount(paidAmount);
        order.setPayType(payType);
        order.setPointsUsed(pointsToUse);
        order.setStatus("COMPLETED");
        orderMainMapper.insert(order);

        // 订单明细
        for (OrderRequest.OrderItem item : request.getItems()) {
            OrderDetail detail = new OrderDetail();
            detail.setOrderId(order.getId());
            detail.setItemType(item.getItemType());
            detail.setItemId(item.getItemId());
            detail.setItemName(item.getItemName());
            detail.setQuantity(item.getQuantity());
            detail.setPrice(item.getPrice());
            detail.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderDetailMapper.insert(detail);
        }

        // 交易流水
        Transaction tx = new Transaction();
        tx.setMemberId(member.getId());
        tx.setType("CONSUME");
        tx.setAmount(paidAmount);
        tx.setPoints(total.intValue());
        tx.setBalanceAfter(member.getBalance());
        tx.setPointsAfter(member.getPoints());
        tx.setOrderNo(orderNo);
        tx.setRemark("消费");
        transactionMapper.insert(tx);

        // 返回VO
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setMemberId(member.getId());
        vo.setMemberName(member.getName());
        vo.setTotalAmount(total);
        vo.setDiscountAmount(discountAmount);
        vo.setPaidAmount(paidAmount);
        vo.setPayType(payType);
        vo.setPointsUsed(pointsToUse);
        vo.setStatus("COMPLETED");
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }

    private void updateMemberLevel(Member member) {
        BigDecimal spent = member.getTotalSpent();
        int level;
        if (spent.compareTo(BigDecimal.valueOf(20000)) >= 0) {
            level = 3;
        } else if (spent.compareTo(BigDecimal.valueOf(5000)) >= 0) {
            level = 2;
        } else if (spent.compareTo(BigDecimal.valueOf(1000)) >= 0) {
            level = 1;
        } else {
            level = 0;
        }
        member.setLevel(level);
    }
}
