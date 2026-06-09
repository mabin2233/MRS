package com.example.mrs.module.member.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mrs.common.BusinessException;
import com.example.mrs.module.member.dto.*;
import com.example.mrs.module.member.entity.Member;
import com.example.mrs.module.member.mapper.MemberMapper;
import com.example.mrs.module.member.service.MemberService;
import com.example.mrs.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    private static final String[] LEVEL_NAMES = {"普通会员", "银卡会员", "金卡会员", "钻石会员"};

    @Override
    public LoginResponse login(LoginRequest request) {
        Member member = this.getOne(
                new LambdaQueryWrapper<Member>()
                        .eq(Member::getPhone, request.getPhone())
        );
        if (member == null) {
            throw new BusinessException("手机号未注册");
        }
        if (member.getStatus() != null && member.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), member.getPassword())) {
            throw new BusinessException("密码错误");
        }
        String token = jwtUtils.generateToken(member.getId(), member.getName());
        return LoginResponse.builder()
                .token(token)
                .userId(member.getId())
                .username(member.getName())
                .level(member.getLevel())
                .build();
    }

    @Override
    public IPage<MemberVO> pageMembers(int page, int size, String keyword) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<Member>()
                .orderByDesc(Member::getCreateTime);
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Member::getName, keyword)
                    .or().like(Member::getPhone, keyword)
                    .or().like(Member::getCardNo, keyword));
        }
        Page<Member> pageParam = new Page<>(page, size);
        IPage<Member> result = this.page(pageParam, wrapper);
        return result.convert(this::toVO);
    }

    @Override
    public MemberVO getMemberDetail(Long id) {
        Member member = this.getById(id);
        if (member == null) {
            throw new BusinessException("会员不存在");
        }
        return toVO(member);
    }

    @Override
    public void register(MemberRegisterRequest request) {
        long count = this.count(new LambdaQueryWrapper<Member>()
                .eq(Member::getPhone, request.getPhone()));
        if (count > 0) {
            throw new BusinessException("该手机号已注册");
        }

        Member member = new Member();
        member.setCardNo(generateCardNo());
        member.setName(request.getName());
        member.setPhone(request.getPhone());
        member.setPassword(passwordEncoder.encode(request.getPassword()));
        member.setGender(request.getGender());
        member.setLevel(0);
        member.setTotalSpent(BigDecimal.ZERO);
        member.setPoints(0);
        member.setBalance(BigDecimal.ZERO);
        member.setStatus(1);
        this.save(member);
    }

    @Override
    public void updateMember(Long id, MemberUpdateRequest request) {
        Member member = this.getById(id);
        if (member == null) {
            throw new BusinessException("会员不存在");
        }
        if (StrUtil.isNotBlank(request.getName())) {
            member.setName(request.getName());
        }
        if (request.getGender() != null) {
            member.setGender(request.getGender());
        }
        if (request.getAvatar() != null) {
            member.setAvatar(request.getAvatar());
        }
        if (request.getStatus() != null) {
            member.setStatus(request.getStatus());
        }
        this.updateById(member);
    }

    @Override
    public void deleteMember(Long id) {
        Member member = this.getById(id);
        if (member == null) {
            throw new BusinessException("会员不存在");
        }
        this.removeById(id);
    }

    private String generateCardNo() {
        String prefix = "MRS";
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String seq = RandomUtil.randomNumbers(4);
        return prefix + date + seq;
    }

    private MemberVO toVO(Member m) {
        MemberVO vo = new MemberVO();
        vo.setId(m.getId());
        vo.setCardNo(m.getCardNo());
        vo.setName(m.getName());
        vo.setPhone(m.getPhone());
        vo.setAvatar(m.getAvatar());
        vo.setGender(m.getGender());
        vo.setLevel(m.getLevel());
        vo.setLevelName(m.getLevel() != null && m.getLevel() < LEVEL_NAMES.length
                ? LEVEL_NAMES[m.getLevel()] : "普通会员");
        vo.setTotalSpent(m.getTotalSpent());
        vo.setPoints(m.getPoints());
        vo.setBalance(m.getBalance());
        vo.setStatus(m.getStatus());
        vo.setCreateTime(m.getCreateTime());
        return vo;
    }
}
