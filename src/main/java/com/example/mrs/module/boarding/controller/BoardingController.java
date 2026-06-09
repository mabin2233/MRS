package com.example.mrs.module.boarding.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mrs.common.PageResult;
import com.example.mrs.common.Result;
import com.example.mrs.module.boarding.dto.BoardingRequest;
import com.example.mrs.module.boarding.dto.BoardingVO;
import com.example.mrs.module.boarding.service.BoardingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "寄养管理")
@RestController
@RequestMapping("/api/boarding")
@RequiredArgsConstructor
public class BoardingController {

    private final BoardingService boardingService;

    @Operation(summary = "寄养列表")
    @GetMapping("/list")
    public Result<PageResult<BoardingVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        IPage<BoardingVO> result = boardingService.pageBoardings(page, size, status, keyword);
        return Result.ok(PageResult.of(result));
    }

    @Operation(summary = "创建寄养")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody BoardingRequest request) {
        boardingService.createBoarding(request);
        return Result.ok();
    }

    @Operation(summary = "接走宠物")
    @PutMapping("/{id}/checkout")
    public Result<Void> checkOut(@PathVariable Long id, @RequestParam String date) {
        boardingService.checkOut(id, LocalDate.parse(date));
        return Result.ok();
    }

    @Operation(summary = "取消寄养")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        boardingService.cancel(id);
        return Result.ok();
    }
}
