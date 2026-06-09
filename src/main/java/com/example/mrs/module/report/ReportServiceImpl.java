package com.example.mrs.module.report;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.mrs.module.appointment.entity.Appointment;
import com.example.mrs.module.appointment.mapper.AppointmentMapper;
import com.example.mrs.module.boarding.entity.Boarding;
import com.example.mrs.module.boarding.mapper.BoardingMapper;
import com.example.mrs.module.member.entity.Member;
import com.example.mrs.module.member.mapper.MemberMapper;
import com.example.mrs.module.order.entity.OrderDetail;
import com.example.mrs.module.order.entity.OrderMain;
import com.example.mrs.module.order.mapper.OrderDetailMapper;
import com.example.mrs.module.order.mapper.OrderMainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final OrderMainMapper orderMainMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final MemberMapper memberMapper;
    private final BoardingMapper boardingMapper;
    private final AppointmentMapper appointmentMapper;

    @Override
    public Map<String, Object> dashboard() {
        Map<String, Object> result = new HashMap<>();

        BigDecimal todayRevenue = orderMainMapper.selectList(
                new LambdaQueryWrapper<OrderMain>()
                        .apply("DATE(create_time) = CURDATE()"))
                .stream().map(OrderMain::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("todayRevenue", todayRevenue);

        Long totalMembers = memberMapper.selectCount(
                new LambdaQueryWrapper<Member>().eq(Member::getDeleted, 0));
        result.put("totalMembers", totalMembers);

        Long boardingCount = boardingMapper.selectCount(
                new LambdaQueryWrapper<Boarding>().eq(Boarding::getStatus, "BOARDING"));
        result.put("boardingCount", boardingCount);

        Long todayAppointments = appointmentMapper.selectCount(
                new LambdaQueryWrapper<Appointment>()
                        .apply("appt_date = CURDATE()")
                        .ne(Appointment::getStatus, "CANCELLED"));
        result.put("todayAppts", todayAppointments);

        return result;
    }

    @Override
    public List<Map<String, Object>> revenueTrend(String type) {
        String groupExpr;
        String dateExpr;
        String startDate;
        switch (type) {
            case "week":
                groupExpr = "DATE_FORMAT(create_time, '%Y-%u')";
                dateExpr = "DATE_FORMAT(create_time, '%Y-%u')";
                startDate = "DATE_SUB(CURDATE(), INTERVAL 4 WEEK)";
                break;
            case "month":
                groupExpr = "DATE_FORMAT(create_time, '%Y-%m')";
                dateExpr = "DATE_FORMAT(create_time, '%Y-%m')";
                startDate = "DATE_SUB(CURDATE(), INTERVAL 6 MONTH)";
                break;
            default:
                groupExpr = "DATE(create_time)";
                dateExpr = "DATE(create_time)";
                startDate = "DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
        }

        QueryWrapper<OrderMain> wrapper = new QueryWrapper<>();
        wrapper.select(dateExpr + " as date, COALESCE(SUM(paid_amount), 0) as amount")
                .apply("create_time >= " + startDate)
                .groupBy(groupExpr)
                .orderByAsc("date");

        List<Map<String, Object>> list = orderMainMapper.selectMaps(wrapper);
        return list != null ? list : Collections.emptyList();
    }

    @Override
    public List<Map<String, Object>> memberGrowth(String type) {
        String groupExpr;
        String dateExpr;
        String startDate;
        switch (type) {
            case "week":
                groupExpr = "DATE_FORMAT(create_time, '%Y-%u')";
                dateExpr = "DATE_FORMAT(create_time, '%Y-%u')";
                startDate = "DATE_SUB(CURDATE(), INTERVAL 4 WEEK)";
                break;
            case "month":
                groupExpr = "DATE_FORMAT(create_time, '%Y-%m')";
                dateExpr = "DATE_FORMAT(create_time, '%Y-%m')";
                startDate = "DATE_SUB(CURDATE(), INTERVAL 6 MONTH)";
                break;
            default:
                groupExpr = "DATE(create_time)";
                dateExpr = "DATE(create_time)";
                startDate = "DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
        }

        QueryWrapper<Member> wrapper = new QueryWrapper<>();
        wrapper.select(dateExpr + " as date, COUNT(*) as count")
                .apply("create_time >= " + startDate)
                .eq("deleted", 0)
                .groupBy(groupExpr)
                .orderByAsc("date");

        List<Map<String, Object>> list = memberMapper.selectMaps(wrapper);
        return list != null ? list : Collections.emptyList();
    }

    @Override
    public List<Map<String, Object>> salesRanking() {
        QueryWrapper<OrderDetail> wrapper = new QueryWrapper<>();
        wrapper.select("item_name as name, SUM(quantity) as qty, SUM(subtotal) as amount")
                .groupBy("item_name")
                .orderByDesc("amount")
                .last("LIMIT 10");

        List<Map<String, Object>> list = orderDetailMapper.selectMaps(wrapper);
        return list != null ? list : Collections.emptyList();
    }
}
