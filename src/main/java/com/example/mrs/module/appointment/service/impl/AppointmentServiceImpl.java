package com.example.mrs.module.appointment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mrs.common.BusinessException;
import com.example.mrs.module.appointment.dto.AppointmentRequest;
import com.example.mrs.module.appointment.dto.AppointmentVO;
import com.example.mrs.module.appointment.entity.Appointment;
import com.example.mrs.module.appointment.mapper.AppointmentMapper;
import com.example.mrs.module.appointment.service.AppointmentService;
import com.example.mrs.module.member.entity.Member;
import com.example.mrs.module.member.mapper.MemberMapper;
import com.example.mrs.module.pet.entity.Pet;
import com.example.mrs.module.pet.mapper.PetMapper;
import com.example.mrs.module.product.entity.ServiceItem;
import com.example.mrs.module.product.mapper.ServiceItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment>
        implements AppointmentService {

    private final MemberMapper memberMapper;
    private final PetMapper petMapper;
    private final ServiceItemMapper serviceItemMapper;

    @Override
    public List<AppointmentVO> listByDate(LocalDate date) {
        List<Appointment> list = this.list(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getApptDate, date)
                .orderByAsc(Appointment::getApptTime));
        return toVOList(list);
    }

    @Override
    public List<AppointmentVO> listByMonth(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);
        List<Appointment> list = this.list(new LambdaQueryWrapper<Appointment>()
                .between(Appointment::getApptDate, start, end)
                .orderByAsc(Appointment::getApptDate).orderByAsc(Appointment::getApptTime));
        return toVOList(list);
    }

    @Override
    public void create(AppointmentRequest request) {
        // 检查该时段是否已有预约
        long count = this.count(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getApptDate, request.getApptDate())
                .eq(Appointment::getApptTime, request.getApptTime())
                .ne(Appointment::getStatus, "CANCELLED"));
        if (count >= 3) {
            throw new BusinessException("该时段预约已满，请选择其他时段");
        }

        Appointment appt = new Appointment();
        appt.setMemberId(request.getMemberId());
        appt.setPetId(request.getPetId());
        appt.setServiceId(request.getServiceId());
        appt.setApptDate(request.getApptDate());
        appt.setApptTime(request.getApptTime());
        appt.setStatus("PENDING");
        appt.setRemark(request.getRemark());
        this.save(appt);
    }

    @Override
    public void confirm(Long id) {
        Appointment appt = this.getById(id);
        if (appt == null) throw new BusinessException("预约不存在");
        if (!"PENDING".equals(appt.getStatus())) throw new BusinessException("当前状态不允许确认");
        appt.setStatus("CONFIRMED");
        this.updateById(appt);
    }

    @Override
    public void complete(Long id) {
        Appointment appt = this.getById(id);
        if (appt == null) throw new BusinessException("预约不存在");
        appt.setStatus("COMPLETED");
        this.updateById(appt);
    }

    @Override
    public void cancelAppt(Long id) {
        Appointment appt = this.getById(id);
        if (appt == null) throw new BusinessException("预约不存在");
        appt.setStatus("CANCELLED");
        this.updateById(appt);
    }

    private List<AppointmentVO> toVOList(List<Appointment> list) {
        if (list.isEmpty()) return new ArrayList<>();

        Map<Long, Member> memberMap = memberMapper.selectBatchIds(
                list.stream().map(Appointment::getMemberId).distinct().toList())
                .stream().collect(Collectors.toMap(Member::getId, m -> m));
        Map<Long, Pet> petMap = petMapper.selectBatchIds(
                list.stream().map(Appointment::getPetId).distinct().toList())
                .stream().collect(Collectors.toMap(Pet::getId, p -> p));
        Map<Long, ServiceItem> serviceMap = serviceItemMapper.selectBatchIds(
                list.stream().map(Appointment::getServiceId).distinct().toList())
                .stream().collect(Collectors.toMap(ServiceItem::getId, s -> s));

        return list.stream().map(a -> {
            AppointmentVO vo = new AppointmentVO();
            vo.setId(a.getId());
            vo.setMemberId(a.getMemberId());
            vo.setPetId(a.getPetId());
            vo.setServiceId(a.getServiceId());
            vo.setApptDate(a.getApptDate());
            vo.setApptTime(a.getApptTime());
            vo.setStatus(a.getStatus());
            vo.setStatusName(getStatusName(a.getStatus()));
            vo.setRemark(a.getRemark());
            vo.setCreateTime(a.getCreateTime());

            Member m = memberMap.get(a.getMemberId());
            if (m != null) { vo.setMemberName(m.getName()); vo.setMemberPhone(m.getPhone()); }
            Pet p = petMap.get(a.getPetId());
            if (p != null) vo.setPetName(p.getName());
            ServiceItem s = serviceMap.get(a.getServiceId());
            if (s != null) { vo.setServiceName(s.getName()); vo.setServiceDuration(s.getDuration()); }

            return vo;
        }).toList();
    }

    private String getStatusName(String status) {
        return switch (status) {
            case "PENDING" -> "待确认";
            case "CONFIRMED" -> "已确认";
            case "COMPLETED" -> "已完成";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }
}
