package com.example.mrs.module.appointment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mrs.module.appointment.dto.AppointmentRequest;
import com.example.mrs.module.appointment.dto.AppointmentVO;
import com.example.mrs.module.appointment.entity.Appointment;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService extends IService<Appointment> {

    List<AppointmentVO> listByDate(LocalDate date);

    List<AppointmentVO> listByMonth(int year, int month);

    void create(AppointmentRequest request);

    void confirm(Long id);

    void complete(Long id);

    void cancelAppt(Long id);
}
