package com.example.mrs.module.pet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mrs.common.BusinessException;
import com.example.mrs.module.pet.dto.PetHealthRequest;
import com.example.mrs.module.pet.dto.PetRequest;
import com.example.mrs.module.pet.entity.Pet;
import com.example.mrs.module.pet.entity.PetHealth;
import com.example.mrs.module.pet.mapper.PetHealthMapper;
import com.example.mrs.module.pet.mapper.PetMapper;
import com.example.mrs.module.pet.service.PetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PetServiceImpl extends ServiceImpl<PetMapper, Pet> implements PetService {

    private final PetHealthMapper petHealthMapper;

    @Override
    public List<Pet> listByMember(Long memberId) {
        return this.list(new LambdaQueryWrapper<Pet>()
                .eq(Pet::getMemberId, memberId)
                .orderByDesc(Pet::getCreateTime));
    }

    @Override
    public void addPet(PetRequest request) {
        Pet pet = new Pet();
        pet.setMemberId(request.getMemberId());
        pet.setName(request.getName());
        pet.setBreed(request.getBreed());
        pet.setGender(request.getGender());
        pet.setBirthDate(request.getBirthDate());
        pet.setColor(request.getColor());
        pet.setWeight(request.getWeight());
        pet.setNeutered(request.getNeutered());
        pet.setPhoto(request.getPhoto());
        pet.setNote(request.getNote());
        this.save(pet);
    }

    @Override
    public void updatePet(Long id, PetRequest request) {
        Pet pet = this.getById(id);
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        pet.setName(request.getName());
        pet.setBreed(request.getBreed());
        pet.setGender(request.getGender());
        pet.setBirthDate(request.getBirthDate());
        pet.setColor(request.getColor());
        pet.setWeight(request.getWeight());
        pet.setNeutered(request.getNeutered());
        pet.setPhoto(request.getPhoto());
        pet.setNote(request.getNote());
        this.updateById(pet);
    }

    @Override
    @Transactional
    public void deletePet(Long id) {
        Pet pet = this.getById(id);
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        petHealthMapper.delete(new LambdaQueryWrapper<PetHealth>().eq(PetHealth::getPetId, id));
        this.removeById(id);
    }

    @Override
    public List<PetHealth> getHealthRecords(Long petId) {
        return petHealthMapper.selectList(new LambdaQueryWrapper<PetHealth>()
                .eq(PetHealth::getPetId, petId)
                .orderByDesc(PetHealth::getRecordDate));
    }

    @Override
    public void addHealthRecord(PetHealthRequest request) {
        PetHealth record = new PetHealth();
        record.setPetId(request.getPetId());
        record.setRecordType(request.getRecordType());
        record.setRecordDate(request.getRecordDate());
        record.setDescription(request.getDescription());
        petHealthMapper.insert(record);
    }

    @Override
    public void deleteHealthRecord(Long id) {
        petHealthMapper.deleteById(id);
    }
}
