package com.example.mrs.module.pet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mrs.module.pet.entity.Pet;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PetMapper extends BaseMapper<Pet> {
}
