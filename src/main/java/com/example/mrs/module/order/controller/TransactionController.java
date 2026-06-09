package com.example.mrs.module.order.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mrs.common.BusinessException;
import com.example.mrs.common.PageResult;
import com.example.mrs.common.Result;
import com.example.mrs.module.member.entity.Member;
import com.example.mrs.module.member.mapper.MemberMapper;
import com.example.mrs.module.order.entity.Transaction;
import com.example.mrs.module.order.mapper.TransactionMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Tag(name = "积分储值")
@RestController
@RequestMapping("/api/transaction")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionMapper transactionMapper;
    private final MemberMapper memberMapper;

    @Operation(summary = "交易流水")
    @GetMapping("/list")
    public Result<PageResult<Transaction>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long memberId) {
        LambdaQueryWrapper<Transaction> wrapper = new LambdaQueryWrapper<Transaction>()
                .orderByDesc(Transaction::getCreateTime);
        if (memberId != null) {
            wrapper.eq(Transaction::getMemberId, memberId);
        }
        IPage<Transaction> result = transactionMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @Operation(summary = "储值充值")
    @PostMapping("/recharge")
    @Transactional
    public Result<Void> recharge(@RequestBody Map<String, Object> params) {
        Long memberId = Long.valueOf(params.get("memberId").toString());
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        BigDecimal bonus = params.get("bonus") != null ?
                new BigDecimal(params.get("bonus").toString()) : BigDecimal.ZERO;

        Member member = memberMapper.selectById(memberId);
        if (member == null) throw new BusinessException("会员不存在");

        BigDecimal totalAdd = amount.add(bonus);
        member.setBalance(member.getBalance().add(totalAdd));
        memberMapper.updateById(member);

        String orderNo = "REC" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
        Transaction tx = new Transaction();
        tx.setMemberId(memberId);
        tx.setType("RECHARGE");
        tx.setAmount(amount);
        tx.setBalanceAfter(member.getBalance());
        tx.setPointsAfter(member.getPoints());
        tx.setOrderNo(orderNo);
        tx.setRemark(bonus.compareTo(BigDecimal.ZERO) > 0 ? "充值赠送" + bonus + "元" : "充值");
        transactionMapper.insert(tx);
        return Result.ok();
    }

    @Operation(summary = "积分兑换")
    @PostMapping("/points/redeem")
    @Transactional
    public Result<Void> redeemPoints(@RequestBody Map<String, Object> params) {
        Long memberId = Long.valueOf(params.get("memberId").toString());
        int points = Integer.parseInt(params.get("points").toString());

        Member member = memberMapper.selectById(memberId);
        if (member == null) throw new BusinessException("会员不存在");
        if (member.getPoints() < points) throw new BusinessException("积分不足");

        BigDecimal amount = BigDecimal.valueOf(points).divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.DOWN);
        member.setPoints(member.getPoints() - points);
        member.setBalance(member.getBalance().add(amount));
        memberMapper.updateById(member);

        Transaction tx = new Transaction();
        tx.setMemberId(memberId);
        tx.setType("POINTS_REDEEM");
        tx.setAmount(amount);
        tx.setPoints(-points);
        tx.setBalanceAfter(member.getBalance());
        tx.setPointsAfter(member.getPoints());
        tx.setRemark("积分兑换余额");
        transactionMapper.insert(tx);
        return Result.ok();
    }
}
