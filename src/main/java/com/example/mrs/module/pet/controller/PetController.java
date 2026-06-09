package com.example.mrs.module.pet.controller;

import com.example.mrs.common.Result;
import com.example.mrs.module.pet.dto.PetHealthRequest;
import com.example.mrs.module.pet.dto.PetRequest;
import com.example.mrs.module.pet.entity.Pet;
import com.example.mrs.module.pet.entity.PetHealth;
import com.example.mrs.module.pet.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "宠物档案")
@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @Operation(summary = "会员的宠物列表")
    @GetMapping("/list/{memberId}")
    public Result<List<Pet>> listByMember(@PathVariable Long memberId) {
        return Result.ok(petService.listByMember(memberId));
    }

    @Operation(summary = "添加宠物")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody PetRequest request) {
        petService.addPet(request);
        return Result.ok();
    }

    @Operation(summary = "编辑宠物")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PetRequest request) {
        petService.updatePet(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除宠物")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        petService.deletePet(id);
        return Result.ok();
    }

    @Operation(summary = "健康记录列表")
    @GetMapping("/health/{petId}")
    public Result<List<PetHealth>> healthRecords(@PathVariable Long petId) {
        return Result.ok(petService.getHealthRecords(petId));
    }

    @Operation(summary = "添加健康记录")
    @PostMapping("/health")
    public Result<Void> addHealth(@Valid @RequestBody PetHealthRequest request) {
        petService.addHealthRecord(request);
        return Result.ok();
    }

    @Operation(summary = "删除健康记录")
    @DeleteMapping("/health/{id}")
    public Result<Void> deleteHealth(@PathVariable Long id) {
        petService.deleteHealthRecord(id);
        return Result.ok();
    }
}
