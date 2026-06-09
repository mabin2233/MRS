package com.example.mrs.module.appointment.controller;

import com.example.mrs.common.Result;
import com.example.mrs.module.appointment.dto.AppointmentRequest;
import com.example.mrs.module.appointment.dto.AppointmentVO;
import com.example.mrs.module.appointment.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "预约管理")
@RestController
@RequestMapping("/api/appointment")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @Operation(summary = "按日期查询")
    @GetMapping("/list")
    public Result<List<AppointmentVO>> listByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.ok(appointmentService.listByDate(date));
    }

    @Operation(summary = "按月查询")
    @GetMapping("/month")
    public Result<List<AppointmentVO>> listByMonth(
            @RequestParam int year, @RequestParam int month) {
        return Result.ok(appointmentService.listByMonth(year, month));
    }

    @Operation(summary = "创建预约")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody AppointmentRequest request) {
        appointmentService.create(request);
        return Result.ok();
    }

    @Operation(summary = "确认预约")
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        appointmentService.confirm(id);
        return Result.ok();
    }

    @Operation(summary = "完成预约")
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        appointmentService.complete(id);
        return Result.ok();
    }

    @Operation(summary = "取消预约")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        appointmentService.cancelAppt(id);
        return Result.ok();
    }
}
