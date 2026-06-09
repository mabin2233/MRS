package com.example.mrs.module.appointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mrs.module.appointment.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
}
