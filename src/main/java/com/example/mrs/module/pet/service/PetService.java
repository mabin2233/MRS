package com.example.mrs.module.pet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mrs.module.pet.dto.PetHealthRequest;
import com.example.mrs.module.pet.dto.PetRequest;
import com.example.mrs.module.pet.entity.Pet;
import com.example.mrs.module.pet.entity.PetHealth;

import java.util.List;

public interface PetService extends IService<Pet> {

    List<Pet> listByMember(Long memberId);

    void addPet(PetRequest request);

    void updatePet(Long id, PetRequest request);

    void deletePet(Long id);

    List<PetHealth> getHealthRecords(Long petId);

    void addHealthRecord(PetHealthRequest request);

    void deleteHealthRecord(Long id);
}
