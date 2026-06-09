package com.example.mrs.module.member.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mrs.module.member.dto.*;
import com.example.mrs.module.member.entity.Member;

public interface MemberService extends IService<Member> {

    LoginResponse login(LoginRequest request);

    IPage<MemberVO> pageMembers(int page, int size, String keyword);

    MemberVO getMemberDetail(Long id);

    void register(MemberRegisterRequest request);

    void updateMember(Long id, MemberUpdateRequest request);

    void deleteMember(Long id);
}
