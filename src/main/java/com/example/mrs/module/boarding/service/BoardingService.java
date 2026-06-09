package com.example.mrs.module.boarding.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mrs.module.boarding.dto.BoardingRequest;
import com.example.mrs.module.boarding.dto.BoardingVO;
import com.example.mrs.module.boarding.entity.Boarding;

import java.time.LocalDate;

public interface BoardingService extends IService<Boarding> {

    IPage<BoardingVO> pageBoardings(int page, int size, String status, String keyword);

    void createBoarding(BoardingRequest request);

    void checkOut(Long id, LocalDate actualCheckOut);

    void cancel(Long id);
}
