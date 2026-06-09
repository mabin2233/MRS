package com.example.mrs.module.member.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mrs.common.PageResult;
import com.example.mrs.common.Result;
import com.example.mrs.module.member.dto.*;
import com.example.mrs.module.member.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "会员管理")
@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @Operation(summary = "会员列表")
    @GetMapping("/list")
    public Result<PageResult<MemberVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        IPage<MemberVO> result = memberService.pageMembers(page, size, keyword);
        return Result.ok(PageResult.of(result));
    }

    @Operation(summary = "会员详情")
    @GetMapping("/{id}")
    public Result<MemberVO> detail(@PathVariable Long id) {
        return Result.ok(memberService.getMemberDetail(id));
    }

    @Operation(summary = "注册会员")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody MemberRegisterRequest request) {
        memberService.register(request);
        return Result.ok();
    }

    @Operation(summary = "编辑会员")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody MemberUpdateRequest request) {
        memberService.updateMember(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除会员")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        memberService.deleteMember(id);
        return Result.ok();
    }
}
