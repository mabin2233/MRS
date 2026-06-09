package com.example.mrs.module.boarding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mrs.common.BusinessException;
import com.example.mrs.module.boarding.dto.BoardingRequest;
import com.example.mrs.module.boarding.dto.BoardingVO;
import com.example.mrs.module.boarding.entity.Boarding;
import com.example.mrs.module.boarding.mapper.BoardingMapper;
import com.example.mrs.module.boarding.service.BoardingService;
import com.example.mrs.module.member.entity.Member;
import com.example.mrs.module.member.mapper.MemberMapper;
import com.example.mrs.module.pet.entity.Pet;
import com.example.mrs.module.pet.mapper.PetMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoardingServiceImpl extends ServiceImpl<BoardingMapper, Boarding> implements BoardingService {

    private final MemberMapper memberMapper;
    private final PetMapper petMapper;

    @Override
    public IPage<BoardingVO> pageBoardings(int page, int size, String status, String keyword) {
        LambdaQueryWrapper<Boarding> wrapper = new LambdaQueryWrapper<Boarding>()
                .orderByDesc(Boarding::getCreateTime);
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(Boarding::getStatus, status);
        }
        Page<Boarding> pageParam = new Page<>(page, size);
        IPage<Boarding> result = this.page(pageParam, wrapper);

        // 批量查询关联数据
        IPage<BoardingVO> voPage = result.convert(b -> {
            BoardingVO vo = new BoardingVO();
            vo.setId(b.getId());
            vo.setMemberId(b.getMemberId());
            vo.setPetId(b.getPetId());
            vo.setCheckInDate(b.getCheckInDate());
            vo.setCheckOutDate(b.getCheckOutDate());
            vo.setActualCheckOut(b.getActualCheckOut());
            vo.setDailyRate(b.getDailyRate());
            vo.setTotalAmount(b.getTotalAmount());
            vo.setStatus(b.getStatus());
            vo.setStatusName(getStatusName(b.getStatus()));
            vo.setRemark(b.getRemark());
            vo.setCreateTime(b.getCreateTime());

            if (b.getCheckInDate() != null) {
                LocalDate end = b.getActualCheckOut() != null ? b.getActualCheckOut() :
                        (b.getCheckOutDate() != null ? b.getCheckOutDate() : b.getCheckInDate());
                vo.setDays(ChronoUnit.DAYS.between(b.getCheckInDate(), end));
            }

            return vo;
        });

        if (!voPage.getRecords().isEmpty()) {
            // 批量填充会员和宠物信息
            var memberIds = voPage.getRecords().stream().map(BoardingVO::getMemberId).distinct().toList();
            var petIds = voPage.getRecords().stream().map(BoardingVO::getPetId).distinct().toList();

            Map<Long, Member> memberMap = memberMapper.selectBatchIds(memberIds)
                    .stream().collect(Collectors.toMap(Member::getId, m -> m));
            Map<Long, Pet> petMap = petMapper.selectBatchIds(petIds)
                    .stream().collect(Collectors.toMap(Pet::getId, p -> p));

            for (BoardingVO vo : voPage.getRecords()) {
                Member m = memberMap.get(vo.getMemberId());
                if (m != null) {
                    vo.setMemberName(m.getName());
                    vo.setMemberPhone(m.getPhone());
                }
                Pet p = petMap.get(vo.getPetId());
                if (p != null) {
                    vo.setPetName(p.getName());
                    vo.setPetBreed(p.getBreed());
                }
            }

            // keyword 过滤
            if (StrUtil.isNotBlank(keyword)) {
                var filtered = voPage.getRecords().stream()
                        .filter(vo -> (vo.getMemberName() != null && vo.getMemberName().contains(keyword))
                                || (vo.getMemberPhone() != null && vo.getMemberPhone().contains(keyword))
                                || (vo.getPetName() != null && vo.getPetName().contains(keyword)))
                        .toList();
                voPage.setRecords(filtered);
                voPage.setTotal(voPage.getRecords().size());
            }
        }

        return voPage;
    }

    @Override
    public void createBoarding(BoardingRequest request) {
        if (request.getCheckOutDate() != null && !request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new BusinessException("离店日期必须晚于入住日期");
        }
        Boarding boarding = new Boarding();
        boarding.setMemberId(request.getMemberId());
        boarding.setPetId(request.getPetId());
        boarding.setCheckInDate(request.getCheckInDate());
        boarding.setCheckOutDate(request.getCheckOutDate());
        boarding.setDailyRate(request.getDailyRate());
        boarding.setStatus("PENDING");
        boarding.setRemark(request.getRemark());
        this.save(boarding);
    }

    @Override
    public void checkOut(Long id, LocalDate actualCheckOut) {
        Boarding boarding = this.getById(id);
        if (boarding == null) {
            throw new BusinessException("寄养记录不存在");
        }
        if (!"BOARDING".equals(boarding.getStatus()) && !"PENDING".equals(boarding.getStatus())) {
            throw new BusinessException("当前状态不允许接走操作");
        }
        long days = ChronoUnit.DAYS.between(boarding.getCheckInDate(), actualCheckOut);
        if (days <= 0) {
            days = 1;
        }
        boarding.setActualCheckOut(actualCheckOut);
        boarding.setTotalAmount(boarding.getDailyRate().multiply(BigDecimal.valueOf(days)));
        boarding.setStatus("COMPLETED");
        this.updateById(boarding);
    }

    @Override
    public void cancel(Long id) {
        Boarding boarding = this.getById(id);
        if (boarding == null) {
            throw new BusinessException("寄养记录不存在");
        }
        if (!"PENDING".equals(boarding.getStatus()) && !"BOARDING".equals(boarding.getStatus())) {
            throw new BusinessException("当前状态不允许取消");
        }
        boarding.setStatus("CANCELLED");
        this.updateById(boarding);
    }

    private String getStatusName(String status) {
        return switch (status) {
            case "PENDING" -> "待入住";
            case "BOARDING" -> "寄养中";
            case "COMPLETED" -> "已接走";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }
}
