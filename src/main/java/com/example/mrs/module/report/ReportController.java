package com.example.mrs.module.report;

import com.example.mrs.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(reportService.dashboard());
    }

    @GetMapping("/revenue")
    public Result<List<Map<String, Object>>> revenueTrend(@RequestParam(defaultValue = "day") String type) {
        return Result.ok(reportService.revenueTrend(type));
    }

    @GetMapping("/member-growth")
    public Result<List<Map<String, Object>>> memberGrowth(@RequestParam(defaultValue = "day") String type) {
        return Result.ok(reportService.memberGrowth(type));
    }

    @GetMapping("/sales-ranking")
    public Result<List<Map<String, Object>>> salesRanking() {
        return Result.ok(reportService.salesRanking());
    }
}
